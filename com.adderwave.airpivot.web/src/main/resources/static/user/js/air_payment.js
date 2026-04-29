(() => {
  "use strict";

  const bookingCode = document.body.dataset.bookingCode;

  const bookingCodeText = document.getElementById("apBookingCodeText");
  const segmentArea = document.getElementById("apSegmentArea");
  const bookerArea = document.getElementById("apBookerArea");
  const bookingStatusEl = document.getElementById("apBookingStatus");
  const passengerSummaryEl = document.getElementById("apPassengerSummary");
  const holdExpiresAtEl = document.getElementById("apHoldExpiresAt");
  const totalPriceEl = document.getElementById("apTotalPrice");
  const fakePayBtn = document.getElementById("apFakePayBtn");
  const backReserveBtn = document.getElementById("apBackReserveBtn");

  let bookingDetail = null;
  let opening = false;

  function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR") + "원";
  }

  function formatDateTime(value) {
    if (!value) return "-";
    return String(value).replace("T", " ").substring(0, 16);
  }

  function durationText(minutes) {
    if (!minutes || minutes <= 0) return "소요시간 미확인";
    return `${Math.floor(minutes / 60)}시간 ${minutes % 60}분`;
  }

  function segmentCard(title, segment) {
    if (!segment) return "";

    return `
      <div class="ap-segment-card">
        <div class="ap-segment-top">
          <div class="ap-segment-badge">${title}</div>
          <div class="ap-segment-airline">${segment.airline}${segment.flightNo ? " " + segment.flightNo : ""}</div>
        </div>

        <div class="ap-segment-route">
          <div class="ap-time-box">
            <strong>${String(segment.depTime).substring(11, 16)}</strong>
            <span>${segment.depAirportCode}</span>
          </div>

          <div class="ap-route-mid">
            <div class="ap-route-line"></div>
            <div class="ap-route-duration">${durationText(segment.durationMinutes)}</div>
          </div>

          <div class="ap-time-box">
            <strong>${String(segment.arrTime).substring(11, 16)}</strong>
            <span>${segment.arrAirportCode}</span>
          </div>
        </div>

        <div class="ap-segment-meta">
          <span>${formatDateTime(segment.depTime)} 출발</span>
          <strong>${formatNumber(segment.totalPrice)}</strong>
        </div>
      </div>
    `;
  }

  function renderBooker(detail) {
    return `
      <div class="ap-booker-item">
        <span class="ap-booker-label">이름</span>
        <strong class="ap-booker-value">${detail.bookerName || "-"}</strong>
      </div>
      <div class="ap-booker-item">
        <span class="ap-booker-label">휴대폰</span>
        <strong class="ap-booker-value">${detail.bookerPhone || "-"}</strong>
      </div>
      <div class="ap-booker-item ap-booker-item--full">
        <span class="ap-booker-label">이메일</span>
        <strong class="ap-booker-value">${detail.bookerEmail || "-"}</strong>
      </div>
    `;
  }

  async function loadBookingDetail() {
    const response = await fetch(`/user/air-bookings/${encodeURIComponent(bookingCode)}`);
    if (!response.ok) {
      throw new Error("결제 정보 조회에 실패했습니다.");
    }

    bookingDetail = await response.json();

    bookingCodeText.textContent = bookingDetail.bookingCode;
    segmentArea.innerHTML =
      segmentCard("가는 편", bookingDetail.outboundSegment) +
      segmentCard("오는 편", bookingDetail.inboundSegment);

    bookerArea.innerHTML = renderBooker(bookingDetail);

    bookingStatusEl.textContent = bookingDetail.bookingStatus;
    passengerSummaryEl.textContent =
      `성인 ${bookingDetail.adultCount} / 소아 ${bookingDetail.childCount} / 유아 ${bookingDetail.infantCount}`;
    holdExpiresAtEl.textContent = formatDateTime(bookingDetail.holdExpiresAt);
    totalPriceEl.textContent = formatNumber(bookingDetail.totalPrice);

    fakePayBtn.textContent = "KG이니시스 결제창 열기";
  }

  function openInicisPayPage() {
    if (opening) {
      return;
    }

    if (!bookingDetail) {
      alert("예약 정보를 다시 확인해 주세요.");
      return;
    }

    if (bookingDetail.bookingStatus !== "HELD") {
      alert("현재 상태에서는 결제를 진행할 수 없습니다. 상태: " + bookingDetail.bookingStatus);
      return;
    }

    opening = true;
    fakePayBtn.disabled = true;
    fakePayBtn.textContent = "결제창 이동 중...";

    window.location.href = `/user/air-pay/${encodeURIComponent(bookingCode)}`;
  }

  function bindEvents() {
    fakePayBtn.addEventListener("click", openInicisPayPage);

    backReserveBtn.addEventListener("click", () => {
      window.location.href = `/user/air/reserve?bookingCode=${encodeURIComponent(bookingCode)}`;
    });
  }

  async function init() {
    try {
      await loadBookingDetail();
      bindEvents();
    } catch (e) {
      alert(e.message || "결제 페이지 로딩 중 오류가 발생했습니다.");
    }
  }

  init();
})();