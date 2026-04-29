<template>
  <div class="al-page">
    <section class="al-hero">
      <h1 class="al-title">항공 예약 조회</h1>
      <p class="al-desc">
        예약번호와 전화번호로 바로 조회하거나, 예약번호를 몰라도 이름/전화번호/이메일로 찾을 수 있습니다.
      </p>
    </section>

    <section v-if="step === 'form'" class="al-form-wrap">
      <LookupDirectForm
        :booking-code="lookupForm.bookingCode"
        :phone="lookupForm.phone"
        :loading="loading"
        :error="lookupError"
        @update:bookingCode="lookupForm.bookingCode = $event"
        @update:phone="lookupForm.phone = $event"
        @submit="doDirectLookup"
      />

      <div class="al-divider">
        <span>또는</span>
      </div>

      <LookupFindForm
        :name="findForm.name"
        :phone="findForm.phone"
        :email="findForm.email"
        :loading="findLoading"
        :error="findError"
        @update:name="findForm.name = $event"
        @update:phone="findForm.phone = $event"
        @update:email="findForm.email = $event"
        @submit="doFindBookings"
      />
    </section>

    <LookupResultList
      v-if="step === 'found'"
      :items="foundList"
      @select="selectFoundBooking"
      @back="resetToForm"
    />

    <LookupBookingDetail
      v-if="step === 'detail' && detail"
      :detail="detail"
      :cancel-loading="cancelLoading"
      @cancel="cancelBooking"
      @back="resetToForm"
    />
  </div>
</template>

<script>
import { airLookupApi } from './api/AirLookupApi'
import LookupDirectForm from './components/LookupDirectForm.vue'
import LookupFindForm from './components/LookupFindForm.vue'
import LookupResultList from './components/LookupResultList.vue'
import LookupBookingDetail from './components/LookupBookingDetail.vue'

export default {
  name: 'AirLookupApp',
  components: {
    LookupDirectForm,
    LookupFindForm,
    LookupResultList,
    LookupBookingDetail
  },
  data() {
    return {
      step: 'form',
      loading: false,
      findLoading: false,
      cancelLoading: false,
      lookupError: '',
      findError: '',
      lookupForm: {
        bookingCode: '',
        phone: ''
      },
      findForm: {
        name: '',
        phone: '',
        email: ''
      },
      foundList: [],
      detail: null,
      currentPhone: ''
    }
  },
  methods: {
    async doDirectLookup() {
      this.lookupError = ''
      this.detail = null

      if (!this.lookupForm.bookingCode.trim()) {
        this.lookupError = '예약번호를 입력해주세요.'
        return
      }

      if (!this.lookupForm.phone.trim()) {
        this.lookupError = '전화번호를 입력해주세요.'
        return
      }

      this.loading = true

      try {
        const result = await airLookupApi.lookupBooking(
          this.lookupForm.bookingCode.trim(),
          this.lookupForm.phone.trim()
        )

        this.detail = result
        this.currentPhone = this.lookupForm.phone.trim()
        this.step = 'detail'
      } catch (e) {
        this.lookupError = e.message || '예약 조회에 실패했습니다.'
      } finally {
        this.loading = false
      }
    },

    async doFindBookings() {
      this.findError = ''
      this.foundList = []

      if (!this.findForm.name.trim()) {
        this.findError = '이름을 입력해주세요.'
        return
      }

      if (!this.findForm.phone.trim()) {
        this.findError = '전화번호를 입력해주세요.'
        return
      }

      if (!this.findForm.email.trim()) {
        this.findError = '이메일을 입력해주세요.'
        return
      }

      this.findLoading = true

      try {
        const result = await airLookupApi.findBookings(
          this.findForm.name.trim(),
          this.findForm.phone.trim(),
          this.findForm.email.trim()
        )

        this.foundList = result || []
        this.step = 'found'
      } catch (e) {
        this.findError = e.message || '예약번호 찾기에 실패했습니다.'
      } finally {
        this.findLoading = false
      }
    },

    async selectFoundBooking(bookingCode) {
      try {
        const result = await airLookupApi.lookupBooking(
          bookingCode,
          this.findForm.phone.trim()
        )

        this.detail = result
        this.currentPhone = this.findForm.phone.trim()
        this.lookupForm.bookingCode = bookingCode
        this.lookupForm.phone = this.findForm.phone.trim()
        this.step = 'detail'
      } catch (e) {
        alert(e.message || '예약 상세 조회에 실패했습니다.')
      }
    },

    async cancelBooking() {
      if (!this.detail) return

      if (!confirm('정말 예약을 취소하시겠습니까?')) {
        return
      }

      this.cancelLoading = true

      try {
        await airLookupApi.guestCancel(this.detail.bookingCode, this.currentPhone)

        const refreshed = await airLookupApi.lookupBooking(
          this.detail.bookingCode,
          this.currentPhone
        )

        this.detail = refreshed
        alert('예약이 취소되었습니다.')
      } catch (e) {
        alert(e.message || '예약 취소에 실패했습니다.')
      } finally {
        this.cancelLoading = false
      }
    },

    resetToForm() {
      this.step = 'form'
      this.lookupError = ''
      this.findError = ''
      this.detail = null
      this.foundList = []
      this.currentPhone = ''
    }
  }
}
</script>