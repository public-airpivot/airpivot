<template>
  <div class="pk-card pk-form-card">
    <h2 class="pk-card-title">예약번호를 모르시나요?</h2>
    <p class="pk-help">
      예약 시 입력한 이름, 전화번호, 이메일이 모두 일치해야 예약번호를 찾을 수 있습니다.
    </p>

    <div class="pk-card-body">
      <div class="pk-field">
        <label for="findName">이름</label>
        <input
          id="findName"
          :value="name"
          type="text"
          placeholder="홍길동"
          @input="$emit('update:name', $event.target.value)"
        />
      </div>

      <div class="pk-field">
        <label for="findPhone">전화번호</label>
        <input
          id="findPhone"
          :value="phone"
          type="text"
          placeholder="010-1234-5678"
          @input="$emit('update:phone', $event.target.value)"
        />
      </div>

      <div class="pk-field">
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

    <div class="pk-card-actions">
      <button class="pk-btn pk-btn-primary" :disabled="loading" @click="$emit('submit')">
        {{ loading ? '검색 중...' : '예약 찾기' }}
      </button>

      <p v-if="error" class="pk-error">{{ error }}</p>
      <p v-else class="pk-error"></p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PackageLookupFindForm',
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