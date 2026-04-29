<template>
<div class="hv-booking">
      <h1 class="hv-booking-title">예약 및 결제</h1>

      <!-- 실시간 모드 + 비회원 차단 -->
      <div v-if="realtimeMode && !isLoggedIn" class="hv-realtime-block">
        <div class="hv-realtime-block-icon">⛔</div>
        <h2 class="hv-realtime-block-title">실시간 호텔 연동이 활성화되어 있어 비회원 예약이 제한됩니다</h2>
        <p class="hv-realtime-block-desc">현재 외부 호텔 시스템과 실시간으로 연동되어 예약이 처리됩니다. 안전한 예약 관리를 위해 회원만 이용 가능합니다.</p>
        <div class="hv-realtime-block-cta">
          <a href="/user/login" class="hv-realtime-btn hv-realtime-btn--primary">로그인</a>
          <a href="/user/join" class="hv-realtime-btn hv-realtime-btn--ghost">회원가입</a>
        </div>
      </div>

      <div v-else class="hv-booking-layout">
        <div class="hv-booking-form">
          <div class="hv-form-section">
            <h2 class="hv-form-section-title">투숙객 정보</h2>
            <div class="hv-form-grid">
              <label class="hv-form-label">영문 성 (Last Name) <small class="hv-form-help">여권 기재 기준</small><input v-model="lastNameEn" class="hv-form-input" placeholder="HONG" style="text-transform:uppercase;" /></label>
              <label class="hv-form-label">영문 이름 (First Name) <small class="hv-form-help">&nbsp;</small><input v-model="firstNameEn" class="hv-form-input" placeholder="GILDONG" style="text-transform:uppercase;" /></label>
              <label class="hv-form-label">한글 이름 <small class="hv-form-help">&nbsp;</small><input v-model="form.guestNameKo" class="hv-form-input" placeholder="홍길동" :readonly="isLoggedIn" :style="isLoggedIn ? {background:'#f5f6f8'} : {}" /></label>
              <label class="hv-form-label">연락처<input v-model="form.guestPhone" class="hv-form-input" placeholder="010-1234-5678" :readonly="isLoggedIn" :style="isLoggedIn ? {background:'#f5f6f8'} : {}" /></label>
              <label class="hv-form-label">이메일<input v-model="form.guestEmail" class="hv-form-input" type="email" placeholder="email@example.com" :readonly="isLoggedIn" :style="isLoggedIn ? {background:'#f5f6f8'} : {}" /></label>
            </div>
          </div>

          <div class="hv-form-section">
            <h2 class="hv-form-section-title">숙박 일정</h2>
            <div class="hv-form-grid">
              <label class="hv-form-label">체크인<input v-model="form.checkIn" @change="onCheckInChange" :min="checkInMin" class="hv-form-input" type="date" /></label>
              <label class="hv-form-label">체크아웃<input v-model="form.checkOut" @change="onCheckOutChange" ref="checkOutInput" :class="['hv-form-input', dateError ? 'is-date-error' : '']" :min="checkOutMin" type="date" />
                <small v-if="dateError" class="hv-form-date-error">{{ dateError }}</small>
              </label>
              <label class="hv-form-label">성인<input v-model.number="form.adults" class="hv-form-input" type="number" min="1" :max="maxAdults" @change="clampGuests" /><small v-if="roomInfo" class="hv-form-help">최대 {{maxAdults}}명</small></label>
              <label class="hv-form-label">아동<input v-model.number="form.children" class="hv-form-input" type="number" min="0" :max="maxChildren" @change="clampGuests" /><small v-if="roomInfo" class="hv-form-help">최대 {{maxChildren}}명</small></label>
            </div>
          </div>

          <div class="hv-form-section">
            <h2 class="hv-form-section-title">추가 요청</h2>
            <div class="hv-form-grid">
              <label class="hv-form-label">예상 도착 시간
                <select v-model="form.arrivalTime" class="hv-form-input"><option value="">선택 안 함</option><option v-for="t in arrivalTimes" :key="t" :value="t">{{t}}</option></select>
              </label>
              <label class="hv-form-label">흡연/비흡연 선호
                <select v-model="form.smokingPreference" class="hv-form-input"><option value="상관없음">상관없음</option><option value="비흡연 선호">비흡연 선호</option><option value="흡연 선호">흡연 선호</option></select>
                <small class="hv-form-help hv-form-help--warn">선호 사항은 호텔 상황에 따라 보장되지 않을 수 있습니다</small>
              </label>
              <label class="hv-form-label hv-form-full">특별 요청사항<textarea v-model="form.specialRequest" class="hv-form-textarea" rows="3" placeholder="요청사항을 입력해주세요"></textarea></label>
            </div>
          </div>

          <div class="hv-form-section">
            <h2 class="hv-form-section-title">결제 수단</h2>
            <div class="hv-pay-methods">
              <label v-for="m in payMethods" :key="m.value" :class="['hv-pay-method', {active: form.paymentMethod===m.value}]"
                :style="m.color && form.paymentMethod===m.value ? {background: m.color, borderColor: m.color, color: m.textColor} : (m.color ? {borderColor: m.color} : {})">
                <input type="radio" v-model="form.paymentMethod" :value="m.value" />
                <span v-if="m.icon" style="margin-right:4px;">{{m.icon}}</span>
                <span v-if="m.logo" :style="{fontWeight:900, color: form.paymentMethod===m.value ? m.textColor : m.color}">{{m.logo}}</span>
                <span v-else>{{m.label}}</span>
              </label>
            </div>
            <div v-if="form.paymentMethod==='card'" class="hv-card-form">
              <label class="hv-form-label">카드번호<input class="hv-form-input" placeholder="0000-0000-0000-0000" /></label>
              <label class="hv-form-label">유효기간<input class="hv-form-input" placeholder="MM/YY" /></label>
              <label class="hv-form-label">CVV<input class="hv-form-input" placeholder="000" /></label>
              <label class="hv-form-label">소유자명<input class="hv-form-input" placeholder="HONG GILDONG" /></label>
            </div>
            <div v-else class="hv-pay-notice">결제하기 버튼을 누르면 해당 결제 앱으로 이동합니다.</div>
          </div>

          <label class="hv-agree">
            <input type="checkbox" v-model="agreed" />
            <span class="hv-agree-text">
              <button type="button" class="hv-agree-link" @click="openTermsModal('termsUse')">이용약관</button>
              및
              <button type="button" class="hv-agree-link" @click="openTermsModal('termsPrivacy')">개인정보 처리방침</button>
              에 동의합니다
            </span>
          </label>
          <button @click="submitBooking" class="hv-submit-btn" :disabled="!agreed || submitting">{{submitting ? '처리 중...' : '결제하기'}}</button>
          <p v-if="error" class="hv-error">{{error}}</p>
        </div>

        <aside class="hv-booking-sidebar">
          <div class="hv-sidebar-card">
            <img v-if="hotelInfo.thumbnail" :src="hotelInfo.thumbnail" class="hv-sidebar-thumb" />
            <h3 class="hv-sidebar-hotel">{{hotelInfo.nameKo || hotelInfo.nameEn || ''}}</h3>
            <div class="hv-sidebar-stars">{{'★'.repeat(hotelInfo.starRating||0)}}</div>
            <hr/>
            <div class="hv-sidebar-row"><span>객실</span><span>{{roomInfo ? roomInfo.roomName : $route.query.roomCode}}</span></div>
            <div class="hv-sidebar-row"><span>체크인</span><span>{{form.checkIn}}</span></div>
            <div class="hv-sidebar-row"><span>체크아웃</span><span>{{form.checkOut}}</span></div>
            <div class="hv-sidebar-row"><span>숙박</span><span>{{nights}}박</span></div>
            <div class="hv-sidebar-row"><span>인원</span><span>성인 {{form.adults}} / 아동 {{form.children}}</span></div>
            <hr/>
            <div class="hv-sidebar-row" v-if="nightlyPrice > 0"><span>1박 요금</span><span>₩{{nightlyPrice.toLocaleString()}}</span></div>
            <div class="hv-sidebar-total" v-if="totalPrice > 0">
              <span>총 결제금액</span>
              <span class="hv-sidebar-total-price">₩{{totalPrice.toLocaleString()}}</span>
            </div>
          </div>
        </aside>
      </div>

      <!-- 약관 모달 -->
      <div v-if="termsModal.open" class="hv-terms-modal" role="dialog" aria-modal="true" @click.self="closeTermsModal">
        <div class="hv-terms-modal-card">
          <header class="hv-terms-modal-head">
            <h3 class="hv-terms-modal-title">{{ termsModal.title }}</h3>
            <button type="button" class="hv-terms-modal-close" @click="closeTermsModal" aria-label="닫기">&times;</button>
          </header>
          <div class="hv-terms-modal-body">
            <p v-if="termsModal.loading" class="hv-terms-modal-empty">불러오는 중...</p>
            <p v-else-if="termsModal.error" class="hv-terms-modal-empty">{{ termsModal.error }}</p>
            <p v-else-if="!termsModal.content" class="hv-terms-modal-empty">등록된 내용이 없습니다.</p>
            <div v-else class="hv-terms-modal-content" v-html="termsModal.content"></div>
          </div>
          <footer class="hv-terms-modal-foot">
            <button type="button" class="hv-terms-modal-btn" @click="closeTermsModal">닫기</button>
          </footer>
        </div>
      </div>
    </div>
</template>

<script>
import { hotelApi } from "../api"

function toLocalDateString(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function getDefaultStayDates() {
  const checkIn = new Date();
  checkIn.setHours(12, 0, 0, 0);
  checkIn.setDate(checkIn.getDate() + 2);

  const checkOut = new Date(checkIn);
  checkOut.setDate(checkOut.getDate() + 1);

  return {
    checkIn: toLocalDateString(checkIn),
    checkOut: toLocalDateString(checkOut)
  };
}

export default {
  name: "HotelBooking",
  data() {
    const q = new URLSearchParams(location.search);
    const defaultStay = getDefaultStayDates();
    return {
      form: {
        memberId: null, guestNameKo: '', guestPhone: '', guestEmail: '',
        checkIn: q.get('checkIn') || defaultStay.checkIn,
        checkOut: q.get('checkOut') || defaultStay.checkOut,
        adults: 2, children: 0,
        arrivalTime: '', smokingPreference: '상관없음', specialRequest: '', paymentMethod: 'card'
      },
      lastNameEn: '', firstNameEn: '',
      dateError: '',
      realtimeMode: false,
      hotelInfo: {}, roomInfo: null, nightlyPrice: 0, agreed: false, submitting: false, error: '', isLoggedIn: false,
      arrivalTimes: ['14:00','15:00','16:00','17:00','18:00','19:00','20:00','21:00','22:00','23:00','00:00 이후'],
      payMethods: [
        {value:'card', label:'신용/체크카드', icon:'💳', color:''},
        {value:'kakaopay', label:'카카오페이', icon:'', color:'#FEE500', textColor:'#3C1E1E', logo:'Kakao Pay'},
        {value:'naverpay', label:'네이버페이', icon:'', color:'#03C75A', textColor:'#fff', logo:'NAVER Pay'},
        {value:'tosspay', label:'토스페이', icon:'', color:'#0064FF', textColor:'#fff', logo:'toss pay'}
      ],
      termsModal: { open: false, type: '', title: '', content: '', loading: false, error: '' },
      termsCache: {}
    };
  },
  computed: {
    nights() {
      if (!this.form.checkIn || !this.form.checkOut) return 0;
      const d1 = new Date(this.form.checkIn), d2 = new Date(this.form.checkOut);
      return Math.max(0, Math.round((d2 - d1) / 86400000));
    },
    totalPrice() {
      return this.nightlyPrice * this.nights;
    },
    maxAdults() { return this.roomInfo ? this.roomInfo.maxAdults : 10; },
    maxChildren() { return this.roomInfo ? this.roomInfo.maxChildren : 6; },
    checkInMin() {
      return this.formatDate(this.todayStart());
    },
    checkOutMin() {
      const today = this.todayStart();
      const ci = this.parseDate(this.form.checkIn);
      const anchor = ci && ci.getTime() >= today.getTime() ? ci : today;
      return this.formatDate(new Date(anchor.getTime() + 86400000));
    }
  },
  async created() {
    // 로그인 정보 조회
    try {
      const res = await fetch('/api/user/me');
      const user = await res.json();
      if (user.id) {
        this.isLoggedIn = true;
        this.form.guestNameKo = user.name || '';
        this.form.guestPhone = user.phone || '';
        this.form.guestEmail = user.email || '';
        this.form.memberId = user.id;
      }
    } catch(e) {}

    // 실시간 연동 모드 상태 (비회원 예약 차단 안내용)
    try {
      const rt = await hotelApi.getRealtimeMode();
      this.realtimeMode = !!(rt && (rt.realtimeMode || rt.realtime));
    } catch(e) {}

    const code = this.$route.query.hotelCode;
    const roomCode = this.$route.query.roomCode;
    if (code) {
      try {
        const d = await hotelApi.getDetail(code);
        this.hotelInfo = d.info || {};
        const roomsData = await hotelApi.getRooms(code);
        const rooms = roomsData.rooms || [];
        const match = rooms.find(r => r.room.roomCode === roomCode);
        if (match) {
          this.roomInfo = match.room;
          this.nightlyPrice = match.salePrice ? Number(match.salePrice) : 0;
          this.clampGuests();
        }
      } catch(e) {}
    }
    this.normalizeStayDates(false);
  },
  methods: {
    formatDate(d) {
      const y = d.getFullYear(), m = String(d.getMonth() + 1).padStart(2, '0'), day = String(d.getDate()).padStart(2, '0');
      return y + '-' + m + '-' + day;
    },
    parseDate(s) {
      if (!s) return null;
      const parts = s.split('-');
      if (parts.length !== 3) return null;
      const d = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
      return isNaN(d.getTime()) ? null : d;
    },
    todayStart() {
      const d = new Date();
      d.setHours(0, 0, 0, 0);
      return d;
    },
    normalizeStayDates(openPickerOnAdjust) {
      const today = this.todayStart();
      let ci = this.parseDate(this.form.checkIn);
      let adjustedCheckout = false;
      if (!ci || ci.getTime() < today.getTime()) {
        ci = today;
        this.form.checkIn = this.formatDate(ci);
      }
      const minCheckout = new Date(ci.getTime() + 86400000);
      const co = this.parseDate(this.form.checkOut);
      if (!co || co.getTime() < minCheckout.getTime()) {
        this.form.checkOut = this.formatDate(minCheckout);
        adjustedCheckout = true;
      }
      this.dateError = '';
      if (adjustedCheckout && openPickerOnAdjust) {
        this.$nextTick(() => { setTimeout(() => this.openCheckoutPicker(), 60); });
      }
    },
    openCheckoutPicker() {
      const el = this.$refs.checkOutInput;
      if (!el) return;
      try {
        if (typeof el.showPicker === 'function') { el.showPicker(); return; }
      } catch (e) { /* noop */ }
      el.focus();
    },
    onCheckInChange() {
      this.normalizeStayDates(true);
    },
    onCheckOutChange() {
      this.normalizeStayDates(false);
      const ci = this.parseDate(this.form.checkIn);
      const co = this.parseDate(this.form.checkOut);
      if (!ci || !co) { this.dateError = ''; return; }
      if (co.getTime() <= ci.getTime()) {
        this.dateError = '체크아웃은 체크인 다음 날 이후여야 합니다.';
      } else {
        this.dateError = '';
      }
    },
    clampGuests() {
      this.form.adults = Math.max(1, Math.min(this.form.adults, this.maxAdults));
      this.form.children = Math.max(0, Math.min(this.form.children, this.maxChildren));
    },
    async submitBooking() {
      this.error = '';
      if (this.realtimeMode && !this.isLoggedIn) { this.error = '실시간 호텔 연동이 활성화되어 있어 비회원 예약이 제한됩니다. 로그인 후 이용해주세요.'; return; }
      if (!this.lastNameEn || !this.firstNameEn || !this.form.guestNameKo || !this.form.guestPhone || !this.form.guestEmail) { this.error = '투숙객 정보를 모두 입력해주세요'; return; }
      if (!this.form.checkIn || !this.form.checkOut) { this.error = '체크인/체크아웃 날짜를 선택해주세요'; return; }
      this.normalizeStayDates(false);
      const ci = this.parseDate(this.form.checkIn);
      const co = this.parseDate(this.form.checkOut);
      if (!ci || !co || ci.getTime() < this.todayStart().getTime() || co.getTime() <= ci.getTime()) {
        this.dateError = '체크아웃은 체크인 다음 날 이후여야 합니다.';
        this.error = this.dateError;
        this.openCheckoutPicker();
        return;
      }
      this.submitting = true;
      try {
        const guestLastNameEn = this.lastNameEn.toUpperCase();
        const guestFirstNameEn = this.firstNameEn.toUpperCase();
        const data = {...this.form, guestLastNameEn, guestFirstNameEn, hotelCode: this.$route.query.hotelCode, roomCode: this.$route.query.roomCode, rateKey: this.$route.query.rateKey || null};
        const result = await hotelApi.createBooking(data);
        this.$router.push({path:'/user/hotel/complete', query:{bookingNo: result.bookingNo}});
      } catch(e) { this.error = e.message || '예약 처리 중 오류'; }
      this.submitting = false;
    },
    async openTermsModal(type) {
      const titles = { termsUse: '이용약관', termsPrivacy: '개인정보 처리방침', termsTravel: '여행약관', refundPolicy: '환불규정' };
      this.termsModal = { open: true, type, title: titles[type] || '약관', content: '', loading: false, error: '' };
      if (this.termsCache[type] != null) {
        this.termsModal.content = this.termsCache[type];
        return;
      }
      this.termsModal.loading = true;
      try {
        const res = await fetch('/user/api/corp-section?type=' + encodeURIComponent(type), { credentials: 'same-origin' });
        if (!res.ok) throw new Error('load_failed');
        const json = await res.json();
        const content = (json && json.content) ? String(json.content) : '';
        this.termsCache[type] = content;
        this.termsModal.content = content;
      } catch (e) {
        this.termsModal.error = '약관을 불러오지 못했습니다.';
      } finally {
        this.termsModal.loading = false;
      }
    },
    closeTermsModal() {
      this.termsModal.open = false;
    }
  }

}
</script>

<style scoped>
.hv-realtime-block {
  max-width: 640px; margin: 40px auto; background: #fff;
  border: 2px solid #f59e0b; border-radius: 14px; padding: 32px 28px;
  text-align: center; box-shadow: 0 8px 24px rgba(0,0,0,.06);
}
.hv-realtime-block-icon { font-size: 40px; margin-bottom: 8px; }
.hv-realtime-block-title { font-size: 18px; color: #92400e; margin: 0 0 10px; line-height: 1.5; }
.hv-realtime-block-desc { font-size: 14px; color: #555; margin: 0 0 20px; line-height: 1.6; }
.hv-realtime-block-cta { display: flex; gap: 10px; justify-content: center; }
.hv-realtime-btn {
  padding: 11px 28px; border-radius: 8px; font-size: 14px;
  text-decoration: none; font-weight: 600; min-width: 120px;
}
.hv-realtime-btn--primary { background: #b91c1c; color: #fff; }
.hv-realtime-btn--ghost { background: #fff; color: #b91c1c; border: 1px solid #b91c1c; }
</style>

