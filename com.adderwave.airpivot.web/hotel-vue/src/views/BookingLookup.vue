<template>
  <div class="bl-page">
    <section v-if="!selectedBooking && !result" class="bl-hero">
      <div class="bl-hero-copy">
        <span class="bl-eyebrow">Hotel Reservation Center</span>
        <h1 class="bl-hero-title">호텔 예약 조회</h1>
        <p class="bl-hero-desc">
          예약번호가 있으면 바로 조회하고, 번호를 잊으셨다면 예약 시 입력한 정보로 다시 찾을 수 있습니다.
        </p>
      </div>
      <div class="bl-hero-pills">
        <span class="bl-pill">예약번호 + 전화번호 즉시 조회</span>
        <span class="bl-pill">비회원 예약번호 찾기 지원</span>
        <span class="bl-pill" v-if="isLoggedIn">로그인 예약 자동 불러오기</span>
      </div>
    </section>

    <section v-if="isLoggedIn && !selectedBooking" class="bl-panel">
      <div class="bl-panel-head">
        <div>
          <span class="bl-panel-eyebrow">My Bookings</span>
          <h2 class="bl-panel-title">내 호텔 예약</h2>
          <p class="bl-panel-desc">로그인한 계정으로 예약한 호텔 내역을 한 번에 확인하고, 상세 화면으로 바로 이동할 수 있습니다.</p>
        </div>
        <span v-if="Array.isArray(myBookings)" class="bl-count-badge">{{ myBookings.length }}건</span>
      </div>

      <div v-if="myBookings === null" class="bl-state-card">
        <p class="bl-state-title">예약 내역을 불러오고 있습니다.</p>
        <p class="bl-state-text">잠시만 기다려 주세요. 최근 예약 순서대로 정리해서 보여드리고 있습니다.</p>
      </div>

      <div v-else-if="myBookings.length === 0" class="bl-state-card bl-state-card--empty">
        <p class="bl-state-title">아직 예약된 호텔이 없습니다.</p>
        <p class="bl-state-text">숙소를 예약하시면 이 화면에서 바로 일정과 상태를 확인하실 수 있습니다.</p>
        <div class="bl-inline-actions">
          <button type="button" class="bl-btn bl-btn--ghost" @click="goHotelMain">숙소 둘러보기</button>
        </div>
      </div>

      <div v-else class="bl-booking-list">
        <button
          v-for="b in myBookings"
          :key="b.bookingNo"
          type="button"
          class="bl-booking-card"
          @click="selectBooking(b)"
        >
          <img :src="b.thumbnail || '/user/img/no-image.png'" :alt="b.hotelName" class="bl-booking-thumb" />
          <div class="bl-booking-body">
            <div class="bl-booking-top">
              <strong class="bl-booking-hotel">{{ b.hotelName }}</strong>
              <span :class="['bl-status', b.bookingStatus === '취소' ? 'cancelled' : 'confirmed']">{{ b.bookingStatus }}</span>
            </div>
            <span class="bl-booking-no">{{ b.bookingNo }}</span>
            <div class="bl-booking-meta">
              <span class="bl-chip">{{ b.checkIn }} ~ {{ b.checkOut }}</span>
              <span class="bl-chip">{{ b.roomName || b.roomCode }}</span>
            </div>
          </div>
          <div class="bl-booking-side">
            <span class="bl-booking-side-label">총 결제 금액</span>
            <strong class="bl-booking-price">₩{{ formatPrice(b.totalPrice) }}</strong>
          </div>
        </button>
      </div>
    </section>

    <section v-if="showPrimaryLookup" class="bl-panel">
      <div class="bl-panel-head bl-panel-head--compact">
        <div>
          <span class="bl-panel-eyebrow">Quick Lookup</span>
          <h2 class="bl-panel-title">예약번호로 조회</h2>
          <p class="bl-panel-desc">예약번호와 예약자 전화번호를 입력하면 바로 예약 상세를 확인할 수 있습니다.</p>
        </div>
      </div>

      <div class="bl-field-grid bl-field-grid--2">
        <label class="bl-field">
          <span class="bl-field-label">예약번호</span>
          <input
            v-model="bookingNo"
            class="bl-field-input"
            placeholder="HTL-00000000"
            @keyup.enter="doLookup"
          />
        </label>
        <label class="bl-field">
          <span class="bl-field-label">전화번호</span>
          <input
            v-model="lookupPhone"
            class="bl-field-input"
            placeholder="010-1234-5678"
            @keyup.enter="doLookup"
          />
        </label>
      </div>

      <div class="bl-action-row">
        <button type="button" class="bl-btn bl-btn--primary bl-btn--wide" :disabled="loading" @click="doLookup">
          {{ loading ? '조회 중...' : '예약 조회하기' }}
        </button>
      </div>
      <p v-if="error" class="bl-error">{{ error }}</p>

      <button
        type="button"
        class="bl-toggle-card"
        :aria-expanded="showGuestLookupPanel ? 'true' : 'false'"
        @click="toggleGuestLookup()"
      >
        <span class="bl-toggle-copy">
          <strong>예약번호를 모르시나요?</strong>
          <small>예약 시 입력한 이름, 전화번호, 이메일이 모두 일치하면 예약번호를 다시 찾을 수 있습니다.</small>
        </span>
        <span class="bl-toggle-action">{{ guestLookupToggleLabel }}</span>
      </button>
    </section>

    <transition name="bl-reveal">
      <section v-if="showGuestLookupPanel" ref="guestLookupPanel" class="bl-panel bl-panel--guest">
        <div class="bl-panel-head bl-panel-head--compact">
          <div>
            <span class="bl-panel-eyebrow">Find Reservation Number</span>
            <h2 class="bl-panel-title">예약번호 찾기</h2>
            <p class="bl-panel-desc">예약 시 입력한 정보를 다시 확인한 뒤, 조회 가능한 예약번호 목록을 보여드립니다.</p>
          </div>
          <button type="button" class="bl-btn bl-btn--ghost bl-btn--compact" @click="toggleGuestLookup(false)">닫기</button>
        </div>

        <div class="bl-field-grid bl-field-grid--3">
          <label class="bl-field">
            <span class="bl-field-label">이름 (한글)</span>
            <input
              v-model="guestName"
              class="bl-field-input"
              placeholder="홍길동"
              @keyup.enter="doFindGuest"
            />
          </label>
          <label class="bl-field">
            <span class="bl-field-label">전화번호</span>
            <input
              v-model="guestPhone"
              class="bl-field-input"
              placeholder="010-1234-5678"
              @keyup.enter="doFindGuest"
            />
          </label>
          <label class="bl-field">
            <span class="bl-field-label">이메일</span>
            <input
              v-model="guestEmail"
              class="bl-field-input"
              placeholder="email@example.com"
              @keyup.enter="doFindGuest"
            />
          </label>
        </div>

        <div class="bl-action-row">
          <button type="button" class="bl-btn bl-btn--primary" :disabled="findLoading" @click="doFindGuest">
            {{ findLoading ? '검색 중...' : '예약번호 찾기' }}
          </button>
        </div>
        <p v-if="findError" class="bl-error">{{ findError }}</p>

        <div class="bl-note">
          예약 시 입력한 이름, 전화번호, 이메일이 모두 일치해야 조회할 수 있습니다. 조회된 예약번호를 선택하면 전화번호로 한 번 더 확인한 뒤 상세 화면으로 이동합니다.
        </div>
      </section>
    </transition>

    <section v-if="guestResults && !selectedBooking" class="bl-panel">
      <div class="bl-panel-head bl-panel-head--compact">
        <div>
          <span class="bl-panel-eyebrow">Search Result</span>
          <h2 class="bl-panel-title">예약번호 검색 결과</h2>
          <p class="bl-panel-desc">
            {{ guestResults.length ? `조회 가능한 예약이 ${guestResults.length}건 있습니다. 원하는 예약번호를 선택해 상세를 확인해 주세요.` : '입력한 정보와 일치하는 예약을 찾지 못했습니다.' }}
          </p>
        </div>
      </div>

      <div v-if="guestResults.length" class="bl-number-list">
        <div v-for="item in guestResults" :key="item.bookingNo" class="bl-number-card">
          <div>
            <div class="bl-number-label">예약번호</div>
            <strong class="bl-number-value">{{ item.bookingNo }}</strong>
          </div>
          <button type="button" class="bl-btn bl-btn--primary" @click="lookupFoundBooking(item.bookingNo)">상세 조회</button>
        </div>
      </div>

      <div v-else class="bl-state-card bl-state-card--empty">
        <p class="bl-state-title">일치하는 예약을 찾지 못했습니다.</p>
        <p class="bl-state-text">입력하신 이름, 전화번호, 이메일을 다시 확인해 주세요.</p>
      </div>

      <div class="bl-inline-actions">
        <button type="button" class="bl-btn bl-btn--ghost" @click="resetGuestSearch">다시 검색</button>
      </div>
    </section>

    <div v-if="result && !selectedBooking" class="bl-detail-wrap">
      <booking-detail :booking="result" @cancel="onCancel(result)" @back="result = null" back-label="다시 조회" />
    </div>

    <div v-if="selectedBooking" class="bl-detail-wrap">
      <booking-detail :booking="selectedBooking" @cancel="onCancelSelected" @back="selectedBooking = null" back-label="목록으로" />
    </div>
  </div>
</template>

<script>
import { nextTick } from "vue"
import { hotelApi } from "../api"
import BookingDetail from "../components/BookingDetail.vue"
import {
  getGuestLookupScrollTop,
  getGuestLookupToggleLabel,
  shouldShowGuestLookupPanel,
  shouldShowPrimaryLookup
} from "./bookingLookupState"
import { isFreeCancelable, buildDeadlineMessage } from "../utils/cancelPolicy"

export default {
  name: "BookingLookup",
  components: { BookingDetail },
  data() {
    return {
      isLoggedIn: false,
      myBookings: null,
      selectedBooking: null,
      showGuestLookup: false,
      bookingNo: '',
      lookupPhone: '',
      result: null,
      error: '',
      loading: false,
      guestName: '',
      guestPhone: '',
      guestEmail: '',
      guestResults: null,
      findError: '',
      findLoading: false
    };
  },
  computed: {
    showPrimaryLookup() {
      return shouldShowPrimaryLookup(this.$data)
    },
    showGuestLookupPanel() {
      return shouldShowGuestLookupPanel(this.$data)
    },
    guestLookupToggleLabel() {
      return getGuestLookupToggleLabel(this.showGuestLookup)
    }
  },
  async created() {
    try {
      const res = await fetch('/api/user/me');
      const user = await res.json();
      if (user.id) {
        this.isLoggedIn = true;
        const bookings = await hotelApi.getMyBookings();
        this.myBookings = bookings || [];
      }
    } catch (e) {}
  },
  methods: {
    formatPrice(value) {
      return Number(value || 0).toLocaleString()
    },
    goHotelMain() {
      this.$router.push('/user/hotel')
    },
    selectBooking(booking) {
      this.selectedBooking = booking
    },
    scrollGuestLookupIntoView() {
      const panel = this.$refs.guestLookupPanel
      if (!panel || typeof window === 'undefined') return
      const scrollTop = window.scrollY || window.pageYOffset || 0
      const targetTop = getGuestLookupScrollTop(panel.getBoundingClientRect().top, scrollTop, 112)
      window.scrollTo({ top: targetTop, behavior: 'smooth' })
    },
    async toggleGuestLookup(force) {
      const next = typeof force === 'boolean' ? force : !this.showGuestLookup
      this.showGuestLookup = next
      this.findError = ''
      if (next) this.guestResults = null
      if (next) {
        await nextTick()
        this.scrollGuestLookupIntoView()
      }
    },
    async resetGuestSearch() {
      this.guestResults = null
      this.findError = ''
      this.showGuestLookup = true
      await nextTick()
      this.scrollGuestLookupIntoView()
    },
    normalizePhone(raw) {
      if (raw == null) return ''
      const digits = String(raw).replace(/\D/g, '')
      if (digits.length === 11) {
        return digits.slice(0, 3) + '-' + digits.slice(3, 7) + '-' + digits.slice(7)
      }
      if (digits.length === 10) {
        if (digits.startsWith('02')) {
          return digits.slice(0, 2) + '-' + digits.slice(2, 6) + '-' + digits.slice(6)
        }
        return digits.slice(0, 3) + '-' + digits.slice(3, 6) + '-' + digits.slice(6)
      }
      if (digits.length === 9 && digits.startsWith('02')) {
        return digits.slice(0, 2) + '-' + digits.slice(2, 5) + '-' + digits.slice(5)
      }
      return String(raw).trim()
    },
    async doLookup() {
      this.error = ''
      const bookingNo = (this.bookingNo || '').trim()
      const phone = this.normalizePhone(this.lookupPhone)
      if (!bookingNo || !phone) {
        this.error = '예약번호와 전화번호를 모두 입력해주세요'
        return
      }
      this.bookingNo = bookingNo
      this.lookupPhone = phone
      this.loading = true
      try {
        this.showGuestLookup = false
        this.guestResults = null
        this.result = await hotelApi.lookupBooking(bookingNo, phone)
      } catch (e) {
        this.result = null
        this.error = e.message
      }
      this.loading = false
    },
    async doFindGuest() {
      this.findError = ''
      const guestName = (this.guestName || '').trim()
      const guestPhone = this.normalizePhone(this.guestPhone)
      const guestEmail = (this.guestEmail || '').trim()
      if (!guestName || !guestPhone || !guestEmail) {
        this.findError = '이름, 전화번호, 이메일을 모두 입력해주세요'
        return
      }
      this.guestName = guestName
      this.guestPhone = guestPhone
      this.guestEmail = guestEmail
      this.findLoading = true
      try {
        this.result = null
        this.guestResults = await hotelApi.findGuestBookings(guestName, guestPhone, guestEmail)
      } catch (e) {
        this.guestResults = null
        this.findError = e.message
      }
      this.findLoading = false
    },
    async lookupFoundBooking(bookingNo) {
      this.bookingNo = bookingNo
      this.lookupPhone = this.guestPhone
      this.guestResults = null
      await this.doLookup()
    },
    async onCancel(booking) {
      const modal = window.apModal
      if (!isFreeCancelable(booking)) {
        const msg = buildDeadlineMessage(booking)
        if (modal) await modal.alert(msg, { title: '무료 취소 기간 만료', tone: 'danger', okText: '확인' })
        else alert(msg)
        return
      }
      const ok = modal
        ? await modal.confirm('예약을 취소하시겠습니까?\n체크인 2일 전까지는 무료로 취소됩니다.', { title: '예약 취소', okText: '취소', cancelText: '돌아가기', tone: 'danger' })
        : confirm('정말 예약을 취소하시겠습니까?')
      if (!ok) return
      try {
        await hotelApi.cancelBooking(booking.bookingNo)
        this.result = null
        if (modal) await modal.alert('예약이 취소되었습니다.', { title: '취소 완료', tone: 'info' })
        else alert('예약이 취소되었습니다')
      } catch (e) {
        const msg = e.message || '취소 실패'
        if (modal) await modal.alert(msg, { title: '취소 실패', tone: 'danger' })
        else alert(msg)
      }
    },
    async onCancelSelected() {
      const modal = window.apModal
      const booking = this.selectedBooking
      if (!booking) return
      if (!isFreeCancelable(booking)) {
        const msg = buildDeadlineMessage(booking)
        if (modal) await modal.alert(msg, { title: '무료 취소 기간 만료', tone: 'danger', okText: '확인' })
        else alert(msg)
        return
      }
      const ok = modal
        ? await modal.confirm('예약을 취소하시겠습니까?\n체크인 2일 전까지는 무료로 취소됩니다.', { title: '예약 취소', okText: '취소', cancelText: '돌아가기', tone: 'danger' })
        : confirm('정말 예약을 취소하시겠습니까?')
      if (!ok) return
      try {
        await hotelApi.cancelBooking(booking.bookingNo)
        booking.bookingStatus = '취소'
        this.selectedBooking = null
        if (this.isLoggedIn) {
          this.myBookings = await hotelApi.getMyBookings() || []
        }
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

<style scoped>
.bl-page {
  max-width: 960px;
  margin: 0 auto;
  display: grid;
  gap: 22px;
  color: #1a0f36;
}

.bl-hero {
  position: relative;
  overflow: hidden;
  padding: 32px;
  border: 1px solid rgba(94, 61, 150, 0.16);
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(232, 224, 244, 0.95), transparent 38%),
    linear-gradient(135deg, #fcfbff 0%, #f6f1fd 100%);
  box-shadow: 0 18px 36px rgba(26, 15, 54, 0.08);
}

.bl-hero::after {
  content: '';
  position: absolute;
  right: -24px;
  top: -48px;
  width: 180px;
  height: 180px;
  border-radius: 50%;
  background: rgba(94, 61, 150, 0.08);
}

.bl-hero-copy,
.bl-hero-pills {
  position: relative;
  z-index: 1;
}

.bl-eyebrow,
.bl-panel-eyebrow {
  display: inline-block;
  margin-bottom: 10px;
  font-size: 12px;
  font-weight: 700;
  color: #7c6a9b;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.bl-hero-title {
  margin: 0;
  font-size: 34px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.bl-hero-desc {
  max-width: 620px;
  margin: 12px 0 0;
  font-size: 15px;
  line-height: 1.7;
  color: #5f5473;
}

.bl-hero-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.bl-pill {
  display: inline-flex;
  align-items: center;
  min-height: 36px;
  padding: 0 14px;
  border: 1px solid rgba(94, 61, 150, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  font-size: 13px;
  font-weight: 600;
  color: #4c3d66;
}

.bl-panel {
  padding: 28px 30px;
  border: 1px solid #e7e1ef;
  border-radius: 24px;
  background: #fff;
  box-shadow: 0 18px 36px rgba(26, 15, 54, 0.06);
}

.bl-panel--guest {
  background: linear-gradient(180deg, #fff 0%, #fcfaff 100%);
}

.bl-panel-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 18px;
  margin-bottom: 22px;
}

.bl-panel-head--compact {
  margin-bottom: 18px;
}

.bl-panel-title {
  margin: 0;
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.bl-panel-desc {
  max-width: 620px;
  margin: 10px 0 0;
  font-size: 14px;
  line-height: 1.65;
  color: #6f677f;
}

.bl-count-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 64px;
  height: 40px;
  padding: 0 16px;
  border-radius: 999px;
  background: #f4effb;
  color: #5e3d96;
  font-size: 14px;
  font-weight: 700;
}

.bl-field-grid {
  display: grid;
  gap: 14px;
}

.bl-field-grid--2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.bl-field-grid--3 {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.bl-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bl-field-label {
  font-size: 13px;
  font-weight: 600;
  color: #4c3d66;
}

.bl-field-input {
  width: 100%;
  height: 52px;
  padding: 0 16px;
  border: 1px solid #dfd7eb;
  border-radius: 14px;
  background: #fcfbff;
  font-size: 15px;
  color: #1a0f36;
  transition: border-color 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
  box-sizing: border-box;
}

.bl-field-input:focus {
  outline: none;
  border-color: #8b6ac5;
  box-shadow: 0 0 0 4px rgba(94, 61, 150, 0.12);
  background: #fff;
}

.bl-action-row {
  display: flex;
  gap: 12px;
  margin-top: 18px;
}

.bl-inline-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 18px;
  flex-wrap: wrap;
}

.bl-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 48px;
  padding: 0 18px;
  border: 1px solid transparent;
  border-radius: 14px;
  background: #fff;
  color: #1a0f36;
  font-family: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease, background 0.18s ease;
}

.bl-btn:hover {
  transform: translateY(-1px);
}

.bl-btn:disabled {
  opacity: 0.7;
  cursor: wait;
  transform: none;
}

.bl-btn--primary {
  background: linear-gradient(135deg, #5e3d96 0%, #7b57bf 100%);
  color: #fff;
  box-shadow: 0 12px 24px rgba(94, 61, 150, 0.24);
}

.bl-btn--ghost {
  border-color: #ddd4eb;
  color: #5e3d96;
  background: #fff;
}

.bl-btn--compact {
  min-height: 42px;
  padding: 0 14px;
}

.bl-btn--wide {
  width: 100%;
}

.bl-error {
  margin: 12px 0 0;
  padding: 11px 13px;
  border: 1px solid #fed7aa;
  border-radius: 12px;
  background: #fff7ed;
  color: #c2410c;
  font-size: 13px;
  font-weight: 700;
}

.bl-toggle-card {
  width: 100%;
  margin-top: 18px;
  padding: 18px 0 0;
  border: none;
  border-top: 1px dashed #e4dcef;
  background: transparent;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  text-align: left;
  cursor: pointer;
  font-family: inherit;
}

.bl-toggle-copy strong {
  display: block;
  font-size: 16px;
  font-weight: 700;
  color: #1a0f36;
}

.bl-toggle-copy small {
  display: block;
  margin-top: 5px;
  font-size: 13px;
  line-height: 1.55;
  color: #6f677f;
}

.bl-toggle-action {
  flex-shrink: 0;
  font-size: 14px;
  font-weight: 700;
  color: #5e3d96;
}

.bl-note {
  margin-top: 18px;
  padding: 14px 16px;
  border: 1px solid #ebe4f5;
  border-radius: 16px;
  background: #f8f4fd;
  color: #5f5473;
  font-size: 13px;
  line-height: 1.65;
}

.bl-booking-list,
.bl-number-list {
  display: grid;
  gap: 14px;
}

.bl-booking-card {
  width: 100%;
  padding: 16px;
  border: 1px solid #e7e1ef;
  border-radius: 20px;
  background: linear-gradient(180deg, #fff 0%, #fcfbff 100%);
  display: grid;
  grid-template-columns: 140px minmax(0, 1fr) auto;
  align-items: center;
  gap: 18px;
  font-family: inherit;
  color: inherit;
  text-align: left;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.bl-booking-card:hover {
  transform: translateY(-2px);
  border-color: rgba(94, 61, 150, 0.24);
  box-shadow: 0 16px 28px rgba(26, 15, 54, 0.08);
}

.bl-booking-thumb {
  width: 140px;
  height: 104px;
  object-fit: cover;
  border-radius: 16px;
  background: #f4effb;
}

.bl-booking-body {
  min-width: 0;
  display: grid;
  gap: 10px;
}

.bl-booking-top {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.bl-booking-hotel {
  font-size: 18px;
  font-weight: 700;
  color: #1a0f36;
}

.bl-booking-no {
  font-size: 13px;
  font-weight: 600;
  color: #7c7491;
}

.bl-booking-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 10px;
}

.bl-chip {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  background: #f7f3fd;
  color: #5b5270;
  font-size: 12px;
  font-weight: 600;
}

.bl-booking-side {
  display: grid;
  justify-items: end;
  gap: 10px;
}

.bl-booking-side-label {
  font-size: 12px;
  font-weight: 600;
  color: #7c7491;
}

.bl-booking-price {
  font-size: 23px;
  font-weight: 800;
  color: #5e3d96;
}

.bl-status {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.bl-status.confirmed {
  border: 1px solid rgba(4, 120, 87, 0.12);
  background: #effcf6;
  color: #047857;
}

.bl-status.cancelled {
  border: 1px solid rgba(190, 24, 93, 0.12);
  background: #fff1f2;
  color: #be123c;
}

.bl-state-card {
  padding: 28px 24px;
  border: 1px dashed #d7cceb;
  border-radius: 20px;
  background: #fbf9ff;
  text-align: center;
}

.bl-state-card--empty {
  background: linear-gradient(180deg, #fbf9ff 0%, #fff 100%);
}

.bl-state-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  color: #1a0f36;
}

.bl-state-text {
  margin: 10px auto 0;
  max-width: 520px;
  font-size: 14px;
  line-height: 1.7;
  color: #6f677f;
}

.bl-number-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  border: 1px solid #e7e1ef;
  border-radius: 18px;
  background: #fcfbff;
}

.bl-number-label {
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #7c7491;
  letter-spacing: 0.06em;
  text-transform: uppercase;
}

.bl-number-value {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 0.02em;
  color: #1a0f36;
}

.bl-detail-wrap {
  display: grid;
}

.bl-reveal-enter-active,
.bl-reveal-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.bl-reveal-enter-from,
.bl-reveal-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 900px) {
  .bl-field-grid--3,
  .bl-booking-card {
    grid-template-columns: 1fr;
  }

  .bl-booking-thumb {
    width: 100%;
    height: 190px;
  }

  .bl-booking-side {
    justify-items: start;
  }
}

@media (max-width: 768px) {
  .bl-page {
    gap: 18px;
  }

  .bl-hero {
    padding: 24px 20px;
    border-radius: 22px;
  }

  .bl-hero-title {
    font-size: 28px;
  }

  .bl-panel {
    padding: 22px 18px;
    border-radius: 20px;
  }

  .bl-panel-head,
  .bl-number-card,
  .bl-toggle-card,
  .bl-action-row,
  .bl-inline-actions {
    flex-direction: column;
    align-items: flex-start;
  }

  .bl-field-grid--2 {
    grid-template-columns: 1fr;
  }

  .bl-booking-card {
    gap: 14px;
  }

  .bl-btn,
  .bl-btn--compact {
    width: 100%;
  }
}
</style>
