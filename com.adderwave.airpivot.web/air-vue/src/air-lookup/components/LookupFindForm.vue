<template>
  <div class="al-card al-form-card">
    <h2 class="al-card-title">예약번호를 모르시나요?</h2>
    <p class="al-help">
      예약 시 입력한 이름, 전화번호, 이메일이 모두 일치해야 예약번호를 찾을 수 있습니다.
    </p>

    <div class="al-card-body">
      <div class="al-field">
        <label for="findName">이름</label>
        <input
          id="findName"
          :value="name"
          type="text"
          placeholder="홍길동"
          @input="$emit('update:name', $event.target.value)"
        />
      </div>

      <div class="al-field">
        <label for="findPhone">전화번호</label>
        <input
          id="findPhone"
          :value="phone"
          type="text"
          placeholder="010-1234-5678"
          @input="$emit('update:phone', $event.target.value)"
        />
      </div>

      <div class="al-field">
        <label for="findEmail">이메일</label>
        <input
          id="findEmail"
          :value="email"
          type="email"
          placeholder="user@example.com"
          @input="$emit('update:email', $event.target.value)"
        />
      </div>
    </div>

    <div class="al-card-actions">
      <button class="al-btn al-btn-primary" :disabled="loading" @click="$emit('submit')">
        {{ loading ? '검색 중...' : '예약 찾기' }}
      </button>

      <p v-if="error" class="al-error">{{ error }}</p>
      <p v-else class="al-error"></p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LookupFindForm',
  props: {
    name: {
      type: String,
      default: ''
    },
    phone: {
      type: String,
      default: ''
    },
    email: {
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
  emits: ['update:name', 'update:phone', 'update:email', 'submit']
}
</script>