<template>
  <div class="ticket-list-wrapper">
    <h2 class="page-title">내 승차권 예약 내역</h2>
    <div v-if="loading" class="empty-state">데이터를 처리하는 중입니다...</div>

    <div v-if="isLoggedIn && !selectedBooking && !showGuestLookup">
      <div v-if="myBookings.length === 0" class="empty-state">예약 내역이 존재하지 않습니다.</div>
      <div v-else>
        <div v-for="booking in myBookings" :key="booking.bresno" class="ticket-card" @click="selectBooking(booking)">
          <div class="ticket-header">
            <div class="header-left">
              <span :class="['trip-type-badge', booking.breturntrainno ? 'type-round' : 'type-single']">{{ booking.breturntrainno ? '왕복' : '편도' }}</span>
              <span class="booking-no">예약번호 {{ booking.bresno }}</span>
            </div>
            <span :class="['status-badge', booking.status === '취소' ? 'status-cancel' : 'status-ok']">{{ booking.status || '예약완료' }}</span>
          </div>
          <div class="ticket-body">
            <div class="segment">
              <div class="segment-dir dir-go">가는편</div>
              <div class="segment-info">
                <div class="route-title">
                  <span class="station">{{ booking.bstart }}</span>
                  <span class="arrow">→</span>
                  <span class="station">{{ booking.bend }}</span>
                </div>
                <div class="route-detail">{{ booking.bgodate }} | {{ booking.btrainno }} ({{ booking.bseatclass }}) | 좌석: {{ booking.bseat }}</div>
              </div>
            </div>
            <div v-if="booking.breturntrainno" class="ticket-divider"></div>
            <div v-if="booking.breturntrainno" class="segment">
              <div class="segment-dir dir-return">오는편</div>
              <div class="segment-info">
                <div class="route-title">
                  <span class="station">{{ booking.bend }}</span>
                  <span class="arrow">→</span>
                  <span class="station">{{ booking.bstart }}</span>
                </div>
                <div class="route-detail">{{ booking.breturndate }} | {{ booking.breturntrainno }} ({{ booking.breturnseatclass }}) | 좌석: {{ booking.breturnseat }}</div>
              </div>
            </div>
          </div>
          <div class="ticket-footer">
            <span class="price-label">총 결제금액</span>
            <span class="price-value">{{ Number(booking.bpay || 0).toLocaleString() }}원</span>
          </div>
        </div>
      </div>
    </div>

    <div class="bl-form-section" v-if="(!isLoggedIn || showGuestLookup) && !result && !selectedBooking && !guestResults">
      <div class="bl-form">
        <h2 class="bl-form-title">예약번호로 조회</h2>
        <label class="hv-form-label">예약번호<input v-model="lookupBresno" class="hv-form-input" placeholder="KTX-00000000" /></label>
        <label class="hv-form-label">전화번호<input v-model="lookupPhone" class="hv-form-input" placeholder="010-1234-5678" /></label>
        <button @click="doLookup" class="hv-btn hv-btn--primary" :disabled="loading" style="width:100%;margin-top:8px;">{{loading ? '조회 중...' : '조회'}}</button>
        <p v-if="error" class="hv-error">{{error}}</p>
      </div>
      <div class="bl-divider"><span>또는</span></div>
      <div class="bl-form">
        <h2 class="bl-form-title">예약번호를 모르시나요?</h2>
        <p class="bl-form-desc">예약 시 입력한 이름, 전화번호, 이메일이 모두 일치해야 찾을 수 있습니다.</p>
        <label class="hv-form-label">이름 (한글)<input v-model="guestName" class="hv-form-input" placeholder="홍길동" /></label>
        <label class="hv-form-label">전화번호<input v-model="guestPhone" class="hv-form-input" placeholder="010-1234-5678" /></label>
        <label class="hv-form-label">이메일<input v-model="guestEmail" class="hv-form-input" placeholder="email@example.com" /></label>
        <button @click="doFindGuest" class="hv-btn hv-btn--primary" :disabled="loading" style="width:100%;margin-top:8px;">{{loading ? '검색 중...' : '예약 찾기'}}</button>
        <p v-if="findError" class="hv-error">{{findError}}</p>
      </div>
    </div>

    <div v-if="guestResults && !selectedBooking && !result" class="bl-result-section">
      <h2 style="font-size:18px;margin-bottom:12px;">예약번호 검색 결과 ({{guestResults.length}}건)</h2>
      <div v-for="item in guestResults" :key="item.bresno" class="bl-number-card">
        <div><div class="bl-number-label">예약번호</div><strong class="bl-number-value">{{item.bresno}}</strong></div>
        <button @click="lookupFoundBooking(item.bresno)" class="hv-btn hv-btn--primary">상세 조회</button>
      </div>
      <div class="bl-center" style="margin-top:16px;"><button @click="guestResults=null" class="hv-btn">다시 검색</button></div>
    </div>

    <div v-if="selectedBooking || result" class="receipt-wrapper">
      <div class="receipt-card">
        <div class="receipt-top-line"></div>
        <div class="receipt-header">
          <h3 class="receipt-title">승차권 상세 내역</h3>
          <p class="receipt-subtitle">온라인 발권이 완료된 승차권입니다.</p>
        </div>
        <div class="receipt-info-grid">
          <div class="info-item"><span class="info-label">예약번호 </span><span class="info-value">{{ activeDetail.bresno }}</span></div>
          <div class="info-item"><span class="info-label">예약자 성함 </span><span class="info-value">{{ activeDetail.bname }}</span></div>
        </div>
        <div class="receipt-meta-section">
          <p class="receipt-meta-text">인원: 성인 {{ activeDetail.badult || 0 }}, 아동 {{ activeDetail.bchild || 0 }}, 유아 {{ activeDetail.binfant || 0 }}</p>
        </div>
        <div class="receipt-body">
          <div class="receipt-segment">
            <div class="seg-header"><span class="seg-badge go">가는 편</span><span class="seg-date">{{ activeDetail.bgodate }}</span></div>
            <div class="seg-route-main">
              <div class="route-point"><div class="r-city">{{ activeDetail.bstart }}</div><div class="r-time">{{ activeDetail.bgotime || '00:00' }}</div><div class="r-label">출발</div></div>
              <div class="route-arrow"><span class="train-no">{{ activeDetail.btrainno }}</span><div class="arrow-line"></div></div>
              <div class="route-point"><div class="r-city">{{ activeDetail.bend }}</div><div class="r-arrival-text">도착 예정</div></div>
            </div>
            <div class="seg-footer">{{ activeDetail.bseatclass }} | <strong>좌석: {{ activeDetail.bseat }}</strong></div>
          </div>
          <div v-if="activeDetail.breturntrainno" class="receipt-divider"></div>
          <div v-if="activeDetail.breturntrainno" class="receipt-segment">
            <div class="seg-header"><span class="seg-badge return">오는 편</span><span class="seg-date">{{ activeDetail.breturndate }}</span></div>
            <div class="seg-route-main">
              <div class="route-point"><div class="r-city">{{ activeDetail.bend }}</div><div class="r-time">{{ activeDetail.breturntime || '00:00' }}</div><div class="r-label">출발</div></div>
              <div class="route-arrow"><span class="train-no">{{ activeDetail.breturntrainno }}</span><div class="arrow-line"></div></div>
              <div class="route-point"><div class="r-city">{{ activeDetail.bstart }}</div><div class="r-arrival-text">도착 예정</div></div>
            </div>
            <div class="seg-footer">{{ activeDetail.breturnseatclass }} | <strong>좌석: {{ activeDetail.breturnseat }}</strong></div>
          </div>
        </div>
        <div class="receipt-footer"><div class="total-row"><span class="total-label">총 결제금액</span><strong class="total-price">{{ Number(activeDetail.bpay || 0).toLocaleString() }}원</strong></div></div>
      </div>
      <div class="detail-actions"><button class="hv-btn" @click="closeDetail">목록으로</button><button v-if="activeDetail.status !== '취소'" class="hv-btn hv-btn--danger" @click="cancelBooking">예약 취소</button></div>
    </div>
  </div>
</template>

<script>
const KTX_API_BASE = `${window.location.protocol}//${window.location.hostname}:14580`;

export default {
  data() {
    return {
      loading: false, isLoggedIn: false, myBookings: [],
      selectedBooking: null, result: null, showGuestLookup: false, guestResults: null,
      lookupBresno: '', lookupPhone: '', error: '',
      guestName: '', guestPhone: '', guestEmail: '', findError: ''
    };
  },
  computed: { activeDetail() { return this.selectedBooking || this.result; } },
  async created() { await this.checkLoginAndFetch(); },
  methods: {
    async checkLoginAndFetch() {
      this.loading = true;
      try {
        const res = await fetch('/api/user/me');
        if (res.ok) {
          const user = await res.json();
          if (user && user.id) { this.isLoggedIn = true; await this.fetchMyBookings(user.id); return; }
        }
      } catch (e) { console.log("비로그인"); } finally { this.loading = false; }
    },
    async fetchMyBookings(bid) {
      try {
        const res = await fetch(`${KTX_API_BASE}/ktx/my-bookings?bid=${bid}`);
        if (res.ok) { this.myBookings = await res.json(); }
      } catch (e) { console.error("로드 실패", e); }
    },
    async doLookup() {
      this.error = ''; if (!this.lookupBresno || !this.lookupPhone) { this.error = '정보 입력 필수'; return; }
      this.loading = true;
      try {
        const res = await fetch(`${KTX_API_BASE}/ktx/lookup-guest?bresno=${this.lookupBresno}&btel=${this.lookupPhone}`);
        if (!res.ok) throw new Error('조회 실패');
        this.result = await res.json();
      } catch (e) { this.error = e.message; } finally { this.loading = false; }
    },
    async doFindGuest() {
      this.findError = ''; if (!this.guestName || !this.guestPhone || !this.guestEmail) { this.findError = '모두 입력'; return; }
      this.loading = true;
      try {
        const res = await fetch(`${KTX_API_BASE}/ktx/find-bresno?bname=${this.guestName}&btel=${this.guestPhone}&bemail=${this.guestEmail}`);
        if (!res.ok) throw new Error('조회 실패');
        this.guestResults = await res.json();
      } catch (e) { this.findError = e.message; } finally { this.loading = false; }
    },
    async lookupFoundBooking(bresno) { this.lookupBresno = bresno; this.lookupPhone = this.guestPhone; this.guestResults = null; await this.doLookup(); },
    selectBooking(b) { this.selectedBooking = b; },
    closeDetail() { this.selectedBooking = null; this.result = null; },
    async cancelBooking() {
      if (!confirm('취소하시겠습니까?')) return;
      try {
        const res = await fetch(`${KTX_API_BASE}/ktx/cancel/${this.activeDetail.bresno}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('취소 실패');
        alert('취소되었습니다.');
        if (this.selectedBooking) this.selectedBooking.status = '취소';
        if (this.result) this.result.status = '취소';
      } catch (e) { alert(e.message); }
    }
  }
};
</script>

<style scoped>
/* ================= 1. 리스트 & 공통 레이아웃 (건드리지 않음) ================= */
.ticket-list-wrapper { max-width: 680px; margin: 40px auto; padding: 0 20px; font-family: 'Pretendard', sans-serif; }
.page-title { font-size: 24px; font-weight: 800; color: #111827; margin-bottom: 24px; }
.empty-state { text-align: center; padding: 60px 0; color: #6b7280; background: #f9fafb; border-radius: 12px; }

.ticket-card { background: #ffffff; border: 1px solid #e5e7eb; border-radius: 16px; margin-bottom: 24px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05); cursor: pointer; transition: all 0.2s ease; overflow: hidden; }
.ticket-card:hover { transform: translateY(-4px); box-shadow: 0 12px 20px -5px rgba(0, 0, 0, 0.1); border-color: #cbd5e1; }

.ticket-header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; background: #f8fafc; border-bottom: 1px solid #e5e7eb; }
.header-left { display: flex; align-items: center; gap: 10px; }
.trip-type-badge { font-size: 12px; font-weight: 700; padding: 4px 10px; border-radius: 6px; }
.type-single { background: #e0e7ff; color: #4f46e5; } 
.type-round { background: #fce7f3; color: #db2777; } 

.booking-no { font-size: 14px; font-weight: 600; color: #475569; }
.status-badge { font-size: 13px; font-weight: 700; }
.status-ok { color: #059669; }
.status-cancel { color: #dc2626; text-decoration: line-through; }

.ticket-body { padding: 24px 20px; }
.segment { display: flex; align-items: flex-start; gap: 16px; }
.segment-dir { flex-shrink: 0; font-size: 13px; font-weight: 800; padding: 4px 10px; border-radius: 20px; margin-top: 2px; }
.dir-go { background: #eff6ff; color: #2563eb; }
.dir-return { background: #f0fdf4; color: #16a34a; }

.segment-info { flex-grow: 1; }
.route-title { display: flex; align-items: center; gap: 12px; font-size: 20px; font-weight: 800; color: #1f2937; margin-bottom: 8px; }
.arrow { color: #9ca3af; font-size: 16px; font-weight: 400; margin: 0 8px; }
.route-detail { font-size: 14px; color: #4b5563; line-height: 1.5; }

.ticket-divider { height: 1px; border-top: 2px dashed #e5e7eb; margin: 20px 0; position: relative; }
.ticket-footer { padding: 16px 20px; background: #ffffff; border-top: 1px solid #e5e7eb; display: flex; justify-content: flex-end; align-items: center; gap: 12px; }
.price-label { font-size: 14px; color: #6b7280; font-weight: 500; }
.price-value { font-size: 18px; font-weight: 800; color: #111827; }

/* ================= 2. 조회 폼 & 버튼 (기존 유지) ================= */
.bl-form-section { max-width: 480px; margin: 0 auto; }
.bl-form { background: #f9fafb; border-radius: 12px; padding: 20px; }
.bl-form-title { font-size: 16px; margin: 0 0 12px 0; font-weight: 700;}
.bl-form-desc { font-size: 13px; color: #888; margin: 0 0 12px 0; }
.bl-divider { text-align: center; margin: 20px 0; position: relative; color: #aaa; font-size: 13px; }
.bl-divider::before, .bl-divider::after { content: ''; position: absolute; top: 50%; width: 40%; height: 1px; background: #ddd; }
.bl-divider::before { left: 0; } .bl-divider::after { right: 0; }

.hv-form-label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 12px; color: #4b5563; }
.hv-form-input { width: 100%; padding: 10px 12px; margin-top: 6px; border: 1px solid #d1d5db; border-radius: 6px; box-sizing: border-box; font-size: 14px; }
.hv-btn { padding: 10px 16px; font-size: 14px; font-weight: 600; border-radius: 6px; border: 1px solid #d1d5db; background: #fff; cursor: pointer; }
.hv-btn--primary { background: #2563eb; color: #fff; border: none; }
.hv-btn--danger { background: #dc2626; color: #fff; border: none; }
.hv-error { color: #dc2626; font-size: 13px; margin-top: 8px; }

/* ================= 3. 영수증 상세 내역 (요청하신 부분) ================= */
.receipt-wrapper { max-width: 500px; margin: 0 auto; }
.receipt-card { background: #fff; border: 1px solid #e5e7eb; border-radius: 20px; overflow: hidden; box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1); }
.receipt-top-line { height: 6px; background: linear-gradient(90deg, #2563eb, #3b82f6); }
.receipt-header { padding: 30px 24px 20px; text-align: center; border-bottom: 1px dashed #e5e7eb; }
.receipt-title { font-size: 20px; font-weight: 800; color: #111827; margin: 0; }
.receipt-subtitle { font-size: 14px; color: #6b7280; margin-top: 6px; }

.receipt-info-grid { display: flex; padding: 20px 24px; background: #f9fafb; gap: 40px; }
.info-item { display: flex; flex-direction: column; }
.info-label { font-size: 12px; color: #888; font-weight: 600; }
.info-value { font-size: 15px; font-weight: 700; color: #374151; margin-top: 4px; }

.receipt-meta-section { padding: 12px 24px; background: #fff; border-bottom: 1px solid #f1f5f9; }
.receipt-meta-text { font-size: 14px; color: #4b5563; font-weight: 600; margin: 0; }

.receipt-body { padding: 30px 24px; }
.seg-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.seg-badge { font-size: 11px; font-weight: 800; padding: 3px 8px; border-radius: 4px; }
.seg-badge.go { background: #eff6ff; color: #2563eb; }
.seg-badge.return { background: #fdf2f8; color: #db2777; }

.seg-route-main { display: flex; justify-content: space-between; align-items: center; text-align: center; margin-bottom: 15px; }
.r-city { font-size: 18px; font-weight: 800; color: #111827; }
.r-time { font-size: 28px; font-weight: 900; color: #2563eb; margin-top: 4px; }
.r-label { font-size: 12px; color: #94a3b8; font-weight: 600; margin-top: 2px; }
.r-arrival-text { font-size: 14px; color: #64748b; font-weight: 700; margin-top: 12px; background: #f1f5f9; padding: 4px 8px; border-radius: 4px; }

.route-point { display: flex; flex-direction: column; align-items: center; min-width: 80px; }
.route-arrow { flex-grow: 1; padding: 0 20px; position: relative; display: flex; flex-direction: column; align-items: center; }
.train-no { font-size: 12px; font-weight: 700; color: #9ca3af; margin-bottom: 5px; }
.arrow-line { width: 100%; height: 2px; background: #e5e7eb; position: relative; }
.arrow-line::after { content: '▶'; position: absolute; right: -5px; top: -7px; font-size: 10px; color: #e5e7eb; }

.seg-footer { text-align: center; font-size: 14px; color: #4b5563; background: #f3f4f6; padding: 8px; border-radius: 8px; }
.receipt-divider { border-top: 2px dashed #e5e7eb; margin: 30px 0; }
.receipt-footer { padding: 24px; background: #f8fafc; border-top: 1px solid #e5e7eb; }
.total-row { display: flex; justify-content: space-between; align-items: center; }
.total-price { font-size: 22px; font-weight: 900; color: #111827; }

.detail-actions { display: flex; justify-content: center; gap: 12px; margin-top: 20px; }
</style>

