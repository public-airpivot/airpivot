<template>
  <div class="pk-card pk-form-card">
    <h2 class="pk-card-title">예약번호로 조회</h2>
    <p class="pk-help pk-help--ghost">예약번호와 전화번호를 입력해주세요.</p>

    <div class="pk-card-body">
      <div class="pk-field">
        <label for="directReservationCode">예약번호</label>
        <input
          id="directReservationCode"
          :value="reservationCode"
          type="text"
          placeholder="PKG-12345678"
          @input="$emit('update:reservationCode', $event.target.value)"
        />
      </div>

      <div class="pk-field">
        <label for="directPhone">전화번호</label>
        <input
          id="directPhone"
          :value="phone"
          type="text"
          placeholder="010-1234-5678"
          @input="$emit('update:phone', $event.target.value)"
        />
      </div>
    </div>

    <div class="pk-card-actions">
      <button class="pk-btn pk-btn-primary" :disabled="loading" @click="$emit('submit')">
        {{ loading ? '조회 중...' : '조회' }}
      </button>

      <p v-if="error" class="pk-error">{{ error }}</p>
      <p v-else class="pk-error"></p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PackageLookupDirectForm',
  props: {
    reservationCode: {
      type: String,
      default: ''
    },
    phone: {
      type: String,
      default: ''
    },
    loading: {
      type: Boolean,
      default: false
    },
    error: {
      type: String,
      default: ''
    }
  },
  emits: ['update:reservationCode', 'update:phone', 'submit']
}
</script>