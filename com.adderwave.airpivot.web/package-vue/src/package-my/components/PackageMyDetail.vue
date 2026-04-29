<template>
  <section class="pm-detail-wrap" v-if="detail">
    <div class="pm-detail-head">
      <h2>{{ detail.reservationCode }}</h2>
      <button class="pm-btn pm-btn-line" @click="$emit('back')">목록으로</button>
    </div>

    <div class="pm-grid">
      <div class="pm-box">
        <strong>예약상태</strong>
        <span>{{ detail.reservationStatus || '-' }}</span>
      </div>
      <div class="pm-box">
        <strong>예약자</strong>
        <span>{{ detail.reserverName || '-' }}</span>
      </div>
      <div class="pm-box">
        <strong>휴대폰</strong>
        <span>{{ detail.reserverPhone || '-' }}</span>
      </div>
      <div class="pm-box">
        <strong>이메일</strong>
        <span>{{ detail.reserverEmail || '-' }}</span>
      </div>
      <div class="pm-box">
        <strong>총 결제금액</strong>
        <span>{{ formatMoney(detail.totalPrice) }}</span>
      </div>
      <div class="pm-box">
        <strong>인원수</strong>
        <span>{{ detail.headcount || 0 }}명</span>
      </div>
      <div class="pm-box">
        <strong>성인</strong>
        <span>{{ detail.option1Qty || 0 }}</span>
      </div>
      <div class="pm-box">
        <strong>아동</strong>
        <span>{{ detail.option2Qty || 0 }}</span>
      </div>
    </div>

    <div v-if="detail.travelers && detail.travelers.length > 0" class="pm-travelers">
      <div v-for="traveler in detail.travelers" :key="traveler.travelerId" class="pm-traveler">
        <div class="pm-traveler-name">
          {{ traveler.lastNameKo || '-' }}{{ traveler.firstNameKo || '' }}
          /
          {{ traveler.lastNameEn || '-' }} {{ traveler.firstNameEn || '' }}
        </div>
        <div class="pm-traveler-sub">
          <span>구분: {{ traveler.travelerType || '-' }}</span>
          <span>생년월일: {{ traveler.birthDate || '-' }}</span>
        </div>
      </div>
    </div>

    <div class="pm-actions">
      <button
        v-if="canCancel(detail.reservationStatus)"
        class="pm-btn pm-btn-danger"
        @click="$emit('cancel')"
      >
        예약 취소
      </button>
      <button class="pm-btn pm-btn-line" @click="$emit('back')">
        목록으로
      </button>
    </div>
  </section>
</template>

<script>
export default {
  name: 'PackageMyDetail',
  props: {
    detail: {
      type: Object,
      default: null
    }
  },
  emits: ['cancel', 'back'],
  methods: {
    canCancel(status) {
      const value = String(status || '').trim()
      return value === '결제대기' || value === '결제완료'
    },
    formatMoney(value) {
      return Number(value || 0).toLocaleString('ko-KR') + '원'
    }
  }
}
</script>