(() => {
  "use strict";

  const bookingCode = document.body.dataset.bookingCode;
  const summaryArea = document.getElementById("acSummaryArea");

  function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR") + "원";
  }

  function formatDateTime(value) {
    if (!value) return "-";
    return String(value).replace("T", " ").substring(0, 16);
  }

  function segmentText(segment) {
    if (!segment) return "";
    return `
      <div class="ac-segment">
        <div class="ac-segment-title">${segment.direction === "OUTBOUND" ? "가는 편" : "오는 편"}</div>
        <div class="ac-segment-route">${segment.airline} ${segment.flightNo} / ${segment.depAirportCode} → ${segment.arrAirportCode}</div>
        <div class="ac-segment-time">${formatDateTime(segment.depTime)} ~ ${formatDateTime(segment.arrTime)}</div>
      </div>
    `;
  }

  async function loadDetail() {
    const response = await fetch(`/user/air-bookings/${encodeURIComponent(bookingCode)}`);
    if (!response.ok) {
      throw new Error("예약 완료 정보 조회에 실패했습니다.");
    }

    const detail = await response.json();

    summaryArea.innerHTML = `
      <div class="ac-row"><span>예약코드</span><strong>${detail.bookingCode}</strong></div>
      <div class="ac-row"><span>예약상태</span><strong>${detail.bookingStatus}</strong></div>
      <div class="ac-row"><span>총 결제금액</span><strong>${formatNumber(detail.totalPrice)}</strong></div>
      <div class="ac-row"><span>예약자</span><strong>${detail.bookerName || "-"}</strong></div>
      <div class="ac-row"><span>이메일</span><strong>${detail.bookerEmail || "-"}</strong></div>
      <div class="ac-segments">
        ${segmentText(detail.outboundSegment)}
        ${segmentText(detail.inboundSegment)}
      </div>
    `;
  }

  async function init() {
    try {
      await loadDetail();
    } catch (e) {
      summaryArea.innerHTML = "예약 완료 정보를 불러오지 못했습니다.";
      alert(e.message || "예약 완료 화면 로딩 중 오류가 발생했습니다.");
    }
  }

  init();
})();