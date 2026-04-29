<template>
  <section class="pk-detail-wrap" v-if="detail">
    <div class="pk-detail-head">
      <div>
        <h2 class="pk-card-title">예약 상세</h2>
        <div class="pk-detail-code">{{ detail.reservationCode }}</div>
      </div>

      <div class="pk-detail-actions-top">
        <span :class="['pk-status', statusClass(detail.reservationStatus)]">
          {{ detail.reservationStatus }}
        </span>
        <button class="pk-link-btn" @click="$emit('back')">다시 조회</button>
      </div>
    </div>

    <div class="pk-detail-grid">
      <section class="pk-card">
        <h3 class="pk-section-title">예약 기본 정보</h3>

        <div class="pk-info-grid">
          <div class="pk-info-item">
            <span class="pk-info-label">예약번호</span>
            <strong>{{ detail.reservationCode }}</strong>
          </div>
          <div class="pk-info-item">
            <span class="pk-info-label">예약상태</span>
            <strong>{{ detail.reservationStatus }}</strong>
          </div>
          <div class="pk-info-item">
            <span class="pk-info-label">인원수</span>
            <strong>{{ detail.headcount || 0 }}명</strong>
          </div>
          <div class="pk-info-item">
            <span class="pk-info-label">총 결제금액</span>
            <strong>{{ formatMoney(detail.totalPrice) }}</strong>
          </div>
          <div class="pk-info-item" v-if="detail.holdExpiresAt">
            <span class="pk-info-label">홀드 만료</span>
            <strong>{{ formatDateTime(detail.holdExpiresAt) }}</strong>
          </div>
          <div class="pk-info-item" v-if="detail.paymentConfirmedAt">
            <span class="pk-info-label">결제확정일시</span>
            <strong>{{ formatDateTime(detail.paymentConfirmedAt) }}</strong>
          </div>
        </div>
      </section>

      <section class="pk-card">
        <h3 class="pk-section-title">예약자 정보</h3>

        <div class="pk-info-grid">
          <div class="pk-info-item">
            <span class="pk-info-label">이름</span>
            <strong>{{ detail.reserverName || '-' }}</strong>
          </div>
          <div class="pk-info-item">
            <span class="pk-info-label">휴대폰</span>
            <strong>{{ detail.reserverPhone || '-' }}</strong>
          </div>
          <div class="pk-info-item">
            <span class="pk-info-label">이메일</span>
            <strong>{{ detail.reserverEmail || '-' }}</strong>
          </div>
        </div>
      </section>
    </div>

    <section class="pk-card">
      <h3 class="pk-section-title">옵션 수량</h3>

      <div class="pk-info-grid">
        <div class="pk-info-item">
          <span class="pk-info-label">옵션1</span>
          <strong>{{ detail.option1Qty || 0 }}</strong>
        </div>
        <div class="pk-info-item">
          <span class="pk-info-label">옵션2</span>
          <strong>{{ detail.option2Qty || 0 }}</strong>
        </div>
        <div class="pk-info-item">
          <span class="pk-info-label">옵션3</span>
          <strong>{{ detail.option3Qty || 0 }}</strong>
        </div>
        <div class="pk-info-item">
          <span class="pk-info-label">옵션4</span>
          <strong>{{ detail.option4Qty || 0 }}</strong>
        </div>
      </div>
    </section>

    <section class="pk-card">
      <h3 class="pk-section-title">여행자 정보</h3>

      <div v-if="!detail.travelers || detail.travelers.length === 0" class="pk-empty">
        입력된 여행자 정보가 없습니다.
      </div>

      <div v-else class="pk-traveler-list">
        <div
          v-for="traveler in detail.travelers"
          :key="traveler.travelerId"
          class="pk-traveler-item"
        >
          <div class="pk-traveler-main">
            <strong>
              {{ traveler.lastNameKo || '-' }}{{ traveler.firstNameKo || '' }}
              /
              {{ traveler.lastNameEn || '-' }} {{ traveler.firstNameEn || '' }}
            </strong>
            <span>{{ traveler.travelerType || '-' }}</span>
          </div>

          <div class="pk-traveler-sub">
            <span>생년월일: {{ traveler.birthDate || '-' }}</span>
            <span>정렬순서: {{ traveler.sortOrder || 0 }}</span>
          </div>
        </div>
      </div>
    </section>

    <div class="pk-bottom-actions">
      <button
        v-if="canCancel(detail.reservationStatus)"
        class="pk-btn pk-btn-danger"
        :disabled="cancelLoading"
        @click="$emit('cancel')"
      >
        {{ cancelLoading ? '취소 처리 중...' : '예약 취소' }}
      </button>

      <button class="pk-btn pk-btn-line" @click="$emit('back')">
        다시 조회
      </button>
    </div>
  </section>
</template>

<script>
export default {
  name: 'PackageLookupDetail',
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