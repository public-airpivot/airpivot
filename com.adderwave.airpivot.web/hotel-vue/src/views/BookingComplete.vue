<template>
<div class="hv-complete" v-if="data">
      <div class="hv-complete-icon">✓</div>
      <h1>예약이 완료되었습니다</h1>
      <booking-detail :booking="data" @cancel="onCancel" @back="$router.push('/user/hotel')" back-label="호텔 메인으로" />
    </div>
    <div v-else class="hv-loading">로딩 중...</div>
</template>

<script>
import { hotelApi } from "../api"
import BookingDetail from "../components/BookingDetail.vue"
import { isFreeCancelable, buildDeadlineMessage } from "../utils/cancelPolicy"

export default {
  name: "BookingComplete",
  components: { BookingDetail },
  data() { return { data: null }; },
  async created() { const no = this.$route.query.bookingNo; if (no) this.data = await hotelApi.getBooking(no); },
  methods: {
    async onCancel() {
      if (!this.data) return
      const modal = window.apModal
      if (!isFreeCancelable(this.data)) {
        const msg = buildDeadlineMessage(this.data)
        if (modal) await modal.alert(msg, { title: '무료 취소 기간 만료', tone: 'danger', okText: '확인' })
        else alert(msg)
        return
      }
      const ok = modal
        ? await modal.confirm('예약을 취소하시겠습니까?\n체크인 2일 전까지는 무료로 취소됩니다.', { title: '예약 취소', okText: '취소', cancelText: '돌아가기', tone: 'danger' })
        : confirm('정말 예약을 취소하시겠습니까?')
      if (!ok) return
      try {
        await hotelApi.cancelBooking(this.data.bookingNo)
        this.data.bookingStatus = '취소'
        if (modal) await modal.alert('예약이 취소되었습니다.', { title: '취소 완료', tone: 'info' })
        else alert('예약이 취소되었습니다')
      } catch (e) {
        const msg = e.message || '취소 실패'
        if (modal) await modal.alert(msg, { title: '취소 실패', tone: 'danger' })
        else alert(msg)
      }
    }
  }
}
</script>
