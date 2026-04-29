<template>
<div class="hv-detail" v-if="info">
      <!-- 상단 도시 링크 -->
      <div class="hv-breadcrumb">
        <a class="hv-breadcrumb-link" @click="$router.push('/user/hotel/search?destinationCode=' + info.destinationCode)">← {{info.destinationName}} 모든 숙소</a>
      </div>

      <!-- 상단 호텔 정보 -->
      <div class="hv-detail-head">
        <div>
          <h1 class="hv-detail-title">{{info.nameKo || info.nameEn}}</h1>
          <div class="hv-detail-meta">
            <span class="hv-card-tag hv-card-tag--sm">{{info.accommodationTag||'호텔'}}</span>
            <span class="hv-card-stars">{{'★'.repeat(info.starRating||0)}}</span>
            <span class="hv-detail-loc">{{countryNameKo}} · {{info.destinationName}}</span>
          </div>
        </div>
        <div class="hv-detail-head-right">
          <div class="hv-detail-head-price" v-if="info.salePrice > 0">
            <div class="hv-price-big">₩{{Number(info.salePrice).toLocaleString()}}~</div>
            <div class="hv-price-sub">1박 기준</div>
          </div>
          <button class="hv-btn hv-btn--primary" @click="scrollToSection('sec-rooms')">객실 선택</button>
        </div>
      </div>

      <!-- 5장 이미지 그리드 -->
      <div class="hv-gallery-grid" @click="openLightbox(0)">
        <div class="hv-gallery-main"><img :src="galleryImages[0]" v-if="galleryImages[0]" /></div>
        <div class="hv-gallery-sub">
          <div v-for="(img, i) in galleryImages.slice(1,5)" :key="i" class="hv-gallery-sub-item" @click.stop="openLightbox(i+1)">
            <img :src="img" />
            <div v-if="i===3 && images.length > 5" class="hv-gallery-more">+{{images.length - 5}}장</div>
          </div>
        </div>
      </div>

      <!-- 라이트박스 (Teleport로 body에 직접 렌더링하여 #hotel-app 스태킹 컨텍스트 탈출) -->
      <Teleport to="body">
        <div class="hv-lightbox" v-if="lightboxOpen" @click="lightboxOpen=false">
          <button type="button" class="hv-lb-close" aria-label="이미지 닫기" title="닫기" @click.stop="lightboxOpen=false">✕</button>
          <button class="hv-lb-prev" @click.stop="lbIdx=(lbIdx-1+lbFiltered.length)%lbFiltered.length">‹</button>
          <img :src="lbCurrentSrc" class="hv-lb-img" @click.stop />
          <button class="hv-lb-next" @click.stop="lbIdx=(lbIdx+1)%lbFiltered.length">›</button>
          <div class="hv-lb-counter">{{lbIdx+1}} / {{lbFiltered.length}}</div>
          <div class="hv-lb-filters" @click.stop>
            <button :class="{active:lbFilter===''}" @click="lbFilter=''; lbIdx=0">전체</button>
            <button v-for="t in imageTypes" :key="t" :class="{active:lbFilter===t}" @click="lbFilter=t; lbIdx=0">{{typeLabel(t)}}</button>
          </div>
        </div>
      </Teleport>

      <!-- 스티키 서브네비 -->
      <nav class="hv-subnav" id="subnav">
        <a v-for="t in navTabs" :key="t.id" :class="['hv-subnav-link', {active: activeNav===t.id}]" @click="scrollToSection(t.id)">{{t.label}}</a>
      </nav>

      <!-- 개요 -->
      <section id="sec-overview" class="hv-sec">
        <h2 class="hv-sec-title">개요</h2>
        <p class="hv-sec-text">{{info.descriptionKo || info.description || '설명 없음'}}</p>
        <div class="hv-facility-chips" v-if="mainFacilities.length">
          <span v-for="f in mainFacilities" :key="f" class="hv-facility-chip">{{f}}</span>
        </div>
        <div class="hv-checkin-info" v-if="checkInTime || checkOutTime">
          체크인 {{checkInTime || '-'}} · 체크아웃 {{checkOutTime || '-'}}
        </div>
      </section>

      <!-- 객실 -->
      <section id="sec-rooms" class="hv-sec">
        <h2 class="hv-sec-title">객실 선택</h2>
        <div v-for="r in availableRooms" :key="r.room.roomId" class="hv-room">
          <div class="hv-room-img" @click="openRoomLightbox(r.room.roomCode)" style="cursor:pointer;">
            <img v-if="getRoomImage(r.room.roomCode)" :src="getRoomImage(r.room.roomCode)" />
            <div v-else class="hv-room-img-placeholder"></div>
          </div>
          <div class="hv-room-info">
            <h3 class="hv-room-name">{{r.room.roomName}}</h3>
            <div class="hv-room-specs">
              <span v-if="r.room.roomSize">{{r.room.roomSize}}㎡</span>
              <span>{{r.room.minPax}}~{{r.room.maxPax}}명</span>
              <span v-if="r.room.characteristicName">{{r.room.characteristicName}}</span>
            </div>
            <div class="hv-room-facilities" v-if="r.facilities && r.facilities.length">
              <span v-for="f in getRoomFacilityLabels(r.facilities)" :key="f" class="hv-room-fac-chip">{{f}}</span>
            </div>
          </div>
          <div class="hv-room-price-area">
            <div class="hv-room-price" v-if="r.salePrice">₩{{Number(r.salePrice).toLocaleString()}}</div>
            <div class="hv-room-per">/ 1박</div>
            <div class="hv-room-remain" v-if="!r.room.availableRooms || r.room.availableRooms <= 0" style="color:#94a3b8;font-weight:800;">매진</div>
            <div class="hv-room-remain" v-else-if="r.room.availableRooms <= 2">잔여 {{r.room.availableRooms}}실</div>
            <div v-else style="font-size:12px;color:#6b7280;">잔여 {{r.room.availableRooms}}실</div>
            <button v-if="r.room.availableRooms && r.room.availableRooms > 0" class="hv-btn hv-btn--primary hv-btn--sm" @click="goBooking(r.room)">예약하기</button>
            <button v-else class="hv-btn hv-btn--sm" disabled style="opacity:.4;cursor:not-allowed;background:#f1f5f9;color:#94a3b8;border-color:#e2e8f0;">예약 마감</button>
          </div>
        </div>
        <p v-if="roomsLoading" class="hv-empty">객실 로딩중</p>
        <p v-else-if="!roomData.length" class="hv-empty">객실 정보 없음</p>
      </section>

      <!-- 시설 -->
      <section id="sec-facilities" class="hv-sec">
        <h2 class="hv-sec-title">시설 및 서비스</h2>
        <div class="hv-facility-grid">
          <div v-for="g in facilityGroups" :key="g.name" class="hv-facility-cat">
            <h4>{{g.name}}</h4>
            <ul><li v-for="f in g.items" :key="f">{{f}}</li></ul>
          </div>
        </div>
      </section>

      <!-- 위치 -->
      <section id="sec-location" class="hv-sec">
        <h2 class="hv-sec-title">위치</h2>
        <div id="hotelMap" class="hv-map"></div>
        <div v-if="interestPoints.length" class="hv-poi-sec">
          <h4>주변 관광지</h4>
          <ul><li v-for="p in interestPoints" :key="p.pointId">{{p.poiName}} — {{p.distance}}m</li></ul>
        </div>
        <div v-if="terminals.length" class="hv-poi-sec">
          <h4>공항/역</h4>
          <ul><li v-for="t in terminals" :key="t.terminalId">{{t.terminalName||t.terminalCode}} ({{t.terminalType==='A'?'공항':'항구'}}) — {{t.distance}}km</li></ul>
        </div>
      </section>

      <!-- 주변 숙소 -->
      <section v-if="nearbyHotels.length" class="hv-sec">
        <h2 class="hv-sec-title">{{info.destinationName}} 주변 숙소</h2>
        <div class="hv-scroll-row">
          <div v-for="h in nearbyHotels" :key="h.hotelCode" class="hv-card-v" @click="goNearby(h.hotelCode)">
            <div class="hv-card-v-img"><img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" /><span v-if="h.accommodationTag && h.accommodationTag!=='호텔'" class="hv-card-tag">{{h.accommodationTag}}</span></div>
            <div class="hv-card-v-body">
              <div class="hv-card-v-name">{{h.nameKo || h.nameEn}}</div>
              <div class="hv-card-v-loc">{{'★'.repeat(h.starRating||0)}}</div>
              <div class="hv-card-v-bottom">
                <span class="hv-card-price" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 최근 확인한 숙소 -->
      <section v-if="recentHotels.length" class="hv-sec">
        <h2 class="hv-sec-title">최근 확인한 숙소</h2>
        <div class="hv-scroll-row">
          <div v-for="h in recentHotels" :key="h.hotelCode" class="hv-mini-card" @click="goNearby(h.hotelCode)">
            <img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" class="hv-mini-img" />
            <div class="hv-mini-info">
              <div class="hv-mini-name">{{h.nameKo || h.nameEn}}</div>
              <div class="hv-mini-sub">{{'★'.repeat(h.starRating||0)}}</div>
              <div class="hv-mini-price" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 하단 플로팅바 제거됨 — 갤러리 우측하단에 [객실선택] 버튼으로 대체 -->
    </div>
    <div v-else class="hv-loading">로딩 중...</div>
</template>

<script>
import { hotelApi } from "../api"
import L from "leaflet"
import "leaflet/dist/leaflet.css"

function toLocalDateString(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function getDefaultStayDates() {
  const checkIn = new Date();
  checkIn.setHours(12, 0, 0, 0);
  checkIn.setDate(checkIn.getDate() + 2);

  const checkOut = new Date(checkIn);
  checkOut.setDate(checkOut.getDate() + 1);

  return {
    checkIn: toLocalDateString(checkIn),
    checkOut: toLocalDateString(checkOut)
  };
}

export default {
  name: "HotelDetail",
  data() {
    return {
      info: null, images: [], facilities: [], interestPoints: [], terminals: [], roomData: [],
      nearbyHotels: [], recentHotels: [],
      countryNameKo: '', exchangeRate: 1450,
      roomsLoading: true,
      activeNav: 'sec-overview', showBottomBar: true,
      lightboxOpen: false, lbIdx: 0, lbFilter: '',
      navTabs: [
        {id:'sec-overview',label:'개요'},{id:'sec-rooms',label:'객실'},
        {id:'sec-facilities',label:'시설'},{id:'sec-location',label:'위치'}
      ]
    };
  },
  computed: {
    galleryImages() {
      return this.images.slice(0, 5).map(img => this.imgSrc(img));
    },
    imageTypes() { return [...new Set(this.images.map(i => i.imageType))].filter(Boolean); },
    lbFiltered() {
      return this.lbFilter ? this.images.filter(i => i.imageType === this.lbFilter) : this.images;
    },
    lbCurrentSrc() {
      const filtered = this.lbFiltered;
      const idx = Math.min(this.lbIdx, filtered.length - 1);
      return filtered[idx] ? this.imgSrc(filtered[idx]) : '';
    },
    mainFacilities() {
      const keywords = ['Wi-fi','Swimming','Gym','Fitness','Spa','Restaurant','Bar','Parking','Elevator','Room service','Laundry','Airport shuttle','Air conditioning','Safe'];
      return this.facilities
        .filter(f => (f.facilityGroup === 70 || f.facilityGroup === 73 || f.facilityGroup === 74) && f.yesOrNo !== false)
        .map(f => f.description).filter(d => d && keywords.some(k => d.toLowerCase().includes(k.toLowerCase())))
        .slice(0, 12);
    },
    checkInTime() { const f = this.facilities.find(f => f.facilityCode === 260 && f.facilityGroup === 70); return f ? f.timeFrom : null; },
    checkOutTime() { const f = this.facilities.find(f => f.facilityCode === 390 && f.facilityGroup === 70); return f ? f.timeTo || f.timeFrom : null; },
    facilityGroups() {
      const map = {70:'일반 시설',71:'식음료',72:'비즈니스',73:'레저·엔터테인먼트',74:'스파·웰니스',90:'스포츠'};
      const groups = [];
      Object.entries(map).forEach(([code, name]) => {
        const items = this.facilities.filter(f => f.facilityGroup === parseInt(code) && f.yesOrNo !== false).map(f => f.description).filter(Boolean);
        if (items.length) groups.push({name, items: items.slice(0, 10)});
      });
      return groups;
    },
    availableRooms() {
      return this.roomData.filter(r => r.room.availableRooms && r.room.availableRooms > 0);
    }
  },
  async created() {
    const code = this.$route.params.code;
    // 최근 확인에 추가
    let recent = JSON.parse(localStorage.getItem('hv_recent') || '[]');
    recent = recent.filter(c => c !== parseInt(code));
    recent.unshift(parseInt(code));
    localStorage.setItem('hv_recent', JSON.stringify(recent.slice(0, 10)));

    try {
      const data = await hotelApi.getDetail(code);
      this.info = data.info;
      this.images = data.images || [];
      this.facilities = data.facilities || [];
      this.interestPoints = data.interestPoints || [];
      this.terminals = data.terminals || [];
      this.countryNameKo = data.countryNameKo || '';
      this.exchangeRate = data.exchangeRate || 1450;
      try {
        const roomsData = await hotelApi.getRooms(code);
        this.roomData = roomsData.rooms || [];
      } finally {
        this.roomsLoading = false;
      }
      // 데이터 로드 후 지도 초기화
      this.$nextTick(() => setTimeout(() => this.initMap(), 300));

      // 주변 숙소
      try { this.nearbyHotels = await hotelApi.getNearbyHotels(code, 8); } catch(e) {}

      // 최근 확인한 숙소
      const recentCodes = JSON.parse(localStorage.getItem('hv_recent') || '[]').filter(c => c !== parseInt(code));
      if (recentCodes.length) { try { this.recentHotels = await hotelApi.getHotelsByCode(recentCodes); } catch(e) {} }
    } catch(e) {
      this.roomsLoading = false;
      console.error(e);
    }
  },
  mounted() {
    // 섹션 감지
    this.$nextTick(() => {
      const observer = new IntersectionObserver(entries => {
        entries.forEach(e => { if (e.isIntersecting) this.activeNav = e.target.id; });
      }, {threshold: 0.1});
      this.navTabs.forEach(t => { const el = document.getElementById(t.id); if (el) observer.observe(el); });
    });
  },
  methods: {
    imgSrc(img) { return img.imagePath || ''; },
    typeLabel(type) { return {GEN:'외관',HAB:'객실',RES:'레스토랑',COM:'로비',PIS:'수영장',BAR:'바',DEP:'스포츠',TER:'테라스',PLA:'해변',CON:'회의실'}[type] || type; },
    openLightbox(idx) { this.lbFilter = ''; this.lbIdx = idx; this.lightboxOpen = true; },
    openRoomLightbox(roomCode) {
      const roomType = roomCode.split('.')[0];
      // HAB 이미지 중 해당 객실 타입 필터
      const roomImages = this.images.filter(i => i.imageType === 'HAB' && i.roomCode && i.roomCode.startsWith(roomType));
      if (roomImages.length) {
        this.lbFilter = 'HAB';
        // 해당 객실의 첫 번째 이미지 인덱스를 찾기
        const habImages = this.images.filter(i => i.imageType === 'HAB');
        const idx = habImages.findIndex(i => i.roomCode && i.roomCode.startsWith(roomType));
        this.lbIdx = idx >= 0 ? idx : 0;
      } else {
        this.lbFilter = 'HAB';
        this.lbIdx = 0;
      }
      this.lightboxOpen = true;
    },
    goNearby(code) {
      window.location.href = '/user/hotel/detail/' + code;
    },
    scrollToSection(id) {
      document.getElementById(id)?.scrollIntoView({behavior:'smooth',block:'start'});
      if (id === 'sec-location') setTimeout(() => this.initMap(), 500);
    },
    getRoomFacilityLabels(facilities) {
      if (!facilities) return [];
      const labels = [];
      const keyMap = {10:'욕실',261:'Wi-Fi',180:'에어컨',287:'금연',288:'TV',289:'미니바',278:'금고',276:'헤어드라이어',279:'책상',281:'슬리퍼',295:'면적'};
      facilities.forEach(f => {
        if (f.yesOrNo === false) return;
        const label = keyMap[f.facilityCode];
        if (label && label !== '면적') labels.push(label);
      });
      return [...new Set(labels)].slice(0, 6);
    },
    getRoomImage(roomCode) {
      // 1) roomCode 정확 매칭
      let img = this.images.find(i => i.imageType === 'HAB' && i.roomCode === roomCode);
      // 2) roomType(점 앞부분) 매칭
      if (!img) {
        const roomType = roomCode.split('.')[0];
        img = this.images.find(i => i.imageType === 'HAB' && i.roomCode && i.roomCode.startsWith(roomType));
      }
      // 3) HAB 아무거나
      if (!img) img = this.images.find(i => i.imageType === 'HAB');
      // 4) GEN 아무거나
      if (!img) img = this.images.find(i => i.imageType === 'GEN');
      return img ? this.imgSrc(img) : null;
    },
    goBooking(room) {
      const q = this.$route.query;
      const defaultStay = getDefaultStayDates();
      const query = {
        hotelCode:this.info.hotelCode,
        roomCode:room.roomCode,
        checkIn:q.checkIn || defaultStay.checkIn,
        checkOut:q.checkOut || defaultStay.checkOut
      };
      // 실시간 모드: rateKey 전달
      const rd = this.roomData.find(r => r.room.roomCode === room.roomCode);
      if (rd && rd.rateKey) query.rateKey = rd.rateKey;
      this.$router.push({path:'/user/hotel/booking', query});
    },
    initMap() {
      if (!this.info || !this.info.latitude || this._map) return;
      const lat = parseFloat(this.info.latitude), lng = parseFloat(this.info.longitude);
      this._map = L.map('hotelMap').setView([lat, lng], 14);
      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {attribution:'OpenStreetMap'}).addTo(this._map);
      L.marker([lat, lng]).addTo(this._map).bindPopup(this.info.nameKo || this.info.nameEn).openPopup();
    }
  },
  watch: {
    activeNav(val) { if (val === 'sec-location') this.$nextTick(() => this.initMap()); }
  }

}
</script>
