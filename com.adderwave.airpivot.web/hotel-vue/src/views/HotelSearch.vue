<template>
<div class="hv-search-page">
      <!-- 좌측 필터 사이드바 -->
      <aside class="hv-sidebar">
        <div class="hv-sidebar-head">
          <strong>검색 조건</strong>
          <button class="hv-link-muted" @click="resetFilters">초기화</button>
        </div>

        <!-- 인기 필터 칩 -->
        <div class="hv-filter-chips">
          <button :class="['hv-chip', 'hv-chip--quick', {active: filters.hasBreakfast}]" @click="filters.hasBreakfast=!filters.hasBreakfast; pushFilterState()">조식 포함</button>
          <button :class="['hv-chip', 'hv-chip--quick', {active: starChecks.includes(5)}]" @click="toggleStar(5)">5성급</button>
          <button :class="['hv-chip', 'hv-chip--quick', {active: starChecks.includes(4)}]" @click="toggleStar(4)">4성급</button>
          <button :class="['hv-chip', 'hv-chip--quick', {active: starChecks.includes(3)}]" @click="toggleStar(3)">3성급</button>
        </div>

        <!-- 가격 범위 -->
        <details class="hv-filter-group" open>
          <summary>1박당 요금</summary>
          <div v-if="!priceBounds.max" class="hv-price-empty">가격 데이터가 없습니다</div>
          <div v-else class="hv-price-filter">
            <div class="hv-price-boxes">
              <div class="hv-price-box">
                <div class="hv-price-box-label">최소</div>
                <div class="hv-price-box-value">₩{{formatInt(priceSlider.min)}}</div>
              </div>
              <div class="hv-price-box">
                <div class="hv-price-box-label">최대</div>
                <div class="hv-price-box-value">₩{{formatInt(priceSlider.max)}}</div>
              </div>
            </div>
            <div class="hv-price-hist" :aria-label="`가격 분포 ${priceHistBins.length}개 구간`">
              <div v-for="(c, i) in priceHistBins" :key="i"
                   :class="['hv-price-hist-bar', {'hv-price-hist-bar--in': isBinInRange(i)}]"
                   :style="{height: binHeight(c) + '%'}"></div>
            </div>
            <div class="hv-price-slider">
              <div class="hv-price-slider-track">
                <div class="hv-price-slider-range" :style="priceRangeStyle"></div>
              </div>
              <input type="range" class="hv-price-slider-input hv-price-slider-input--min"
                     :min="priceBounds.min" :max="priceBounds.max" :step="priceStep"
                     :value="priceSlider.min"
                     @input="onPriceMinInput"
                     @change="onPriceSliderChange"
                     aria-label="최소 금액" />
              <input type="range" class="hv-price-slider-input hv-price-slider-input--max"
                     :min="priceBounds.min" :max="priceBounds.max" :step="priceStep"
                     :value="priceSlider.max"
                     @input="onPriceMaxInput"
                     @change="onPriceSliderChange"
                     aria-label="최대 금액" />
            </div>
          </div>
        </details>

        <!-- 성급 -->
        <details class="hv-filter-group" open>
          <summary>성급</summary>
          <label v-for="s in [5,4,3,2,1]" :key="s" class="hv-filter-check">
            <input type="checkbox" :value="s" v-model="starChecks" @change="onStarChange()" />
            <span class="hv-filter-stars" :aria-label="`${s}성급`">{{'★'.repeat(s)}}</span>
          </label>
        </details>

        <!-- 숙소 유형 -->
        <details class="hv-filter-group" open>
          <summary>숙소 유형</summary>
          <label class="hv-filter-check"><input type="radio" name="accType" value="" v-model="filters.accommodationTag" @change="pushFilterState()" /> 전체</label>
          <label v-for="t in accTypes" :key="t" class="hv-filter-check">
            <input type="radio" name="accType" :value="t" v-model="filters.accommodationTag" @change="pushFilterState()" /> {{t}}
          </label>
        </details>

        <!-- 추천 테마 -->
        <details class="hv-filter-group">
          <summary>추천 테마</summary>
          <label class="hv-filter-check"><input type="radio" name="themeFilter" value="" v-model="filters.segment" @change="pushFilterState()" /> 전체</label>
          <label v-for="f in themeFilters" :key="f.value" class="hv-filter-check">
            <input type="radio" name="themeFilter" :value="f.value" v-model="filters.segment" @change="pushFilterState()" /> {{f.label}}
          </label>
        </details>
      </aside>

      <!-- 우측 리스트 -->
      <div class="hv-list-area">
        <!-- 정렬 탭 -->
        <div class="hv-sort-tabs">
          <button v-for="s in sorts" :key="s.value" :class="['hv-sort-tab', {active: sort===s.value}]" @click="setSort(s.value)">{{s.label}}</button>
          <span class="hv-result-count">{{total}}개 호텔</span>
        </div>

        <!-- 카드 리스트 (가로형) -->
        <div v-for="h in hotels" :key="h.hotelCode" class="hv-hcard" @click="goDetail(h.hotelCode)">
          <div class="hv-hcard-img">
            <img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" loading="lazy" />
          </div>
          <div class="hv-hcard-body">
            <div class="hv-hcard-top">
              <h3 class="hv-hcard-name">{{h.nameKo || h.nameEn}}</h3>
              <span class="hv-card-tag hv-card-tag--sm">{{h.accommodationTag||'호텔'}}</span>
              <span class="hv-card-stars">{{'★'.repeat(h.starRating||0)}}</span>
            </div>
            <div class="hv-hcard-loc">{{h.countryNameKo}} · {{h.destinationName}}</div>
            <div class="hv-hcard-tags">
              <span v-if="h.hasBreakfast" class="hv-tag hv-tag--green">조식 포함</span>
              <span v-for="s in getSegments(h.segmentsCsv)" :key="s" class="hv-tag">{{s}}</span>
            </div>
          </div>
          <div class="hv-hcard-price">
            <div class="hv-hcard-price-label">1박</div>
            <div class="hv-hcard-price-value" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</div>
            <div class="hv-hcard-price-tax">세금 포함</div>
          </div>
        </div>

        <div v-if="loading" class="hv-loading">로딩 중...</div>
        <div v-if="!loading && !hotels.length" class="hv-empty">검색 결과가 없습니다</div>
        <div ref="sentinel" class="hv-sentinel"></div>
      </div>

      <!-- 모바일 필터 버튼 -->
      <button class="hv-mobile-filter-btn" @click="showMobileFilter=!showMobileFilter">검색 조건</button>
    </div>
</template>

<script>
import { hotelApi } from "../api"
import { buildRouteQuery, parseRouteState } from "./hotelSearchState"

export default {
  name: "HotelSearch",
  data() {
    return {
      hotels: [], total: 0, page: 0, loading: false, hasMore: true,
      sort: 'ranking', filters: { starRating: '', priceRange: '', hasBreakfast: false, accommodationTag: '', segment: '' },
      starChecks: [],
      showMobileFilter: false,
      themeFilters: [],
      accTypes: ['호텔', '리조트', '아파트먼트', '부티크', '게스트하우스'],
      // 가격 히스토그램 + 범위 슬라이더 상태
      priceBounds: { min: 0, max: 0 },
      priceSlider: { min: 0, max: 0 },
      priceHistBins: [],
      priceHistMax: 0,
      priceStep: 1000,
      sorts: [
        {value: 'ranking', label: '추천순'}, {value: 'priceLow', label: '가격 낮은순'},
        {value: 'priceHigh', label: '가격 높은순'}, {value: 'starHigh', label: '성급순'}, {value: 'name', label: '이름순'}
      ]
    };
  },
  computed: {
    priceRangeStyle() {
      const b = this.priceBounds;
      const s = this.priceSlider;
      if (!b.max || b.max <= b.min) return { left: '0%', width: '0%' };
      const span = b.max - b.min;
      const left = ((s.min - b.min) / span) * 100;
      const right = ((s.max - b.min) / span) * 100;
      return { left: left + '%', width: Math.max(0, right - left) + '%' };
    }
  },
  async created() {
    await this.loadFilterOptions();
    this.applyRouteState();
    this.doSearch();
  },
  mounted() {
    const observer = new IntersectionObserver(entries => {
      if (entries[0].isIntersecting && this.hasMore && !this.loading) this.loadMore();
    });
    this.$nextTick(() => { if (this.$refs.sentinel) observer.observe(this.$refs.sentinel); });
  },
  methods: {
    async loadFilterOptions() {
      try {
        const options = await hotelApi.getSearchOptions();
        this.themeFilters = (options.segments || []).map(value => ({ value, label: value }));
        if (options.accommodationTypes?.length) {
          this.accTypes = options.accommodationTypes;
        }
      } catch (e) {
        console.error(e);
      }
    },
    applyRouteState() {
      const state = parseRouteState(this.$route.query);
      this.sort = state.sort;
      this.filters = state.filters;
      this.starChecks = state.starChecks;
    },
    async pushFilterState() {
      const nextQuery = buildRouteQuery(this.$route.query, this.filters, this.sort);
      const nextQueryString = new URLSearchParams(nextQuery).toString();
      const currentQueryString = new URLSearchParams(this.$route.query).toString();
      if (nextQueryString === currentQueryString) {
        await this.doSearch();
        return;
      }
      await this.$router.replace({ path: this.$route.path, query: nextQuery });
      this.applyRouteState();
      await this.doSearch();
    },
    async doSearch() {
      this.searchId = (this.searchId || 0) + 1;
      this.page = 0;
      this.hotels = [];
      this.total = 0;
      this.hasMore = true;
      this.loading = false;
      await this.loadMore(this.searchId);
    },
    async loadMore(searchId) {
      const myId = searchId != null ? searchId : this.searchId;
      if (this.loading) return;
      this.loading = true;
      const isFirstPage = this.page === 0;
      try {
        const q = Object.fromEntries(new URLSearchParams(new URLSearchParams(this.$route.query).toString()));
        delete q.chainOnly;
        const params = { ...q, sort: this.sort, page: this.page, size: 20 };
        if (this.filters.starRating) params.starRating = this.filters.starRating;
        if (this.filters.priceRange) params.priceRange = this.filters.priceRange;
        if (this.filters.hasBreakfast) params.hasBreakfast = true;
        if (this.filters.accommodationTag) params.accommodationTag = this.filters.accommodationTag;
        if (this.filters.segment) params.segment = this.filters.segment;
        const data = await hotelApi.search(params);
        if (myId !== this.searchId) return;
        if (isFirstPage) {
          // 가격 필터 제외 나머지 필터 적용 결과의 분포 (서버에서 제공)
          this.rebuildPriceStats(data.allSalePrices || []);
        }
        this.hotels.push(...data.content);
        this.total = data.totalElements;
        this.hasMore = this.page < data.totalPages - 1;
        this.page++;
      } catch(e) { console.error(e); }
      this.loading = false;
    },
    goDetail(code) { this.$router.push({ path: '/user/hotel/detail/' + code, query: this.$route.query }); },
    getSegments(csv) { return csv ? csv.split(',').map(s=>s.trim()).filter(s=>s).slice(0,2) : []; },
    toggleStar(val) {
      const num = Number(val);
      const idx = this.starChecks.indexOf(num);
      if (idx >= 0) this.starChecks.splice(idx, 1);
      else this.starChecks.push(num);
      this.filters.starRating = this.starChecks.length ? this.starChecks.join(',') : '';
      this.pushFilterState();
    },
    onStarChange() {
      this.filters.starRating = this.starChecks.length ? this.starChecks.join(',') : '';
      this.pushFilterState();
    },
    setSort(sort) {
      this.sort = sort;
      this.pushFilterState();
    },
    resetFilters() {
      this.filters = {starRating:'',priceRange:'',hasBreakfast:false,accommodationTag:'',segment:''};
      this.starChecks = [];
      this.sort = 'ranking';
      this.pushFilterState();
    },
    formatInt(n) {
      const v = Number(n);
      if (!Number.isFinite(v)) return '0';
      return Math.round(v).toLocaleString('ko-KR');
    },
    rebuildPriceStats(priceList) {
      const nums = (priceList || []).map(Number).filter(n => Number.isFinite(n) && n > 0);
      if (!nums.length) {
        this.priceBounds = { min: 0, max: 0 };
        this.priceHistBins = [];
        this.priceHistMax = 0;
        this.priceSlider = { min: 0, max: 0 };
        return;
      }
      // 안전한 min/max (spread 사용 시 많은 원소에서 stack overflow 위험)
      let rawMin = nums[0], rawMax = nums[0];
      for (const n of nums) {
        if (n < rawMin) rawMin = n;
        if (n > rawMax) rawMax = n;
      }
      // 비정상 가격 호텔은 관리자에서 수동 숨김 처리하므로, 여기서는 실제 최대값을 그대로 사용
      // 1000원 단위로 정렬된 경계
      const min = Math.floor(rawMin / 1000) * 1000;
      const max = Math.max(min + 1000, Math.ceil(rawMax / 1000) * 1000);
      const width = max - min;
      // 가격 편차에 따라 bin 수 적응: 편차 작으면 bin 적게(막대 굵게, 선택 편하게)
      let BIN;
      if (width <= 50000) BIN = 10;
      else if (width <= 150000) BIN = 15;
      else if (width <= 400000) BIN = 20;
      else BIN = 25;
      const binSize = width / BIN;
      const bins = new Array(BIN).fill(0);
      for (const n of nums) {
        let idx = Math.floor((n - min) / binSize);
        if (idx >= bins.length) idx = bins.length - 1; // outlier(>max)는 마지막 bin에 몰아넣음
        if (idx < 0) idx = 0;
        bins[idx]++;
      }
      let binMax = 0;
      for (const c of bins) if (c > binMax) binMax = c;
      this.priceBounds = { min, max };
      this.priceHistBins = bins;
      this.priceHistMax = Math.max(1, binMax);
      // step: 편차가 작을수록 세밀하게. 1000원 최소
      const stepBase = width <= 50000 ? 500 : width <= 150000 ? 1000 : width <= 400000 ? 2000 : Math.round(width / 500 / 1000) * 1000;
      this.priceStep = Math.max(500, stepBase);
      this.syncSliderFromFilter();
    },
    syncSliderFromFilter() {
      const b = this.priceBounds;
      if (!b.max || b.max <= b.min) {
        this.priceSlider = { min: 0, max: 0 };
        return;
      }
      const r = this.filters.priceRange;
      if (!r || !r.includes('~')) {
        this.priceSlider = { min: b.min, max: b.max };
        return;
      }
      const [loStr, hiStr] = r.split('~');
      let sMin = loStr && loStr.trim() !== '' ? Number(loStr) : b.min;
      let sMax = hiStr && hiStr.trim() !== '' ? Number(hiStr) : b.max;
      if (!Number.isFinite(sMin)) sMin = b.min;
      if (!Number.isFinite(sMax)) sMax = b.max;
      sMin = Math.max(b.min, Math.min(sMin, b.max));
      sMax = Math.max(b.min, Math.min(sMax, b.max));
      if (sMin >= sMax) { sMin = b.min; sMax = b.max; }
      this.priceSlider = { min: sMin, max: sMax };
    },
    onPriceMinInput(e) {
      const v = Number(e.target.value);
      if (!Number.isFinite(v)) return;
      const cap = this.priceSlider.max - this.priceStep;
      this.priceSlider = { ...this.priceSlider, min: Math.min(v, cap) };
    },
    onPriceMaxInput(e) {
      const v = Number(e.target.value);
      if (!Number.isFinite(v)) return;
      const floor = this.priceSlider.min + this.priceStep;
      this.priceSlider = { ...this.priceSlider, max: Math.max(v, floor) };
    },
    onPriceSliderChange() {
      const b = this.priceBounds;
      const s = this.priceSlider;
      const atMinEdge = s.min <= b.min;
      const atMaxEdge = s.max >= b.max;
      // 슬라이더가 max 엣지에 있으면 p99 이상 outlier도 포함되도록 max를 열어둠
      let next;
      if (atMinEdge && atMaxEdge) next = '';
      else if (atMaxEdge) next = `${Math.round(s.min)}~`;
      else if (atMinEdge) next = `~${Math.round(s.max)}`;
      else next = `${Math.round(s.min)}~${Math.round(s.max)}`;
      if (this.filters.priceRange === next) return;
      this.filters.priceRange = next;
      this.pushFilterState();
    },
    isBinInRange(i) {
      const b = this.priceBounds;
      if (!b.max || b.max <= b.min) return false;
      const count = this.priceHistBins.length || 1;
      const binSize = (b.max - b.min) / count;
      const binLo = b.min + i * binSize;
      const binHi = b.min + (i + 1) * binSize;
      return binHi >= this.priceSlider.min && binLo <= this.priceSlider.max;
    },
    binHeight(c) {
      if (!this.priceHistMax) return 0;
      return Math.max(4, (c / this.priceHistMax) * 100);
    }
  }

}
</script>
