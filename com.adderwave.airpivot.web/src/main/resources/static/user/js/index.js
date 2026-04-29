document.addEventListener("DOMContentLoaded", () => {
	loadActivePopups();
});

async function loadActivePopups() {
	try {
		const res = await fetch(`${window.TOUR_API_URL}/popups/active`);
		if (!res.ok) return;
		const popups = await res.json();

		let offsetX = 20;
		let offsetY = 20;

		popups.forEach((p) => {
			// 🌟 window.getCookie로 명확하게 호출
			if (!window.getCookie(`hide_popup_${p.popupNo}`)) {
				renderPopup(p, offsetX, offsetY);
				offsetX += 30;
				offsetY += 30;
			}
		});
	} catch (e) { console.error("팝업 로드 에러", e); }
}

function renderPopup(p, leftPos, topPos) {
	const imgUrl = p.imagePath.match(/^https?:\/\//) ? p.imagePath : window.TOUR_CDN_URL + p.imagePath;

	const popupEl = document.createElement("div");
	popupEl.className = "user-popup-layer";
	popupEl.id = `popup_${p.popupNo}`;

	popupEl.style.width = `${p.width}px`;
	popupEl.style.height = `${p.height}px`;
	popupEl.style.left = `${leftPos}px`;
	popupEl.style.top = `${topPos}px`;

	const imageTag = p.linkUrl
		? `<a href="${p.linkUrl}" target="_blank"><img class="user-popup-img" src="${imgUrl}" alt="팝업"></a>`
		: `<img class="user-popup-img" src="${imgUrl}" alt="팝업">`;

	popupEl.innerHTML = `
    <div class="user-popup-img-wrap">
      ${imageTag}
    </div>
    <div class="user-popup-footer">
      <label style="cursor:pointer; display:flex; align-items:center; gap:5px;">
        <input type="checkbox" onclick="window.closePopupToday(${p.popupNo})"> 오늘 하루 보지 않기
      </label>
      <button type="button" onclick="window.closePopup(${p.popupNo})">[닫기]</button>
    </div>
  `;
	document.getElementById("popupContainer").appendChild(popupEl);
}


window.closePopup = function(no) {
	const el = document.getElementById(`popup_${no}`);
	if (el) el.remove();
};

window.closePopupToday = function(no) {
	window.setCookie(`hide_popup_${no}`, "Y", 1);
	window.closePopup(no);
};

window.setCookie = function(name, value, days) {
	let expires = "";
	if (days) {
		const date = new Date();
		date.setTime(date.getTime() + (days * 24 * 60 * 60 * 1000));
		expires = "; expires=" + date.toUTCString();
	}
	document.cookie = name + "=" + (value || "") + expires + "; path=/";
};

window.getCookie = function(name) {
	const nameEQ = name + "=";
	const ca = document.cookie.split(';');
	for (let i = 0; i < ca.length; i++) {
		let c = ca[i].trim();
		if (c.indexOf(nameEQ) == 0) return c.substring(nameEQ.length, c.length);
	}
	return null;
};




// 배너 슬라이드 & 로드 로직 (기존 유지)

let currentIdx = 0;
let banners = [];
let slideInterval;

document.addEventListener('DOMContentLoaded', () => {
	loadMainBanners();
	loadSubBanners('AD', 'adBannerWrapper');
	loadSubBanners('FL', 'flBannerWrapper');
});

// 메인 호텔 추천 섹션 (홈페이지관리 > 호텔 추천 메인 노출 관리 설정)
(function() {
	const host = document.getElementById('hotelRecoSections');
	if (!host) return;

	fetch('/api/hotel/display/main-sections')
		.then(function(res) { return res.ok ? res.json() : []; })
		.then(function(sections) {
			if (!Array.isArray(sections) || sections.length === 0) return;
			host.innerHTML = sections.map(renderHotelSection).join('');
		})
		.catch(function() { });

	function renderHotelSection(section) {
		const title = escapeReco(section.title || '');
		const desc = escapeReco(section.description || '');
		const hotels = Array.isArray(section.hotels) ? section.hotels : [];
		if (!hotels.length) return '';
		const cards = hotels.map(renderHotelCard).join('');
		return '<section class="yb-section yb-hotel-reco">' +
			'<div class="yb-container">' +
			'<div class="yb-section-head yb-hotel-reco-head">' +
			'<h2>' + title + '</h2>' +
			(desc ? '<p>' + desc + '</p>' : '') +
			'</div>' +
			'<div class="yb-hotel-scroll-row">' + cards + '</div>' +
			'</div>' +
			'</section>';
	}

	function renderHotelCard(h) {
		const code = h.hotelCode != null ? h.hotelCode : '';
		const nameKo = escapeReco(h.nameKo || '');
		const nameEn = escapeReco(h.nameEn || '');
		const primary = nameKo || nameEn;
		const country = escapeReco(h.countryNameKo || '');
		const dest = escapeReco(h.destinationName || '');
		const loc = [country, dest].filter(function(v) { return v; }).join(' · ');
		const thumb = h.thumbnail ? escapeReco(h.thumbnail) : '';
		const star = Math.max(0, Math.min(5, Number(h.starRating) || 0));
		const stars = star > 0 ? '★'.repeat(star) : '';
		const priceNum = h.salePrice != null ? Number(h.salePrice) : null;
		const priceLabel = (priceNum != null && !isNaN(priceNum) && priceNum > 0)
			? '₩' + priceNum.toLocaleString('ko-KR')
			: '';
		const tag = h.accommodationTag && h.accommodationTag !== '호텔' ? escapeReco(h.accommodationTag) : '';
		const href = code !== '' ? '/user/hotel/detail/' + encodeURIComponent(code) : '/user/hotel';
		return '<a href="' + href + '" class="yb-hotel-vcard">' +
			'<div class="yb-hotel-vcard-img">' +
			(thumb ? '<img src="' + thumb + '" alt="">' : '') +
			(tag ? '<span class="yb-hotel-vcard-tag">' + tag + '</span>' : '') +
			'</div>' +
			'<div class="yb-hotel-vcard-body">' +
			'<div class="yb-hotel-vcard-name">' + primary + '</div>' +
			(loc ? '<div class="yb-hotel-vcard-loc">' + loc + '</div>' : '') +
			'<div class="yb-hotel-vcard-bottom">' +
			'<span class="yb-hotel-vcard-stars">' + stars + '</span>' +
			(priceLabel ? '<span class="yb-hotel-vcard-price">' + priceLabel + '</span>' : '<span></span>') +
			'</div>' +
			'</div>' +
			'</a>';
	}

	function escapeReco(v) {
		return String(v == null ? '' : v)
			.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
			.replace(/"/g, '&quot;').replace(/'/g, '&#39;');
	}
})();

// (기존 MD 상품 추천 로직)
(function() {
	fetch('/api/md-recommend')
		.then(function(res) { return res.json(); })
		.then(function(list) {
			var grid = document.getElementById('mdRecommendGrid');
			if (!list || list.length === 0) {
				grid.innerHTML = '<p style="color:#999; text-align:center; padding:40px 0;">등록된 추천상품이 없습니다.</p>';
				return;
			}
			list.forEach(function(item) {
				var card = document.createElement('article');
				card.className = 'yb-card';
				var thumb = item.product_thumbnail || '';
				var name = item.product_name || '';
				var subtitle = item.product_subtitle || '';
				var pid = item.product_id;
				card.innerHTML =
					'<a href="/user/package-view?id=' + pid + '" style="text-decoration:none; color:inherit; display:block;">' +
					'<div class="yb-card-thumb">' + (thumb ? '<img src="' + thumb + '" alt="" style="width:100%; height:100%; object-fit:cover;">' : '') + '</div>' +
					'<div class="yb-card-body">' +
					'<strong class="yb-card-title">' + name + '</strong>' +
					'<span class="yb-card-sub">' + subtitle + '</span>' +
					'</div>' +
					'</a>';
				grid.appendChild(card);
			});
		})
		.catch(function() { });
})();

function loadMainBanners() {
    const apiBase = window.TOUR_API_URL || `${window.location.protocol}//${window.location.hostname}:14579`;
    const cdnBase = window.TOUR_CDN_URL || `${window.location.protocol}//${window.location.hostname}:14579`;

	fetch(`${apiBase}/banner/display`)
		.then(res => res.json())
		.then(data => {
			banners = data;
			renderSlider(cdnBase);
		})
		.catch(err => console.error("배너 로드 실패:", err));
}

function renderSlider(cdnBase) {
	const wrapper = document.getElementById('mainBannerWrapper');
	if (banners.length === 0) return;

	const bannerHtml = banners.map((b, i) => `
        <div class="yb-hero-slide ${i === 0 ? 'is-active' : ''}">
            <a href="${b.burl || '#'}" target="${b.btarget || '_self'}">
                <img src="${cdnBase}${b.bimg}" alt="배너">
                
                <div class="banner-text-layer">
                    <h2 class="banner-text-large">${b.BLARGE || b.blarge || ''}</h2>
                    <p class="banner-text-small">${b.BSMALL || b.bsmall || ''}</p>
                </div>
            </a>
        </div>
    `).join('');

	wrapper.innerHTML = `
        ${bannerHtml}
        <div class="yb-hero-nav">
            <button type="button" onclick="moveSlide(-1)">❮</button>
            <button type="button" onclick="moveSlide(1)">❯</button>
        </div>
    `;
	startAutoSlide();
}

function moveSlide(step) {
	const slides = document.querySelectorAll('.yb-hero-slide');
	if (slides.length <= 1) return;

	slides[currentIdx].classList.remove('is-active');
	currentIdx = (currentIdx + step + banners.length) % banners.length;
	slides[currentIdx].classList.add('is-active');

	resetTimer();
}

function startAutoSlide() { slideInterval = setInterval(() => moveSlide(1), 5000); }
function resetTimer() { clearInterval(slideInterval); startAutoSlide(); }

function loadSubBanners(btype, wrapperId) {
    const apiBase = window.TOUR_API_URL || `${window.location.protocol}//${window.location.hostname}:14579`;
    const cdnBase = window.TOUR_CDN_URL || `${window.location.protocol}//${window.location.hostname}:14579`;

	fetch(`${apiBase}/banner/${btype}`)
		.then(res => res.json())
		.then(data => {
			const wrapper = document.getElementById(wrapperId);
			if (!data || data.length === 0) {
				if (btype === 'AD') wrapper.closest('.yb-ad-section').style.display = 'none';
				return;
			}
			wrapper.innerHTML = data.map(b => `
            <div class="${btype === 'AD' ? 'yb-ad-item' : 'yb-fl-item'}">
                <a href="${b.burl || '#'}" target="${b.btarget || '_self'}">
                    <img src="${cdnBase}${b.bimg}" alt="${btype} 배너">
                </a>
            </div>
        `).join('');
		})
		.catch(err => console.error(`${btype} 로드 실패:`, err));
}


// LIVE M 모달
// LIVE M 모달
let liveVideoItems = [];

function escapeHtml(value) {
	return String(value || '')
		.replace(/&/g, '&amp;')
		.replace(/</g, '&lt;')
		.replace(/>/g, '&gt;')
		.replace(/"/g, '&quot;')
		.replace(/'/g, '&#39;');
}

function normalizeImageUrl(path) {
	if (!path) return '';
	if (/^https?:\/\//i.test(path)) return path;

	const cdnBase = window.TOUR_CDN_URL || '';
	return cdnBase + path;
}

function getYoutubeId(url) {
	try {
		const parsed = new URL(url);

		if (parsed.hostname.includes('youtu.be')) {
			return parsed.pathname.replace('/', '').trim();
		}

		if (parsed.searchParams.get('v')) {
			return parsed.searchParams.get('v').trim();
		}

		const parts = parsed.pathname.split('/');
		const embedIndex = parts.indexOf('embed');
		if (embedIndex > -1 && parts[embedIndex + 1]) {
			return parts[embedIndex + 1].trim();
		}

		return '';
	} catch (e) {
		return '';
	}
}

function getYoutubeThumb(url) {
	const videoId = getYoutubeId(url);
	if (!videoId) return '';
	return 'https://i.ytimg.com/vi/' + videoId + '/hqdefault.jpg';
}

function getYoutubeEmbed(url) {
	const videoId = getYoutubeId(url);
	if (!videoId) return '';
	return 'https://www.youtube-nocookie.com/embed/' + videoId + '?autoplay=1&rel=0';
}

function buildProductDetailUrl(productId) {
	return '/user/package-view?id=' + productId;
}

function renderLiveProducts(products) {
	const productsWrap = document.getElementById('liveModalProducts');
	if (!productsWrap) return;

	if (!products || products.length === 0) {
		productsWrap.innerHTML =
			'<p style="text-align:center; color:#999; padding-top:20px;">등록된 상품이 없습니다.</p>';
		return;
	}

	productsWrap.innerHTML = products.map(function(p) {
		const productId = p.productId || p.product_id;
		const productName = p.productName || p.product_name || p.name || '';
		const productSummary = stripHtmlTags(
			p.productSummary || p.product_summary || p.summary || ''
		);
		const productThumbnail = p.productThumbnail || p.product_thumbnail || p.thumbnail || p.img || '';
		const detailUrl = productId ? buildProductDetailUrl(productId) : '#';
		const imgUrl = normalizeImageUrl(productThumbnail);

		return (
			'<div class="yb-live-item-card">' +
			'<a href="' + escapeHtml(detailUrl) + '" class="yb-live-item-thumb-link">' +
			(imgUrl
				? '<img src="' + escapeHtml(imgUrl) + '" class="yb-live-item-img" alt="' + escapeHtml(productName) + '">'
				: '<div class="yb-live-item-empty">NO IMAGE</div>') +
			'</a>' +
			'<div class="yb-live-item-info">' +
			'<a hrrf="' + escapeHtml(detailUrl) + '" class="yb-live-item-txt">' + escapeHtml(productName) + '</a>' +
			(productSummary
				? '<div class="yb-live-item-sub">' + escapeHtml(productSummary) + '</div>'
				: '') +
			'<div class="yb-live-item-actions">' +
			'<a href="' + escapeHtml(detailUrl) + '" class="yb-live-btn yb-live-btn--line">상세보기</a>' +
			'</div>' +
			'</div>' +
			'</div>'
		);
	}).join('');
}

function stripHtmlTags(value) {
	return String(value || '')
		.replace(/<[^>]*>/g, ' ')
		.replace(/\s+/g, ' ')
		.trim();
}

function openLiveVideoModal(index) {
	const item = liveVideoItems[index];
	if (!item) return;

	const modal = document.getElementById('liveVideoModal');
	const frameWrap = document.getElementById('liveVideoFrameWrap');
	const infoWrap = document.getElementById('liveModalInfo');

	if (!modal || !frameWrap || !infoWrap) return;

	const embedUrl = getYoutubeEmbed(item.youtubeUrl);
	if (!embedUrl) return;

	frameWrap.innerHTML =
		'<iframe src="' + embedUrl + '" title="유튜브 영상" ' +
		'allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" ' +
		'allowfullscreen></iframe>';

	const benefitsHtml = (item.benefits || [])
		.map(function(b) {
			return '<li>' + escapeHtml(b) + '</li>';
		})
		.join('');

	infoWrap.innerHTML =
		'<div class="date-badge">' + escapeHtml(item.liveLabel || item.date || '추천 영상') + '</div>' +
		'<h2>' + escapeHtml(item.title || '') + '</h2>' +
		'<p>' + escapeHtml(item.description || item.desc || '') + '</p>' +
		'<ul>' + benefitsHtml + '</ul>';

	renderLiveProducts(item.products || []);

	modal.hidden = false;
	document.body.style.overflow = 'hidden';
}

function closeLiveVideoModal() {
	const modal = document.getElementById('liveVideoModal');
	const frameWrap = document.getElementById('liveVideoFrameWrap');

	if (frameWrap) {
		frameWrap.innerHTML = '';
	}
	if (modal) {
		modal.hidden = true;
	}
	document.body.style.overflow = '';
}

function renderLiveVideoCards() {
	const grid = document.getElementById('liveVideoGrid');
	const section = document.getElementById('liveTravelSection');

	if (!grid) return;

	if (!liveVideoItems || liveVideoItems.length === 0) {
		grid.innerHTML = '';
		if (section) section.style.display = 'none';
		return;
	}

	if (section) section.style.display = '';

	grid.innerHTML = liveVideoItems.map(function(item, index) {
		const thumb = getYoutubeThumb(item.youtubeUrl);

		return (
			'<article class="yb-live-card">' +
			'<button type="button" class="yb-live-thumb" onclick="openLiveVideoModal(' + index + ')">' +
			'<img src="' + escapeHtml(thumb) + '" alt="' + escapeHtml(item.title || '') + '" loading="lazy">' +
			'<span class="yb-live-play">▶</span>' +
			'</button>' +
			'<div class="yb-live-body">' +
			'<strong class="yb-live-title">' + escapeHtml(item.title || '') + '</strong>' +
			'<p class="yb-live-desc">' + escapeHtml(item.description || item.desc || '') + '</p>' +
			'</div>' +
			'</article>'
		);
	}).join('');
}

async function loadLiveVideos() {
  try {
    const apiBase = window.TOUR_API_URL || `${window.location.protocol}//${window.location.hostname}:14579`;
    const res = await fetch(apiBase + '/live-videos/display');
    if (!res.ok) {
      throw new Error('LIVE 영상 조회 실패');
    }

		const data = await res.json();
		liveVideoItems = Array.isArray(data) ? data : [];
		renderLiveVideoCards();
	} catch (e) {
		console.error('LIVE 영상 로드 실패:', e);
		const section = document.getElementById('liveTravelSection');
		const grid = document.getElementById('liveVideoGrid');

		if (grid) {
			grid.innerHTML = '<p style="color:#999; text-align:center; padding:40px 0;">등록된 LIVE 영상이 없습니다.</p>';
		}
		if (section && (!liveVideoItems || liveVideoItems.length === 0)) {
			section.style.display = 'none';
		}
	}
}

document.addEventListener('DOMContentLoaded', function() {
	loadLiveVideos();
});

window.addEventListener('scroll', function() {
    const banner = document.querySelector('.yb-fl-side');
    const footer = document.querySelector('footer');

    if (!banner || !footer) return;

    const initialTop = 480; 
    const stickyTop = 100;  
    const footerMargin = 30; 

    const footerTop = footer.offsetTop;
    const bannerHeight = banner.offsetHeight;
    const currentScrollY = window.scrollY;

    const bannerBottomWhenFixed = currentScrollY + stickyTop + bannerHeight;

    if (bannerBottomWhenFixed >= footerTop - footerMargin) {
        banner.style.position = 'absolute';
        banner.style.top = (footerTop - bannerHeight - footerMargin) + 'px';
    } 
    else if (currentScrollY > initialTop - stickyTop) {
        banner.style.position = 'fixed';
        banner.style.top = stickyTop + 'px';
    } 
    else {
        banner.style.position = 'absolute';
        banner.style.top = initialTop + 'px';
    }
});

