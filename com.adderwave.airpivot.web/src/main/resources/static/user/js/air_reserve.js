(() => {
  "use strict";

  const bookingCode = document.body.dataset.bookingCode;
  const sessionMemberId = document.body.dataset.sessionMemberId || "";
  const sessionBookerName = document.body.dataset.sessionBookerName || "";
  const sessionBookerPhone = document.body.dataset.sessionBookerPhone || "";
  const sessionBookerEmail = document.body.dataset.sessionBookerEmail || "";

  const summaryContent = document.getElementById("arSummaryContent");
  const passengerContainer = document.getElementById("arPassengerContainer");
  const totalPriceEl = document.getElementById("arTotalPrice");

  const bookerNameEl = document.getElementById("arBookerName");
  const bookerPhoneEl = document.getElementById("arBookerPhone");
  const bookerEmailEl = document.getElementById("arBookerEmail");

  const saveBtn = document.getElementById("arSaveBtn");
  const goPaymentBtn = document.getElementById("arGoPaymentBtn");

  let bookingDetail = null;

  function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR") + "원";
  }

  function formatDateTime(value) {
    if (!value) return "";
    return String(value).replace("T", " ").substring(0, 16);
  }

  function segmentHtml(title, segment) {
    if (!segment) return "";

    const durationText = segment.durationMinutes > 0
      ? `${Math.floor(segment.durationMinutes / 60)}시간 ${segment.durationMinutes % 60}분`
      : "소요시간 미확인";

    return `
      <div class="ar-segment-box">
        <div class="ar-segment-head">${title}</div>
        <div class="ar-segment-airline">${segment.airline}${segment.flightNo ? " " + segment.flightNo : ""}</div>
        <div class="ar-segment-route">${segment.depAirportCode} ${formatDateTime(segment.depTime)} → ${segment.arrAirportCode} ${formatDateTime(segment.arrTime)}</div>
        <div class="ar-segment-meta">
          <span>${durationText}</span>
          <span>${formatNumber(segment.totalPrice)}</span>
        </div>
      </div>
    `;
  }

  function buildSummary(detail) {
    return `
      <div class="ar-summary-top">
        <div><strong>예약코드</strong> ${detail.bookingCode}</div>
        <div><strong>상태</strong> ${detail.bookingStatus}</div>
        <div><strong>홀드 만료</strong> ${detail.holdExpiresAt ? formatDateTime(detail.holdExpiresAt) : "-"}</div>
      </div>

      <div class="ar-summary-counts">
        <span>성인 ${detail.adultCount}</span>
        <span>소아 ${detail.childCount}</span>
        <span>유아 ${detail.infantCount}</span>
      </div>

      ${segmentHtml("가는 편", detail.outboundSegment)}
      ${segmentHtml("오는 편", detail.inboundSegment)}
    `;
  }

  function passengerTypeList(detail) {
    const list = [];

    for (let i = 0; i < detail.adultCount; i++) list.push("ADULT");
    for (let i = 0; i < detail.childCount; i++) list.push("CHILD");
    for (let i = 0; i < detail.infantCount; i++) list.push("INFANT");

    return list;
  }

  function buildPassengerForms(detail) {
    const existing = detail.passengers || [];
    const types = passengerTypeList(detail);

    passengerContainer.innerHTML = types.map((type, index) => {
      const item = existing[index] || {};
      return `
        <div class="ar-passenger-box" data-index="${index}" data-type="${type}">
          <div class="ar-passenger-head">${index + 1}. ${type}</div>

          <div class="ar-form-grid">
            <div class="ar-field">
              <label>영문 성</label>
              <input type="text" class="ar-last-name" value="${item.lastName || ""}" />
            </div>

            <div class="ar-field">
              <label>영문 이름</label>
              <input type="text" class="ar-first-name" value="${item.firstName || ""}" />
            </div>

            <div class="ar-field">
              <label>생년월일</label>
              <input type="date" class="ar-birth-date" value="${item.birthDate || ""}" />
            </div>

            <div class="ar-field">
              <label>성별</label>
              <select class="ar-gender">
                <option value="">선택</option>
                <option value="M" ${item.gender === "M" ? "selected" : ""}>남성</option>
                <option value="F" ${item.gender === "F" ? "selected" : ""}>여성</option>
              </select>
            </div>
          </div>
        </div>
      `;
    }).join("");
  }

  function collectPassengers() {
    return Array.from(document.querySelectorAll(".ar-passenger-box")).map(box => {
      return {
        passengerType: box.dataset.type,
        lastName: box.querySelector(".ar-last-name").value.trim(),
        firstName: box.querySelector(".ar-first-name").value.trim(),
        birthDate: box.querySelector(".ar-birth-date").value || null,
        gender: box.querySelector(".ar-gender").value || null
      };
    });
  }

  function validateReserveInfo(payload) {
    if (!payload.bookerName) {
      alert("예약자 이름을 입력해주세요.");
      return false;
    }
    if (!payload.bookerPhone) {
      alert("예약자 휴대폰을 입력해주세요.");
      return false;
    }
    if (!payload.bookerEmail) {
      alert("예약자 이메일을 입력해주세요.");
      return false;
    }

    for (const passenger of payload.passengers) {
      if (!passenger.lastName) {
        alert("탑승객 영문 성을 입력해주세요.");
        return false;
      }
      if (!passenger.firstName) {
        alert("탑승객 영문 이름을 입력해주세요.");
        return false;
      }
    }

    return true;
  }

  function applySessionBookerInfo(detail) {
    bookerNameEl.value = detail.bookerName || sessionBookerName || "";
    bookerPhoneEl.value = detail.bookerPhone || sessionBookerPhone || "";
    bookerEmailEl.value = detail.bookerEmail || sessionBookerEmail || "";
  }

  async function loadDetail() {
    const response = await fetch(`/user/air-bookings/${encodeURIComponent(bookingCode)}`);
    if (!response.ok) {
      throw new Error("예약 상세 조회에 실패했습니다.");
    }

    bookingDetail = await response.json();

    summaryContent.innerHTML = buildSummary(bookingDetail);
    buildPassengerForms(bookingDetail);

    applySessionBookerInfo(bookingDetail);

    totalPriceEl.textContent = formatNumber(bookingDetail.totalPrice);
  }

  async function saveReserveInfo() {
    const payload = {
      bookerName: bookerNameEl.value.trim(),
      bookerPhone: bookerPhoneEl.value.trim(),
      bookerEmail: bookerEmailEl.value.trim(),
      passengers: collectPassengers()
    };

    if (!validateReserveInfo(payload)) {
      return false;
    }

    const response = await fetch(`/user/air-bookings/${encodeURIComponent(bookingCode)}/reserve-info`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(payload)
    });

    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || "예약 정보 저장에 실패했습니다.");
    }

    alert("예약 정보가 저장되었습니다.");
    return true;
  }

  async function goPaymentPage() {
    const saved = await saveReserveInfo();
    if (!saved) {
      return;
    }

    window.location.href = `/user/air/payment?bookingCode=${encodeURIComponent(bookingCode)}`;
  }

  async function init() {
    try {
      await loadDetail();
    } catch (e) {
      summaryContent.innerHTML = "예약 정보를 불러오지 못했습니다.";
      alert(e.message || "예약 정보 조회 중 오류가 발생했습니다.");
    }

    saveBtn.addEventListener("click", async () => {
      try {
        await saveReserveInfo();
      } catch (e) {
        alert(e.message || "예약 정보 저장 중 오류가 발생했습니다.");
      }
    });

    goPaymentBtn.addEventListener("click", async () => {
      try {
        await goPaymentPage();
      } catch (e) {
        alert(e.message || "결제 페이지 이동 중 오류가 발생했습니다.");
      }
    });
  }

  init();
})();