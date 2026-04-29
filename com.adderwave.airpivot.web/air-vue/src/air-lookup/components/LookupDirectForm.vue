<template>
  <div class="al-card al-form-card">
    <h2 class="al-card-title">예약번호로 조회</h2>
    <p class="al-help al-help--ghost">예약번호와 전화번호를 입력해주세요.</p>

    <div class="al-card-body">
      <div class="al-field">
        <label for="directBookingCode">예약번호</label>
        <input
          id="directBookingCode"
          :value="bookingCode"
          type="text"
          placeholder="AIR-12345678"
          @input="$emit('update:bookingCode', $event.target.value)"
        />
      </div>

      <div class="al-field">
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

    <div class="al-card-actions">
      <button class="al-btn al-btn-primary" :disabled="loading" @click="$emit('submit')">
        {{ loading ? '조회 중...' : '조회' }}
      </button>

      <p v-if="error" class="al-error">{{ error }}</p>
      <p v-else class="al-error"></p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LookupDirectForm',
  props: {
    bookingCode: {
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
  emits: ['update:bookingCode', 'update:phone', 'submit']
}
</script>