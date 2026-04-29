<template>
  <section class="pm-list-wrap">
    <div v-if="loading" class="pm-empty">불러오는 중...</div>

    <div v-else-if="items.length === 0" class="pm-empty">
      예약내역이 없습니다.
    </div>

    <div v-else class="pm-list">
      <article v-for="item in items" :key="item.reservationId" class="pm-card">
        <div class="pm-main">
          <div class="pm-code">{{ item.reservationCode }}</div>
          <div class="pm-meta">
            <span>{{ item.reservationStatus }}</span>
            <span>인원 {{ item.headcount || 0 }}명</span>
            <span>{{ formatDateTime(item.createdAt) }}</span>
          </div>
        </div>

        <div class="pm-side">
          <div class="pm-price">{{ formatMoney(item.totalPrice) }}</div>
          <button class="pm-btn pm-btn-line" @click="$emit('select', item.reservationId)">
            상세 보기
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<script>
export default {
  name: 'PackageMyList',
  props: {
    loading: {
      type: Boolean,
      default: false
    },
    items: {
      type: Array,
      default: () => []
    }
  },
  emits: ['select'],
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