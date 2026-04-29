<template>
  <section class="al-result-wrap">
    <div class="al-result-head">
      <h2 class="al-card-title">예약번호 검색 결과</h2>
      <button class="al-link-btn" @click="$emit('back')">다시 검색</button>
    </div>

    <p class="al-help">조회된 예약 중 원하는 예약을 선택하면 상세 내역을 볼 수 있습니다.</p>

    <div v-if="items.length === 0" class="al-empty">
      일치하는 예약이 없습니다.
    </div>

    <div v-else class="al-result-list">
      <article
        v-for="item in items"
        :key="item.bookingCode"
        class="al-result-card"
      >
        <div class="al-result-main">
          <div class="al-result-code">{{ item.bookingCode }}</div>
          <div class="al-result-meta">
            <span>{{ tripTypeLabel(item.tripType) }}</span>
            <span>{{ item.bookingStatus }}</span>
            <span>{{ formatDateTime(item.createdAt) }}</span>
          </div>
        </div>

        <div class="al-result-side">
          <div class="al-price">{{ formatMoney(item.totalPrice) }}</div>
          <button class="al-btn al-btn-line" @click="$emit('select', item.bookingCode)">
            상세 조회
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<script>
export default {
  name: 'LookupResultList',
  props: {
    items: {
      type: Array,
      default: () => []
    }
  },
  emits: ['select', 'back'],
  methods: {
    formatMoney(value) {
      return Number(value || 0).toLocaleString('ko-KR') + '원'
    },
    formatDateTime(value) {
      if (!value) return '-'
      return String(value).replace('T', ' ').substring(0, 16)
    },
    tripTypeLabel(value) {
      if (value === 'ROUND_TRIP') return '왕복'
      if (value === 'ONE_WAY') return '편도'
      return value || '-'
    }
  }
}
</script>