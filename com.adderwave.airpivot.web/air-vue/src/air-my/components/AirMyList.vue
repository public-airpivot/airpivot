<template>
  <section class="am-list-wrap">
    <div v-if="loading" class="am-empty">
      불러오는 중...
    </div>

    <div v-else-if="items.length === 0" class="am-empty">
      예약내역이 없습니다.
    </div>

    <div v-else class="am-list">
      <article
        v-for="item in items"
        :key="item.bookingCode"
        class="am-card"
      >
        <div class="am-main">
          <div class="am-code">{{ item.bookingCode }}</div>

          <div class="am-route">
            {{ formatRoute(item) }}
          </div>

          <div class="am-meta">
            <span>{{ item.tripType }}</span>
            <span>{{ item.bookingStatus }}</span>
            <span>성인 {{ item.adultCount || 0 }}</span>
            <span>소아 {{ item.childCount || 0 }}</span>
            <span>유아 {{ item.infantCount || 0 }}</span>
            <span>{{ formatDateTime(item.createdAt) }}</span>
          </div>
        </div>

        <div class="am-side">
          <div class="am-price">{{ formatMoney(item.totalPrice) }}</div>
          <button class="am-btn am-btn-line" @click="$emit('select', item.bookingCode)">
            상세 보기
          </button>
        </div>
      </article>
    </div>
  </section>
</template>

<script>
export default {
  name: 'AirMyList',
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
    },
    formatRoute(item) {
      const dep = item.depAirportCode || '-'
      const arr = item.arrAirportCode || '-'
      const depTime = item.departTime ? this.formatDateTime(item.departTime) : '-'
      return `${dep} → ${arr} / ${depTime}`
    }
  }
}
</script>