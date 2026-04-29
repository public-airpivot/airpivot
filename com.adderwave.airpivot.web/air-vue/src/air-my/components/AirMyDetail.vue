<template>
  <section class="am-detail-wrap" v-if="detail">
    <div class="am-detail-head">
      <div>
        <h2 class="am-title-2">{{ detail.bookingCode }}</h2>
        <div class="am-detail-sub">
          {{ detail.tripType }} · {{ detail.bookingStatus }}
        </div>
      </div>

      <div class="am-detail-actions-top">
        <button class="am-btn am-btn-line" @click="$emit('back')">목록으로</button>
      </div>
    </div>

    <div class="am-card">
      <h3 class="am-section-title">예약 요약</h3>

      <div class="am-info-grid">
        <div class="am-info-item">
          <strong>상태</strong>
          <span>{{ detail.bookingStatus || '-' }}</span>
        </div>
        <div class="am-info-item">
          <strong>총 금액</strong>
          <span>{{ formatMoney(detail.totalPrice) }}</span>
        </div>
        <div class="am-info-item">
          <strong>성인</strong>
          <span>{{ detail.adultCount || 0 }}</span>
        </div>
        <div class="am-info-item">
          <strong>소아</strong>
          <span>{{ detail.childCount || 0 }}</span>
        </div>
        <div class="am-info-item">
          <strong>유아</strong>
          <span>{{ detail.infantCount || 0 }}</span>
        </div>
        <div class="am-info-item">
          <strong>홀드 만료</strong>
          <span>{{ formatDateTime(detail.holdExpiresAt) }}</span>
        </div>
      </div>
    </div>

    <div class="am-card">
      <h3 class="am-section-title">예약자 정보</h3>

      <div class="am-info-grid">
        <div class="am-info-item">
          <strong>이름</strong>
          <span>{{ detail.bookerName || '-' }}</span>
        </div>
        <div class="am-info-item">
          <strong>휴대폰</strong>
          <span>{{ detail.bookerPhone || '-' }}</span>
        </div>
        <div class="am-info-item">
          <strong>이메일</strong>
          <span>{{ detail.bookerEmail || '-' }}</span>
        </div>
      </div>
    </div>

    <div class="am-card" v-if="detail.outboundSegment">
      <h3 class="am-section-title">가는 편</h3>
      <div class="am-segment-box">
        <div class="am-segment-airline">
          {{ detail.outboundSegment.airline }}
          {{ detail.outboundSegment.flightNo ? ' ' + detail.outboundSegment.flightNo : '' }}
        </div>
        <div class="am-segment-route">
          {{ detail.outboundSegment.depAirportCode }}
          {{ formatDateTime(detail.outboundSegment.depTime) }}
          →
          {{ detail.outboundSegment.arrAirportCode }}
          {{ formatDateTime(detail.outboundSegment.arrTime) }}
        </div>
        <div class="am-segment-meta">
          <span>{{ formatDuration(detail.outboundSegment.durationMinutes) }}</span>
          <span>{{ formatMoney(detail.outboundSegment.totalPrice) }}</span>
        </div>
      </div>
    </div>

    <div class="am-card" v-if="detail.inboundSegment">
      <h3 class="am-section-title">오는 편</h3>
      <div class="am-segment-box">
        <div class="am-segment-airline">
          {{ detail.inboundSegment.airline }}
          {{ detail.inboundSegment.flightNo ? ' ' + detail.inboundSegment.flightNo : '' }}
        </div>
        <div class="am-segment-route">
          {{ detail.inboundSegment.depAirportCode }}
          {{ formatDateTime(detail.inboundSegment.depTime) }}
          →
          {{ detail.inboundSegment.arrAirportCode }}
          {{ formatDateTime(detail.inboundSegment.arrTime) }}
        </div>
        <div class="am-segment-meta">
          <span>{{ formatDuration(detail.inboundSegment.durationMinutes) }}</span>
          <span>{{ formatMoney(detail.inboundSegment.totalPrice) }}</span>
        </div>
      </div>
    </div>

    <div class="am-card">
      <h3 class="am-section-title">탑승객 정보</h3>

      <div v-if="!detail.passengers || detail.passengers.length === 0" class="am-empty am-empty--inner">
        탑승객 정보가 없습니다.
      </div>

      <div v-else class="am-passenger-list">
        <div
          v-for="(passenger, index) in detail.passengers"
          :key="index"
          class="am-passenger-item"
        >
          <div class="am-passenger-main">
            <strong>{{ passenger.lastName || '-' }} {{ passenger.firstName || '-' }}</strong>
            <span>{{ passenger.passengerType || '-' }}</span>
          </div>
          <div class="am-passenger-sub">
            <span>생년월일: {{ passenger.birthDate || '-' }}</span>
            <span>성별: {{ passenger.gender || '-' }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="am-actions">
      <button
        v-if="canCancel(detail.bookingStatus)"
        class="am-btn am-btn-danger"
        :disabled="cancelLoading"
        @click="$emit('cancel')"
      >
        {{ cancelLoading ? '취소 처리 중...' : '예약 취소' }}
      </button>

      <button class="am-btn am-btn-line" @click="$emit('back')">
        목록으로
      </button>
    </div>
  </section>
</template>

<script>
export default {
  name: 'AirMyDetail',
  props: {
    detail: {
      type: Object,
      default: null
    },
    cancelLoading: {
      type: Boolean,
      default: false
    }
  },
  emits: ['cancel', 'back'],
  methods: {
    canCancel(status) {
      const value = String(status || '').trim().toUpperCase()
      return value === 'HELD' || value === 'CONFIRMED'
    },
    formatMoney(value) {
      return Number(value || 0).toLocaleString('ko-KR') + '원'
    },
    formatDateTime(value) {
      if (!value) return '-'
      return String(value).replace('T', ' ').substring(0, 16)
    },
    formatDuration(minutes) {
      const value = Number(minutes || 0)
      if (value <= 0) return '소요시간 미확인'
      return `${Math.floor(value / 60)}시간 ${value % 60}분`
    }
  }
}
</script>