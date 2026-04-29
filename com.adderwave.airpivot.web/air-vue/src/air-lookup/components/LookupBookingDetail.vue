<template>
  <section class="al-detail-wrap" v-if="detail">
    <div class="al-detail-head">
      <div>
        <h2 class="al-card-title">예약 상세</h2>
        <div class="al-detail-code">{{ detail.bookingCode }}</div>
      </div>

      <div class="al-detail-actions-top">
        <span :class="['al-status', statusClass(detail.bookingStatus)]">
          {{ detail.bookingStatus }}
        </span>
        <button class="al-link-btn" @click="$emit('back')">다시 조회</button>
      </div>
    </div>

    <div class="al-detail-grid">
      <section class="al-card">
        <h3 class="al-section-title">예약 기본 정보</h3>

        <div class="al-info-grid">
          <div class="al-info-item">
            <span class="al-info-label">예약번호</span>
            <strong>{{ detail.bookingCode }}</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">여정</span>
            <strong>{{ tripTypeLabel(detail.tripType) }}</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">성인</span>
            <strong>{{ detail.adultCount }}명</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">소아</span>
            <strong>{{ detail.childCount }}명</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">유아</span>
            <strong>{{ detail.infantCount }}명</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">총 결제금액</span>
            <strong class="al-big-price">{{ formatMoney(detail.totalPrice) }}</strong>
          </div>
          <div class="al-info-item" v-if="detail.holdExpiresAt">
            <span class="al-info-label">홀드 만료</span>
            <strong>{{ formatDateTime(detail.holdExpiresAt) }}</strong>
          </div>
        </div>
      </section>

      <section class="al-card">
        <h3 class="al-section-title">예약자 정보</h3>

        <div class="al-info-grid">
          <div class="al-info-item">
            <span class="al-info-label">이름</span>
            <strong>{{ detail.bookerName || '-' }}</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">휴대폰</span>
            <strong>{{ detail.bookerPhone || '-' }}</strong>
          </div>
          <div class="al-info-item">
            <span class="al-info-label">이메일</span>
            <strong>{{ detail.bookerEmail || '-' }}</strong>
          </div>
        </div>
      </section>
    </div>

    <section class="al-card">
      <h3 class="al-section-title">여정 정보</h3>

      <div v-if="detail.outboundSegment" class="al-segment-box">
        <div class="al-segment-head">가는 편</div>
        <div class="al-segment-airline">
          {{ detail.outboundSegment.airline }} {{ detail.outboundSegment.flightNo }}
        </div>
        <div class="al-segment-route">
          {{ detail.outboundSegment.depAirportCode }}
          {{ formatDateTime(detail.outboundSegment.depTime) }}
          →
          {{ detail.outboundSegment.arrAirportCode }}
          {{ formatDateTime(detail.outboundSegment.arrTime) }}
        </div>
        <div class="al-segment-meta">
          <span>{{ durationLabel(detail.outboundSegment.durationMinutes) }}</span>
          <span>{{ formatMoney(detail.outboundSegment.totalPrice) }}</span>
        </div>
      </div>

      <div v-if="detail.inboundSegment" class="al-segment-box">
        <div class="al-segment-head">오는 편</div>
        <div class="al-segment-airline">
          {{ detail.inboundSegment.airline }} {{ detail.inboundSegment.flightNo }}
        </div>
        <div class="al-segment-route">
          {{ detail.inboundSegment.depAirportCode }}
          {{ formatDateTime(detail.inboundSegment.depTime) }}
          →
          {{ detail.inboundSegment.arrAirportCode }}
          {{ formatDateTime(detail.inboundSegment.arrTime) }}
        </div>
        <div class="al-segment-meta">
          <span>{{ durationLabel(detail.inboundSegment.durationMinutes) }}</span>
          <span>{{ formatMoney(detail.inboundSegment.totalPrice) }}</span>
        </div>
      </div>
    </section>

    <section class="al-card">
      <h3 class="al-section-title">탑승객 정보</h3>

      <div v-if="!detail.passengers || detail.passengers.length === 0" class="al-empty">
        입력된 탑승객 정보가 없습니다.
      </div>

      <div v-else class="al-passenger-list">
        <div
          v-for="(passenger, index) in detail.passengers"
          :key="index"
          class="al-passenger-item"
        >
          <div class="al-passenger-main">
            <strong>{{ passenger.lastName }} / {{ passenger.firstName }}</strong>
            <span>{{ passenger.passengerType }}</span>
          </div>
          <div class="al-passenger-sub">
            <span>생년월일: {{ passenger.birthDate || '-' }}</span>
            <span>성별: {{ passenger.gender || '-' }}</span>
          </div>
        </div>
      </div>
    </section>

    <div class="al-bottom-actions">
      <button
        v-if="canCancel(detail.bookingStatus)"
        class="al-btn al-btn-danger"
        :disabled="cancelLoading"
        @click="$emit('cancel')"
      >
        {{ cancelLoading ? '취소 처리 중...' : '예약 취소' }}
      </button>

      <button class="al-btn al-btn-line" @click="$emit('back')">
        다시 조회
      </button>
    </div>
  </section>
</template>

<script>
export default {
  name: 'LookupBookingDetail',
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
    formatMoney(value) {
      return Number(value || 0).toLocaleString('ko-KR') + '원'
    },
    formatDateTime(value) {
      if (!value) return '-'
      return String(value).replace('T', ' ').substring(0, 16)
    },
    durationLabel(minutes) {
      const value = Number(minutes || 0)
      if (value <= 0) return '소요시간 미확인'

      const hour = Math.floor(value / 60)
      const minute = value % 60
      return `${hour}시간 ${minute}분`
    },
    tripTypeLabel(value) {
      if (value === 'ROUND_TRIP') return '왕복'
      if (value === 'ONE_WAY') return '편도'
      return value || '-'
    },
    canCancel(status) {
      return status === 'HELD' || status === 'CONFIRMED'
    },
    statusClass(status) {
      if (status === 'CANCELLED' || status === 'EXPIRED') return 'is-danger'
      if (status === 'CONFIRMED') return 'is-success'
      if (status === 'HELD') return 'is-hold'
      return ''
    }
  }
}
</script>