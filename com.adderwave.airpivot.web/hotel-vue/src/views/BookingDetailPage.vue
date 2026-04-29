<template>
<div class="hv-detail-page">
      <h1>예약 상세</h1>
      <booking-detail
        v-if="booking"
        :booking="booking"
        @cancel="cancelBooking"
        @back="$router.push('/user/hotel/lookup')"
        back-label="예약 조회로"
      />
      <div v-else-if="error" class="hv-error">{{error}}</div>
      <div v-else class="hv-loading">로딩 중...</div>
    </div>
</template>

<script>
import { hotelApi } from "../api"
import BookingDetail from "../components/BookingDetail.vue"
import { isFreeCancelable, buildDeadlineMessage } from "../utils/cancelPolicy"

export default {
  name: "BookingDetailPage",
  components: { BookingDetail },
  data() {
    return {
      booking: null,
      error: ''
    };
  },
  async created() {
    await this.loadBooking();
  },
  methods: {
    async loadBooking() {
      this.error = '';
      this.booking = null;
      try {
        this.booking = await hotelApi.getBooking(this.$route.params.bookingNo);
      } catch (e) {
        this.error = e.message || '예약 정보를 불러오지 못했습니다.';
      }
    },
    async cancelBooking() {
      if (!this.booking) return;
      const modal = window.apModal;
      if (!isFreeCancelable(this.booking)) {
        const msg = buildDeadlineMessage(this.booking);
        if (modal) { await modal.alert(msg, { title: '무료 취소 기간 만료', tone: 'danger', okText: '확인' }); }
        else { alert(msg); }
        return;
      }
      const ok = modal
        ? await modal.confirm('예약을 취소하시겠습니까?\n체크인 2일 전까지는 무료로 취소됩니다.', { title: '예약 취소', okText: '취소', cancelText: '돌아가기', tone: 'danger' })
        : confirm('정말 예약을 취소하시겠습니까?');
      if (!ok) return;
      try {
        await hotelApi.cancelBooking(this.booking.bookingNo);
        await this.loadBooking();
        if (modal) await modal.alert('예약이 취소되었습니다.', { title: '취소 완료', tone: 'info' });
        else alert('예약이 취소되었습니다');
      } catch (e) {
        const msg = e.message || '취소 실패';
        if (modal) await modal.alert(msg, { title: '취소 실패', tone: 'danger' });
        else alert(msg);
      }
    }
  }
}
</script>
