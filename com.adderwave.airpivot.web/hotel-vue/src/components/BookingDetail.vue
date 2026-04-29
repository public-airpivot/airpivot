<template>
  <div class="bd">
    <!-- 헤더: 상태 + 예약번호 + 실연동 뱃지 -->
    <div class="bd-header">
      <span :class="['bd-status', booking.bookingStatus === '취소' ? 'cancelled' : 'confirmed']">
        {{booking.bookingStatus}}
      </span>
      <span class="bd-no">{{booking.bookingNo}}</span>
      <span v-if="booking.isRealtime" class="bd-realtime-badge" title="외부 호텔 시스템과 실시간 연동된 예약입니다">
        ⚡ 실시간 연동 예약
      </span>
    </div>

    <!-- 실시간 연동 확인번호 강조 박스 -->
    <div v-if="booking.isRealtime && booking.hotelbedsRef" class="bd-realtime-card">
      <div class="bd-realtime-card-head">
        <span class="bd-realtime-card-label">호텔 연동 확인번호</span>
        <span class="bd-realtime-card-status" v-if="booking.hotelbedsStatus">{{ booking.hotelbedsStatus }}</span>
      </div>
      <div class="bd-realtime-ref-row">
        <code class="bd-realtime-ref">{{ booking.hotelbedsRef }}</code>
        <button type="button" class="bd-copy-btn" @click="copyRef" :class="{copied: refCopied}">
          {{ refCopied ? '복사됨' : '복사' }}
        </button>
      </div>
      <p class="bd-realtime-card-desc">
        외부 호텔 시스템(Hotelbeds)에 실제 예약이 등록되었습니다. 객실 재고가 즉시 차감됩니다.
      </p>
      <div v-if="booking.hotelbedsCancelRef" class="bd-realtime-cancel-info">
        <span class="bd-realtime-cancel-label">취소 확인번호</span>
        <code class="bd-realtime-ref bd-realtime-ref--small">{{ booking.hotelbedsCancelRef }}</code>
      </div>
    </div>

    <!-- 호텔 이미지 -->
    <div class="bd-images" v-if="allImages.length > 0">
      <img v-for="(img, i) in allImages" :key="i" :src="img" class="bd-img"
           :class="{'bd-img-main': i === 0}" @error="$event.target.style.display='none'" />
    </div>

    <!-- 호텔 정보 -->
    <div class="bd-hotel-section">
      <div class="bd-hotel-main">
        <h2 class="bd-hotel-name">
          {{booking.hotelName}}
          <span class="bd-stars" v-if="booking.starRating">{{'★'.repeat(booking.starRating)}}</span>
        </h2>
        <p class="bd-hotel-type" v-if="booking.accommodationType">{{booking.accommodationType}}</p>
        <p class="bd-hotel-addr" v-if="booking.address">{{booking.address}}</p>
        <p class="bd-hotel-city" v-if="booking.cityName">{{booking.cityName}}, {{booking.countryCode}}</p>
      </div>
      <div class="bd-hotel-contact" v-if="booking.hotelPhone || booking.hotelEmail">
        <p v-if="booking.hotelPhone">{{booking.hotelPhone}}</p>
        <p v-if="booking.hotelEmail">{{booking.hotelEmail}}</p>
      </div>
    </div>

    <!-- 숙박 정보 -->
    <div class="bd-section">
      <h3 class="bd-section-title">숙박 정보</h3>
      <div class="bd-grid">
        <div class="bd-item">
          <span class="bd-label">체크인</span>
          <strong>{{booking.checkIn}}</strong>
        </div>
        <div class="bd-item">
          <span class="bd-label">체크아웃</span>
          <strong>{{booking.checkOut}}</strong>
        </div>
        <div class="bd-item">
          <span class="bd-label">숙박</span>
          <strong>{{nights}}박</strong>
        </div>
        <div class="bd-item">
          <span class="bd-label">인원</span>
          <strong>성인 {{booking.adults}}<span v-if="booking.children"> / 아동 {{booking.children}}</span></strong>
        </div>
      </div>
    </div>

    <!-- 객실 정보 -->
    <div class="bd-section">
      <h3 class="bd-section-title">객실 정보</h3>
      <div class="bd-room">
        <div class="bd-room-images" v-if="booking.roomImages && booking.roomImages.length > 0">
          <img v-for="(img, i) in booking.roomImages" :key="i" :src="img" class="bd-room-img"
               @error="$event.target.style.display='none'" />
        </div>
        <div class="bd-room-info">
          <p class="bd-room-name">{{booking.roomName || booking.roomCode}}</p>
          <p class="bd-room-type" v-if="booking.roomTypeName">{{booking.roomTypeName}}</p>
          <div class="bd-room-specs">
            <span v-if="booking.boardName" class="bd-spec">{{booking.boardName}}</span>
            <span v-if="booking.roomSize" class="bd-spec">{{booking.roomSize}}m²</span>
            <span v-if="booking.maxAdults" class="bd-spec">최대 성인 {{booking.maxAdults}}명</span>
            <span v-if="booking.maxChildren" class="bd-spec">아동 {{booking.maxChildren}}명</span>
          </div>
        </div>
      </div>
      <!-- 객실 시설 -->
      <div class="bd-facilities" v-if="booking.roomFacilities && booking.roomFacilities.length > 0">
        <span v-for="(f, i) in booking.roomFacilities" :key="i" class="bd-facility-chip">
          {{f.description}}<small v-if="f.isFree === false" class="bd-paid"> (유료)</small>
        </span>
      </div>
    </div>

    <!-- 투숙객 정보 -->
    <div class="bd-section">
      <h3 class="bd-section-title">투숙객 정보</h3>
      <div class="bd-grid">
        <div class="bd-item"><span class="bd-label">한글 이름</span><strong>{{booking.guestNameKo}}</strong></div>
        <div class="bd-item"><span class="bd-label">영문 이름</span><strong>{{booking.guestLastNameEn}} / {{booking.guestFirstNameEn}}</strong></div>
        <div class="bd-item"><span class="bd-label">연락처</span><strong>{{booking.guestPhone}}</strong></div>
        <div class="bd-item"><span class="bd-label">이메일</span><strong>{{booking.guestEmail}}</strong></div>
        <div class="bd-item" v-if="booking.arrivalTime"><span class="bd-label">도착 예정</span><strong>{{booking.arrivalTime}}</strong></div>
        <div class="bd-item" v-if="booking.smokingPreference"><span class="bd-label">흡연 선호</span><strong>{{booking.smokingPreference}}</strong></div>
        <div class="bd-item bd-full" v-if="booking.specialRequest"><span class="bd-label">특별 요청</span><strong>{{booking.specialRequest}}</strong></div>
      </div>
    </div>

    <!-- 결제 정보 -->
    <div class="bd-section">
      <h3 class="bd-section-title">결제 정보</h3>
      <div class="bd-grid">
        <div class="bd-item"><span class="bd-label">결제수단</span><strong>{{payMethodLabel}}</strong></div>
      </div>
      <div class="bd-total">
        <span>총 결제금액</span>
        <span class="bd-total-price">₩{{Number(booking.totalPrice).toLocaleString()}}</span>
      </div>
    </div>

    <!-- 취소 안내 -->
    <div class="bd-cancel-info" v-if="booking.bookingStatus !== '취소'">
      <strong>취소 안내</strong>
      <p>{{booking.cancelDeadline}} 까지 무료 취소 가능</p>
    </div>
    <div class="bd-cancel-info bd-cancelled-info" v-else>
      <strong>취소된 예약</strong>
      <p>이 예약은 취소되었습니다.</p>
    </div>

    <!-- 버튼 -->
    <div class="bd-actions">
      <button v-if="booking.bookingStatus !== '취소'" @click="$emit('cancel')" class="hv-btn bd-btn-cancel">예약 취소</button>
      <button @click="$emit('back')" class="hv-btn hv-btn--primary">{{backLabel}}</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'BookingDetail',
  props: {
    booking: { type: Object, required: true },
    backLabel: { type: String, default: '돌아가기' }
  },
  data() { return { refCopied: false }; },
  methods: {
    async copyRef() {
      const ref = this.booking && this.booking.hotelbedsRef;
      if (!ref) return;
      try {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          await navigator.clipboard.writeText(ref);
        } else {
          const ta = document.createElement('textarea');
          ta.value = ref; document.body.appendChild(ta);
          ta.select(); document.execCommand('copy'); document.body.removeChild(ta);
        }
        this.refCopied = true;
        setTimeout(() => { this.refCopied = false; }, 2000);
      } catch (e) {}
    }
  },
  computed: {
    nights() {
      if (!this.booking.checkIn || !this.booking.checkOut) return 0;
      const d1 = new Date(this.booking.checkIn), d2 = new Date(this.booking.checkOut);
      return Math.max(0, Math.round((d2 - d1) / 86400000));
    },
    allImages() {
      const imgs = [];
      if (this.booking.thumbnail) imgs.push(this.booking.thumbnail);
      if (this.booking.hotelImages) {
        for (const img of this.booking.hotelImages) {
          if (!imgs.includes(img)) imgs.push(img);
        }
      }
      return imgs.slice(0, 4);
    },
    payMethodLabel() {
      const map = { card: '신용/체크카드', kakaopay: '카카오페이', naverpay: '네이버페이', tosspay: '토스페이' };
      return map[this.booking.paymentMethod] || this.booking.paymentMethod || '-';
    }
  }
}
</script>

<style scoped>
.bd { max-width: 680px; margin: 0 auto; }

/* 헤더 */
.bd-header { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.bd-status { font-size: 13px; font-weight: 700; padding: 4px 12px; border-radius: 6px; }
.bd-status.confirmed { background: #ecfdf5; color: #059669; }
.bd-status.cancelled { background: #fef2f2; color: #dc2626; }
.bd-no { font-size: 14px; color: #666; }

/* 실시간 뱃지 */
.bd-realtime-badge {
  display: inline-flex; align-items: center; gap: 4px;
  font-size: 12px; font-weight: 800; padding: 4px 12px; border-radius: 14px;
  background: linear-gradient(90deg, #f59e0b, #d97706);
  color: #fff; box-shadow: 0 2px 8px rgba(245, 158, 11, .3);
}

/* 실시간 확인번호 카드 */
.bd-realtime-card {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border: 2px solid #f59e0b; border-radius: 12px;
  padding: 16px 18px; margin-bottom: 18px;
  box-shadow: 0 4px 12px rgba(245, 158, 11, .12);
}
.bd-realtime-card-head {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;
}
.bd-realtime-card-label { font-size: 13px; font-weight: 700; color: #92400e; }
.bd-realtime-card-status {
  font-size: 11px; font-weight: 800; color: #fff; background: #059669;
  padding: 3px 10px; border-radius: 10px; letter-spacing: 0.3px;
}
.bd-realtime-ref-row { display: flex; gap: 8px; align-items: center; margin-bottom: 8px; }
.bd-realtime-ref {
  flex: 1; font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 18px; font-weight: 800; color: #78350f;
  background: #fff; padding: 10px 14px; border-radius: 8px;
  border: 1px solid #fde68a; letter-spacing: 1px;
}
.bd-realtime-ref--small { font-size: 13px; padding: 6px 10px; }
.bd-copy-btn {
  background: #92400e; color: #fff; border: none; padding: 8px 16px;
  border-radius: 8px; font-size: 13px; font-weight: 700; cursor: pointer;
  white-space: nowrap;
}
.bd-copy-btn.copied { background: #059669; }
.bd-copy-btn:hover { opacity: 0.9; }
.bd-realtime-card-desc { font-size: 12px; color: #92400e; margin: 0; line-height: 1.5; }
.bd-realtime-cancel-info {
  margin-top: 10px; padding-top: 10px; border-top: 1px dashed #fde68a;
  display: flex; align-items: center; gap: 8px;
}
.bd-realtime-cancel-label { font-size: 12px; color: #92400e; font-weight: 700; }

/* 이미지 그리드 */
.bd-images {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
  max-height: 240px;
}
.bd-img { width: 100%; height: 120px; object-fit: cover; }
.bd-img-main { grid-row: 1 / 3; height: 240px; }

/* 호텔 정보 */
.bd-hotel-section {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid #eee;
}
.bd-hotel-name { font-size: 20px; margin: 0 0 4px 0; }
.bd-stars { color: #f59e0b; font-size: 14px; margin-left: 4px; }
.bd-hotel-type { font-size: 13px; color: #888; margin: 0; }
.bd-hotel-addr { font-size: 13px; color: #555; margin: 4px 0 0; }
.bd-hotel-city { font-size: 13px; color: #888; margin: 2px 0 0; }
.bd-hotel-contact { text-align: right; font-size: 13px; color: #666; }
.bd-hotel-contact p { margin: 2px 0; }

/* 섹션 */
.bd-section {
  background: #f9fafb; border-radius: 10px; padding: 16px; margin-bottom: 12px;
}
.bd-section-title { font-size: 15px; margin: 0 0 12px 0; color: #333; }

/* 그리드 */
.bd-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.bd-item { display: flex; flex-direction: column; gap: 2px; }
.bd-item.bd-full { grid-column: 1 / -1; }
.bd-label { font-size: 12px; color: #888; }
.bd-item strong { font-size: 14px; font-weight: 500; }

/* 객실 */
.bd-room { display: flex; gap: 14px; margin-bottom: 10px; }
.bd-room-images { display: flex; gap: 4px; flex-shrink: 0; }
.bd-room-img { width: 90px; height: 68px; object-fit: cover; border-radius: 6px; }
.bd-room-info { flex: 1; }
.bd-room-name { font-size: 15px; font-weight: 600; margin: 0 0 4px; }
.bd-room-type { font-size: 13px; color: #888; margin: 0 0 6px; }
.bd-room-specs { display: flex; flex-wrap: wrap; gap: 6px; }
.bd-spec {
  font-size: 12px; background: #fff; border: 1px solid #e5e7eb;
  padding: 2px 8px; border-radius: 4px; color: #555;
}

/* 시설 칩 */
.bd-facilities { display: flex; flex-wrap: wrap; gap: 5px; margin-top: 10px; }
.bd-facility-chip {
  font-size: 12px; background: #fff; border: 1px solid #e5e7eb;
  padding: 3px 10px; border-radius: 14px; color: #555;
}
.bd-paid { color: #ef4444; margin-left: 2px; }

/* 결제 */
.bd-total {
  display: flex; justify-content: space-between; align-items: center;
  margin-top: 12px; padding-top: 12px; border-top: 1px solid #e5e7eb;
}
.bd-total-price { font-size: 22px; font-weight: 800; color: #111; }

/* 취소 안내 */
.bd-cancel-info {
  background: #fffbeb; border: 1px solid #fde68a; border-radius: 8px;
  padding: 12px 16px; margin-bottom: 16px;
}
.bd-cancel-info strong { font-size: 14px; }
.bd-cancel-info p { font-size: 13px; color: #92400e; margin: 4px 0 0; }
.bd-cancelled-info { background: #fef2f2; border-color: #fecaca; }
.bd-cancelled-info p { color: #dc2626; }

/* 버튼 */
.bd-actions { display: flex; gap: 8px; justify-content: center; }
.bd-btn-cancel { background: #ef4444; color: #fff; border-color: #ef4444; }
</style>
