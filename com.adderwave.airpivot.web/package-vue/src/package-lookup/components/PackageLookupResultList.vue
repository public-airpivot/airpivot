<template>
  <section class="pk-result-wrap">
    <div class="pk-result-head">
      <h2 class="pk-card-title">예약번호 검색 결과</h2>
      <button class="pk-link-btn" @click="$emit('back')">다시 검색</button>
    </div>

    <p class="pk-help">조회된 예약 중 원하는 예약을 선택하면 상세 내역을 볼 수 있습니다.</p>

    <div v-if="items.length === 0" class="pk-empty">
      일치하는 예약이 없습니다.
    </div>

    <div v-else class="pk-result-list">
      <article
        v-for="item in items"
        :key="item.reservationCode"
        class="pk-result-card"
      >
        <div class="pk-result-main">
          <div class="pk-result-code">{{ item.reservationCode }}</div>
          <div class="pk-result-meta">
            <span>{{ item.reservationStatus }}</span>
            <span>인원 {{ item.headcount || 0 }}명</span>
            <span>{{ formatDateTime(item.createdAt) }}</span>
          </div>
        </div>

        <div class="pk-result-side">
          <div class="pk-price">{{ formatMoney(item.totalPrice) }}</div>
          <button class="pk-btn pk-btn-line" @click="$emit('select', item.reservationCode)">
            상세 조회
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<script>
export default {
  name: 'PackageLookupResultList',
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
    }
  }
}
</script>