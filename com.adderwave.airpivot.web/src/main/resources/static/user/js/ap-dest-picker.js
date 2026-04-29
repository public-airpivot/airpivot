// AirPivot — 숙소 목적지 계층 드롭다운 (대권역 > 국가 > 도시)
// /api/hotel/search/options의 regions 데이터로 렌더
// 사용: APDestPicker.init({ trigger, panel, labelEl, countryInput, destInput, onSelect })

(function(global) {
  let cachedRegions = null;

  async function fetchRegions() {
    if (cachedRegions) return cachedRegions;
    const res = await fetch('/api/hotel/search/options');
    if (!res.ok) throw new Error('search options fetch failed');
    const data = await res.json();
    cachedRegions = data.regions || [];
    return cachedRegions;
  }

  async function init(opts) {
    const trigger = opts.trigger;
    const panel = opts.panel;
    const labelEl = opts.labelEl;
    const countryInput = opts.countryInput;
    const destInput = opts.destInput;
    if (!trigger || !panel || !labelEl || !countryInput || !destInput) return;

    let regions = [];
    try {
      regions = await fetchRegions();
    } catch (e) {
      labelEl.textContent = '목적지 목록을 불러올 수 없습니다';
      return;
    }
    if (!regions.length) {
      labelEl.textContent = '등록된 호텔이 없습니다';
      return;
    }

    let activeRegion = regions[0].name;
    render(panel, regions, activeRegion, (dest, country) => {
      countryInput.value = country.code;
      destInput.value = dest.code;
      labelEl.textContent = dest.name + ' · ' + country.nameKo;
      labelEl.classList.remove('is-placeholder');
      setOpen(false);
      if (typeof opts.onSelect === 'function') opts.onSelect(dest, country);
    });

    function setOpen(open) {
      panel.hidden = !open;
      trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
      trigger.classList.toggle('is-open', open);
    }

    trigger.addEventListener('click', function(e) {
      e.stopPropagation();
      setOpen(panel.hidden);
    });

    document.addEventListener('click', function(e) {
      if (!panel.contains(e.target) && !trigger.contains(e.target)) setOpen(false);
    });

    document.addEventListener('keydown', function(e) {
      if (e.key === 'Escape') setOpen(false);
    });
  }

  function render(panel, regions, activeRegion, onPick) {
    panel.innerHTML = '';
    const tabs = document.createElement('div');
    tabs.className = 'ap-dest-tabs';
    const content = document.createElement('div');
    content.className = 'ap-dest-countries';

    regions.forEach(function(r) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'ap-dest-tab' + (r.name === activeRegion ? ' is-active' : '');
      btn.textContent = r.name;
      btn.addEventListener('click', function() {
        activeRegion = r.name;
        tabs.querySelectorAll('.ap-dest-tab').forEach(function(t) { t.classList.remove('is-active'); });
        btn.classList.add('is-active');
        renderCountries(content, r.countries || [], onPick);
      });
      tabs.appendChild(btn);
    });

    panel.appendChild(tabs);
    panel.appendChild(content);

    const initial = regions.find(function(r) { return r.name === activeRegion; }) || regions[0];
    renderCountries(content, initial.countries || [], onPick);
  }

  function renderCountries(container, countries, onPick) {
    container.innerHTML = '';
    if (!countries.length) {
      const empty = document.createElement('div');
      empty.className = 'ap-dest-empty';
      empty.textContent = '해당 지역에 등록된 호텔이 없습니다';
      container.appendChild(empty);
      return;
    }
    countries.forEach(function(c) {
      const group = document.createElement('div');
      group.className = 'ap-dest-country-group';

      const head = document.createElement('div');
      head.className = 'ap-dest-country-name';
      head.textContent = c.nameKo;
      group.appendChild(head);

      const list = document.createElement('div');
      list.className = 'ap-dest-city-list';
      (c.destinations || []).forEach(function(d) {
        const cityBtn = document.createElement('button');
        cityBtn.type = 'button';
        cityBtn.className = 'ap-dest-city';
        cityBtn.innerHTML = '<span class="ap-dest-city-name">' + escapeHtml(d.name) + '</span>' +
          ' <small class="ap-dest-city-count">(' + (d.hotelCount || 0) + ')</small>';
        cityBtn.addEventListener('click', function() { onPick(d, c); });
        list.appendChild(cityBtn);
      });
      group.appendChild(list);

      container.appendChild(group);
    });
  }

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, function(m) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m];
    });
  }

  global.APDestPicker = { init: init };
})(window);
