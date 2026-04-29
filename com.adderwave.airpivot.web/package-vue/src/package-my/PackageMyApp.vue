<template>
  <div class="pm-page">
    <section class="pm-hero">
      <h1 class="pm-title">내 기획상품 예약내역</h1>
      <p class="pm-desc">로그인한 회원의 패키지 예약내역을 확인합니다.</p>
    </section>

    <PackageMyList
      v-if="step === 'list'"
      :loading="loading"
      :items="items"
      @select="openDetail"
    />

    <PackageMyDetail
      v-if="step === 'detail' && detail"
      :detail="detail"
      @back="backToList"
      @cancel="cancelReservation"
    />
  </div>
</template>

<script>
import { packageMyApi } from './api/PackageMyApi'
import PackageMyList from './components/PackageMyList.vue'
import PackageMyDetail from './components/PackageMyDetail.vue'

export default {
  name: 'PackageMyApp',
  components: {
    PackageMyList,
    PackageMyDetail
  },
  data() {
    return {
      step: 'list',
      loading: false,
      cancelLoading: false,
      items: [],
      detail: null
    }
  },
  async created() {
    await this.loadList()
  },
  methods: {
    async loadList() {
      this.loading = true
      try {
        this.items = await packageMyApi.getMyReservations()
      } catch (e) {
        alert(e.message || '예약내역 조회에 실패했습니다.')
      } finally {
        this.loading = false
      }
    },

    async openDetail(reservationId) {
      try {
        this.detail = await packageMyApi.getMyReservationDetail(reservationId)
        this.step = 'detail'
      } catch (e) {
        alert(e.message || '상세 조회에 실패했습니다.')
      }
    },

    async cancelReservation() {
      if (!this.detail) {
        return
      }

      if (!confirm('정말 예약을 취소하시겠습니까?')) {
        return
      }

      this.cancelLoading = true

      try {
        await packageMyApi.cancelMyReservation(this.detail.reservationId)
        alert('예약이 취소되었습니다.')

        this.step = 'list'
        this.detail = null
        await this.loadList()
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