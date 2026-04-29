// Hotel API 호출 함수 모음 — web 모듈 프록시 경유 (세션 인증 적용)
const HOTEL_API = '/api/hotel';

export const hotelApi = {
  // 검색 옵션 (국가/도시/태그 목록)
  async getSearchOptions() {
    const res = await fetch(HOTEL_API + '/search/options');
    return res.json();
  },

  // 호텔 검색
  async search(params) {
    const qs = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => { if (v != null && v !== '') qs.set(k, v); });
    const res = await fetch(HOTEL_API + '/search?' + qs);
    return res.json();
  },

  // 도시별 대표 호텔
  async getCityTopHotels() {
    const res = await fetch(HOTEL_API + '/cities/top');
    return res.json();
  },

  // 호텔 상세
  async getDetail(hotelCode) {
    const res = await fetch(HOTEL_API + '/' + hotelCode);
    return res.json();
  },

  // 객실 목록
  async getRooms(hotelCode) {
    const res = await fetch(HOTEL_API + '/' + hotelCode + '/rooms');
    return res.json();
  },

  // 예약 생성
  async createBooking(data) {
    const res = await fetch(HOTEL_API + '/booking', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!res.ok) {
      const err = await res.json();
      throw new Error(err.message || '예약 실패');
    }
    return res.json();
  },

  // 예약 상세
  async getBooking(bookingNo) {
    const res = await fetch(HOTEL_API + '/booking/' + bookingNo);
    if (!res.ok) {
      const err = await res.json();
      throw new Error(err.message || '조회 실패');
    }
    return res.json();
  },

  // 비회원/통합 예약 조회
  async lookupBooking(bookingNo, guestPhone) {
    const res = await fetch(HOTEL_API + '/booking/lookup', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ bookingNo, guestPhone })
    });
    if (!res.ok) {
      const err = await res.json();
      throw new Error(err.message || '조회 실패');
    }
    return res.json();
  },

  // 예약 취소
  async cancelBooking(bookingNo) {
    let res;
    try {
      res = await fetch(HOTEL_API + '/booking/' + bookingNo, { method: 'DELETE' });
    } catch (e) {
      throw new Error('네트워크 오류로 취소 요청을 보낼 수 없습니다. 잠시 후 다시 시도해주세요.');
    }
    if (!res.ok) {
      let message = '취소 실패';
      try {
        const err = await res.json();
        if (err && err.message) message = err.message;
      } catch (_) {
        // 응답 본문이 JSON이 아닐 때 기본 메시지 유지
      }
      throw new Error(message);
    }
    return res.json();
  },

  // 추천 섹션 (메인 페이지용)
  async getDisplaySections() {
    const res = await fetch(HOTEL_API + '/display/sections');
    return res.json();
  },

  // 주변 숙소
  async getNearbyHotels(hotelCode, limit = 8) {
    const res = await fetch(HOTEL_API + '/' + hotelCode + '/nearby?limit=' + limit);
    return res.json();
  },

  // 호텔 코드 배열로 카드 조회 (최근 확인용)
  async getHotelsByCode(codes) {
    const res = await fetch(HOTEL_API + '/cards', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ codes })
    });
    return res.json();
  },

  // 로그인 사용자 내 예약 목록
  async getMyBookings() {
    const res = await fetch(HOTEL_API + '/booking/my');
    if (!res.ok) {
      if (res.status === 401) return null; // 비로그인
      throw new Error('조회 실패');
    }
    return res.json();
  },

  // 실시간 연동 모드 상태 (비회원 차단 안내용)
  async getRealtimeMode() {
    try {
      const res = await fetch(HOTEL_API + '/booking/realtime-mode');
      if (!res.ok) return { realtime: false };
      return await res.json();
    } catch (e) {
      return { realtime: false };
    }
  },

  // 비회원 예약 검색 (이름+전화번호+이메일)
  async findGuestBookings(guestName, guestPhone, guestEmail) {
    const res = await fetch(HOTEL_API + '/booking/find-guest', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ guestName, guestPhone, guestEmail })
    });
    if (!res.ok) {
      const err = await res.json();
      throw new Error(err.message || '조회 실패');
    }
    return res.json();
  }
};
