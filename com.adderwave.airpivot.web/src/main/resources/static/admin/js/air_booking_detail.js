(() => {
  "use strict";

  const bookingCode = document.body.dataset.bookingCode;

  const actionArea = document.getElementById("abdActionArea");
  const summaryArea = document.getElementById("abdSummaryArea");
  const bookerArea = document.getElementById("abdBookerArea");
  const segmentArea = document.getElementById("abdSegmentArea");
  const passengerArea = document.getElementById("abdPassengerArea");

  const confirmBtn = document.getElementById("abdConfirmBtn");
  const cancelBtn = document.getElementById("abdCancelBtn");

  let detail = null;
  let working = false;

  function escapeHtml(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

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

  function statusClass(status) {
    switch (status) {
      case "HELD":
        return "abd-badge abd-badge--held";
      case "CONFIRMED":
        return "abd-badge abd-badge--confirmed";
      case "CANCELLED":
        return "abd-badge abd-badge--cancelled";
      case "EXPIRED":
        return "abd-badge abd-badge--expired";
      default:
        return "abd-badge";
    }
  }

  function renderActionArea() {
    if (!detail) {
      actionArea.innerHTML = `<p class="abd-empty">예약 정보를 불러올 수 없습니다.</p>`;
      return;
    }

    let html = "";

    if (detail.bookingStatus === "HELD") {
      html = `
        <div class="abd-action-box">
          <div class="abd-action-title">HELD 예약</div>
          <p class="abd-action-text">
            현재 이 예약은 홀드 상태입니다. 이미 홀드 좌석은 잡혀 있으며,
            관리자 확정 시 held 좌석이 reserved 좌석으로 전환됩니다.
          </p>
        </div>
      `;
    } else if (detail.bookingStatus === "CONFIRMED") {
      html = `
        <div class="abd-action-box">
          <div class="abd-action-title">CONFIRMED 예약</div>
          <p class="abd-action-text">
            이미 확정된 예약입니다. 필요 시 관리자 취소만 가능합니다.
          </p>
        </div>
      `;
    } else if (detail.bookingStatus === "CANCELLED") {
      html = `
        <div class="abd-action-box">
          <div class="abd-action-title">CANCELLED 예약</div>
          <p class="abd-action-text">
            이미 취소된 예약입니다. 추가 작업은 불가능합니다.
          </p>
        </div>
      `;
    } else if (detail.bookingStatus === "EXPIRED") {
      html = `
        <div class="abd-action-box">
          <div class="abd-action-title">EXPIRED 예약</div>
          <p class="abd-action-text">
            만료된 예약입니다. 추가 작업은 불가능합니다.
          </p>
        </div>
      `;
    } else {
      html = `
        <div class="abd-action-box">
          <div class="abd-action-title">예약 상태</div>
          <p class="abd-action-text">${escapeHtml(detail.bookingStatus || "-")}</p>
        </div>
      `;
    }

    actionArea.innerHTML = html;
  }

  function renderSummary() {
    summaryArea.innerHTML = `
      <div class="abd-grid">
        <div class="abd-item">
          <span class="abd-label">예약번호</span>
          <strong class="abd-value">${escapeHtml(detail.bookingCode || "-")}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">예약상태</span>
          <strong class="${statusClass(detail.bookingStatus)}">${escapeHtml(detail.bookingStatus || "-")}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">여정유형</span>
          <strong class="abd-value">${escapeHtml(detail.tripType || "-")}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">총 결제금액</span>
          <strong class="abd-value">${formatNumber(detail.totalPrice)}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">성인</span>
          <strong class="abd-value">${detail.adultCount || 0}명</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">소아</span>
          <strong class="abd-value">${detail.childCount || 0}명</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">유아</span>
          <strong class="abd-value">${detail.infantCount || 0}명</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">홀드 만료시각</span>
          <strong class="abd-value">${formatDateTime(detail.holdExpiresAt)}</strong>
        </div>
      </div>
    `;
  }

  function renderBooker() {
    bookerArea.innerHTML = `
      <div class="abd-grid">
        <div class="abd-item">
          <span class="abd-label">예약자명</span>
          <strong class="abd-value">${escapeHtml(detail.bookerName || "-")}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">휴대폰</span>
          <strong class="abd-value">${escapeHtml(detail.bookerPhone || "-")}</strong>
        </div>
        <div class="abd-item">
          <span class="abd-label">이메일</span>
          <strong class="abd-value">${escapeHtml(detail.bookerEmail || "-")}</strong>
        </div>
      </div>
    `;
  }

  function segmentCard(title, segment) {
    if (!segment) return "";

    const depTimeText = segment.depTime ? String(segment.depTime).substring(11, 16) : "-";
    const arrTimeText = segment.arrTime ? String(segment.arrTime).substring(11, 16) : "-";

    return `
      <div class="abd-segment-card">
        <div class="abd-segment-top">
          <div class="abd-segment-badge">${escapeHtml(title)}</div>
          <div class="abd-segment-airline">
            ${escapeHtml(segment.airline || "-")} ${escapeHtml(segment.flightNo || "")}
          </div>
        </div>

        <div class="abd-segment-route">
          <div class="abd-time-box">
            <strong>${escapeHtml(depTimeText)}</strong>
            <span>${escapeHtml(segment.depAirportCode || "-")}</span>
          </div>

          <div class="abd-route-mid">
            <div class="abd-route-line"></div>
            <div class="abd-route-duration">${durationText(segment.durationMinutes)}</div>
          </div>

          <div class="abd-time-box">
            <strong>${escapeHtml(arrTimeText)}</strong>
            <span>${escapeHtml(segment.arrAirportCode || "-")}</span>
          </div>
        </div>

        <div class="abd-segment-meta">
          <span>${formatDateTime(segment.depTime)} 출발</span>
          <strong>${formatNumber(segment.totalPrice)}</strong>
        </div>
      </div>
    `;
  }

  function renderSegments() {
    const parts = [];
    if (detail.outboundSegment) {
      parts.push(segmentCard("가는 편", detail.outboundSegment));
    }
    if (detail.inboundSegment) {
      parts.push(segmentCard("오는 편", detail.inboundSegment));
    }

    segmentArea.innerHTML = parts.length ? parts.join("") : `<p class="abd-empty">항공편 정보가 없습니다.</p>`;
  }

  function renderPassengers() {
    const passengers = detail.passengers || [];

    if (!passengers.length) {
      passengerArea.innerHTML = `<p class="abd-empty">등록된 탑승객이 없습니다.</p>`;
      return;
    }

    passengerArea.innerHTML = `
      <div class="abd-passenger-list">
        ${passengers.map((p, idx) => `
          <div class="abd-passenger-card">
            <div class="abd-passenger-title">탑승객 ${idx + 1}</div>
            <div class="abd-grid">
              <div class="abd-item">
                <span class="abd-label">유형</span>
                <strong class="abd-value">${escapeHtml(p.passengerType || "-")}</strong>
              </div>
              <div class="abd-item">
                <span class="abd-label">성</span>
                <strong class="abd-value">${escapeHtml(p.lastName || "-")}</strong>
              </div>
              <div class="abd-item">
                <span class="abd-label">이름</span>
                <strong class="abd-value">${escapeHtml(p.firstName || "-")}</strong>
              </div>
              <div class="abd-item">
                <span class="abd-label">생년월일</span>
                <strong class="abd-value">${escapeHtml(p.birthDate || "-")}</strong>
              </div>
              <div class="abd-item">
                <span class="abd-label">성별</span>
                <strong class="abd-value">${escapeHtml(p.gender || "-")}</strong>
              </div>
            </div>
          </div>
        `).join("")}
      </div>
    `;
  }

  function applyActionButtons() {
    const status = detail?.bookingStatus;

    confirmBtn.hidden = status !== "HELD";
    cancelBtn.hidden = !(status === "HELD" || status === "CONFIRMED");
  }

  async function loadDetail() {
    const response = await fetch(`/admin/air-bookings/detail/${encodeURIComponent(bookingCode)}`);
    if (!response.ok) {
      throw new Error("예약 상세 조회에 실패했습니다.");
    }

    detail = await response.json();

    renderActionArea();
    renderSummary();
    renderBooker();
    renderSegments();
    renderPassengers();
    applyActionButtons();
  }

  async function doConfirm() {
    if (working) return;
    if (!detail || detail.bookingStatus !== "HELD") {
      alert("현재 상태에서는 관리자 확정이 불가능합니다.");
      return;
    }

    if (!confirm("이 예약을 관리자 확정 처리하시겠습니까?")) {
      return;
    }

    working = true;
    confirmBtn.disabled = true;
    confirmBtn.textContent = "확정 처리 중...";

    try {
      const response = await fetch(`/admin/air-bookings/${encodeURIComponent(bookingCode)}/confirm`, {
        method: "POST"
      });

      const text = await response.text();

      if (!response.ok) {
        throw new Error(text || "예약 확정에 실패했습니다.");
      }

      alert(text || "관리자 예약 확정 완료");
      await loadDetail();
    } catch (e) {
      alert(e.message || "예약 확정 처리 중 오류가 발생했습니다.");
    } finally {
      working = false;
      confirmBtn.disabled = false;
      confirmBtn.textContent = "예약 확정";
    }
  }

  async function doCancel() {
    if (working) return;
    if (!detail || !(detail.bookingStatus === "HELD" || detail.bookingStatus === "CONFIRMED")) {
      alert("현재 상태에서는 관리자 취소가 불가능합니다.");
      return;
    }

    if (!confirm("이 예약을 취소하시겠습니까?")) {
      return;
    }

    working = true;
    cancelBtn.disabled = true;
    cancelBtn.textContent = "취소 처리 중...";

    try {
      const response = await fetch(`/admin/air-bookings/${encodeURIComponent(bookingCode)}/cancel`, {
        method: "POST"
      });

      const text = await response.text();

      if (!response.ok) {
        throw new Error(text || "예약 취소에 실패했습니다.");
      }

      alert(text || "관리자 예약 취소 완료");
      await loadDetail();
    } catch (e) {
      alert(e.message || "예약 취소 처리 중 오류가 발생했습니다.");
    } finally {
      working = false;
      cancelBtn.disabled = false;
      cancelBtn.textContent = "예약 취소";
    }
  }

  function bindEvents() {
    confirmBtn.addEventListener("click", doConfirm);
    cancelBtn.addEventListener("click", doCancel);
  }

  async function init() {
    try {
      bindEvents();
      await loadDetail();
    } catch (e) {
      alert(e.message || "예약 상세 페이지 로딩 중 오류가 발생했습니다.");
    }
  }

  init();
})();