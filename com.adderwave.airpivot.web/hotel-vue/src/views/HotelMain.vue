<template>
<div class="hv-main">
      <!-- 최근 확인 -->
      <section v-if="recentHotels.length" class="hv-section">
        <h2 class="hv-section-title">최근 확인한 숙소</h2>
        <div class="hv-scroll-row">
          <div v-for="h in recentHotels" :key="h.hotelCode" class="hv-mini-card" @click="goDetail(h.hotelCode)">
            <img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" class="hv-mini-img" />
            <div class="hv-mini-info">
              <div class="hv-mini-name">{{h.nameKo || h.nameEn}}</div>
              <div class="hv-mini-sub">{{h.countryNameKo}} · {{'★'.repeat(h.starRating||0)}}</div>
              <div class="hv-mini-price" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 추천 섹션들 -->
      <section v-for="sec in displaySections" :key="sec.sectionId" class="hv-section">
        <h2 class="hv-section-title">{{sec.title}}</h2>
        <p v-if="sec.description" class="hv-section-desc">{{sec.description}}</p>
        <div class="hv-scroll-row">
          <div v-for="h in sec.hotels" :key="h.hotelCode" class="hv-card-v" @click="goDetail(h.hotelCode)">
            <div class="hv-card-v-img"><img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" /><span v-if="h.accommodationTag && h.accommodationTag!=='호텔'" class="hv-card-tag">{{h.accommodationTag}}</span></div>
            <div class="hv-card-v-body">
              <div class="hv-card-v-name">{{h.nameKo || h.nameEn}}</div>
              <div class="hv-card-v-loc">{{h.countryNameKo}} · {{h.destinationName}}</div>
              <div class="hv-card-v-bottom">
                <span class="hv-card-stars">{{'★'.repeat(h.starRating||0)}}</span>
                <span class="hv-card-price" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 추천 섹션이 없으면 도시별 대표 호텔 -->
      <section v-if="!displaySections.length && topHotels.length" class="hv-section">
        <h2 class="hv-section-title">도시별 추천 숙소</h2>
        <div class="hv-scroll-row">
          <div v-for="h in topHotels" :key="h.hotelCode" class="hv-card-v" @click="goDetail(h.hotelCode)">
            <div class="hv-card-v-img"><img :src="h.thumbnail" :alt="h.nameKo||h.nameEn" /><span v-if="h.accommodationTag && h.accommodationTag!=='호텔'" class="hv-card-tag">{{h.accommodationTag}}</span></div>
            <div class="hv-card-v-body">
              <div class="hv-card-v-name">{{h.nameKo || h.nameEn}}</div>
              <div class="hv-card-v-loc">{{h.countryNameKo}} · {{h.destinationName}}</div>
              <div class="hv-card-v-bottom">
                <span class="hv-card-stars">{{'★'.repeat(h.starRating||0)}}</span>
                <span class="hv-card-price" v-if="h.salePrice > 0">₩{{Number(h.salePrice).toLocaleString()}}</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
</template>

<script>
import { hotelApi } from "../api"

export default {
  name: "HotelMain",
  data() {
    return {
      recentHotels: [], displaySections: [], topHotels: []
    };
  },
  async created() {
    // 추천 섹션
    try { this.displaySections = await hotelApi.getDisplaySections(); } catch(e) {}

    // 도시별 대표 (추천 섹션 없을 때 fallback)
    if (!this.displaySections.length) {
      try { this.topHotels = await hotelApi.getCityTopHotels(); } catch(e) {}
    }

    // 최근 확인
    this.loadRecent();
  },
  methods: {
    goDetail(code) { this.$router.push('/user/hotel/detail/' + code); },
    async loadRecent() {
      const codes = JSON.parse(localStorage.getItem('hv_recent') || '[]');
      if (!codes.length) return;
      try {
        this.recentHotels = await hotelApi.getHotelsByCode(codes);
      } catch(e) {}
    }
  }

}
</script>
