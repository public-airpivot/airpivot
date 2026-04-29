/**
 * 호텔 예약 취소 정책 유틸.
 * HotelBooking.cancelDeadline = checkIn - 2일. 이 날짜가 오늘 이전이면 무료 취소 불가.
 */

function toStartOfDay(d) {
  const x = new Date(d);
  x.setHours(0, 0, 0, 0);
  return x;
}

function parseDeadline(booking) {
  if (!booking) return null;
  const raw = booking.cancelDeadline || booking.cancel_deadline;
  if (!raw) return null;
  const d = new Date(raw);
  if (isNaN(d.getTime())) return null;
  return toStartOfDay(d);
}

export function isFreeCancelable(booking) {
  if (!booking) return false;
  if (booking.bookingStatus === '취소') return false;
  const deadline = parseDeadline(booking);
  if (!deadline) return true; // 정책 미정 예약은 관대하게 통과
  const today = toStartOfDay(new Date());
  return today.getTime() <= deadline.getTime();
}

export function buildDeadlineMessage(booking) {
  const deadline = parseDeadline(booking);
  if (!deadline) {
    return '무료 취소 기간이 경과했습니다.\n예약 취소가 필요하신 경우 고객센터로 문의해 주세요.';
  }
  const y = deadline.getFullYear();
  const m = String(deadline.getMonth() + 1).padStart(2, '0');
  const d = String(deadline.getDate()).padStart(2, '0');
  return '무료 취소 기간이 경과했습니다.\n이 예약의 무료 취소 마감일은 ' + y + '-' + m + '-' + d + ' 까지였습니다.\n취소가 필요하신 경우 고객센터로 문의해 주세요.';
}
