<template>
  <div class="am-page">
    <section class="am-hero">
      <h1 class="am-title">내 항공 예약내역</h1>
      <p class="am-desc">
        로그인한 회원의 항공 예약내역을 확인합니다.
      </p>
    </section>

    <div v-if="error" class="am-empty">
      {{ error }}
    </div>

    <AirMyList
      v-else-if="step === 'list'"
      :loading="loading"
      :items="items"
      @select="openDetail"
    />

    <AirMyDetail
      v-else-if="step === 'detail' && detail"
      :detail="detail"
      :cancel-loading="cancelLoading"
      @back="backToList"
      @cancel="cancelBooking"
    />
  </div>
</template>

<script>
import { airMyApi } from './api/AirMyApi'
import AirMyList from './components/AirMyList.vue'
import AirMyDetail from './components/AirMyDetail.vue'

export default {
  name: 'AirMyApp',
  components: {
    AirMyList,
    AirMyDetail
  },
  data() {
    return {
      step: 'list',
      loading: false,
      cancelLoading: false,
      items: [],
      detail: null,
      error: ''
    }
  },
  async created() {
    await this.loadList()
  },
  methods: {
    async loadList() {
      this.loading = true
      this.error = ''

      try {
        this.items = await airMyApi.getMyBookings()
      } catch (e) {
        this.error = e.message || '예약내역 조회에 실패했습니다.'
      } finally {
        this.loading = false
      }
    },

    async openDetail(bookingCode) {
      try {
        this.detail = await airMyApi.getMyBookingDetail(bookingCode)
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
        await airMyApi.cancelMyBooking(this.detail.bookingCode)
        alert('예약이 취소되었습니다.')

        this.detail = await airMyApi.getMyBookingDetail(this.detail.bookingCode)
      } catch (e) {
        alert(e.message || '예약 취소에 실패했습니다.')
      } finally {
        this.cancelLoading = false
      }
    },

    backToList() {
      this.step = 'list'
      this.detail = null
    }
  }
}
</script>