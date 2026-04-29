(() => {
  "use strict";

  const tripType = document.body.dataset.tripType || "one_way";
  const adultCount = Number(document.body.dataset.adultCount || 1);
  const childCount = Number(document.body.dataset.childCount || 0);
  const infantCount = Number(document.body.dataset.infantCount || 0);

  const outboundStage = document.getElementById("olOutboundStage");
  const inboundStage = document.getElementById("olInboundStage");

  const outboundPicked = document.getElementById("olOutboundPicked");
  const inboundPicked = document.getElementById("olInboundPicked");

  const outboundPickedBody = document.getElementById("olOutboundPickedBody");
  const inboundPickedBody = document.getElementById("olInboundPickedBody");

  const changeOutboundBtn = document.getElementById("olChangeOutboundBtn");
  const changeInboundBtn = document.getElementById("olChangeInboundBtn");

  const stickySummary = document.getElementById("olStickySummary");
  const stickyOutboundMain = document.getElementById("olStickyOutboundMain");
  const stickyInboundMain = document.getElementById("olStickyInboundMain");
  const stickyTotalFare = document.getElementById("olStickyTotalFare");
  const bookBtn = document.getElementById("olBookBtn");

  const selectButtons = Array.from(document.querySelectorAll(".js-flight-select"));

  const state = {
    outbound: null,
    inbound: null,
    bookingInProgress: false
  };

  if (!outboundStage || !stickySummary || !stickyOutboundMain || !stickyTotalFare || !bookBtn) {
    return;
  }

  function parseFlight(btn) {
    return {
      direction: btn.dataset.direction,
      flightId: Number(btn.dataset.flightId),
      airline: btn.dataset.airline,
      flightNo: btn.dataset.flightNo,
      depCode: btn.dataset.depCode,
      arrCode: btn.dataset.arrCode,
      depTime: btn.dataset.depTime,
      arrTime: btn.dataset.arrTime,
      duration: btn.dataset.duration,
      totalFare: Number(btn.dataset.totalFare || 0),
      totalFareText: btn.dataset.totalFareText || "0원"
    };
  }

  function formatNumber(value) {
    return Number(value || 0).toLocaleString("ko-KR") + "원";
  }

  function buildPickedHtml(flight) {
    return `
      <div class="ol-picked-route-line">
        <div class="ol-picked-airline">${flight.airline}</div>
        <div class="ol-picked-flightno">${flight.flightNo}</div>
      </div>

      <div class="ol-picked-time-line">
        <div class="ol-picked-time-box">
          <strong>${flight.depTime}</strong>
          <span>${flight.depCode}</span>
        </div>

        <div class="ol-picked-duration">${flight.duration}</div>

        <div class="ol-picked-time-box">
          <strong>${flight.arrTime}</strong>
          <span>${flight.arrCode}</span>
        </div>
      </div>

      <div class="ol-picked-fare">총 운임 ${flight.totalFareText}</div>
    `;
  }

  function buildStickyMainText(flight) {
    return `${flight.airline} ${flight.flightNo} · ${flight.depCode} ${flight.depTime} → ${flight.arrCode} ${flight.arrTime}`;
  }

  function markSelected(direction, selectedButton) {
    selectButtons
      .filter(btn => btn.dataset.direction === direction)
      .forEach(btn => {
        btn.classList.remove("is-selected");
        const card = btn.closest(".ol-card");
        if (card) {
          card.classList.remove("is-selected");
        }
      });

    if (selectedButton) {
      selectedButton.classList.add("is-selected");
      const card = selectedButton.closest(".ol-card");
      if (card) {
        card.classList.add("is-selected");
      }
    }
  }

  function clearSelection(direction) {
    selectButtons
      .filter(btn => btn.dataset.direction === direction)
      .forEach(btn => {
        btn.classList.remove("is-selected");
        const card = btn.closest(".ol-card");
        if (card) {
          card.classList.remove("is-selected");
        }
      });
  }

  function updateStickySummary() {
    const hasOutbound = !!state.outbound;
    const hasInbound = !!state.inbound;

    if (!hasOutbound && !hasInbound) {
      stickySummary.hidden = true;
      stickyOutboundMain.textContent = "선택 전";
      if (stickyInboundMain) stickyInboundMain.textContent = "선택 전";
      stickyTotalFare.textContent = "0원";
      bookBtn.hidden = true;
      return;
    }

    stickySummary.hidden = false;

    stickyOutboundMain.textContent = hasOutbound ? buildStickyMainText(state.outbound) : "선택 전";

    if (stickyInboundMain) {
      stickyInboundMain.textContent = hasInbound ? buildStickyMainText(state.inbound) : "선택 전";
    }

    const total =
      (state.outbound ? state.outbound.totalFare : 0) +
      (state.inbound ? state.inbound.totalFare : 0);

    stickyTotalFare.textContent = formatNumber(total);

    if (tripType === "one_way") {
      bookBtn.hidden = !hasOutbound;
    } else {
      bookBtn.hidden = !(hasOutbound && hasInbound);
    }
  }

  function selectOutbound(button) {
    state.outbound = parseFlight(button);
    markSelected("outbound", button);

    if (outboundPicked && outboundPickedBody) {
      outboundPickedBody.innerHTML = buildPickedHtml(state.outbound);
      outboundPicked.hidden = false;
    }

    outboundStage.hidden = true;

    if (tripType === "round_trip" && inboundStage) {
      inboundStage.hidden = false;
      inboundStage.scrollIntoView({ behavior: "smooth", block: "start" });
    }

    updateStickySummary();
  }

  function selectInbound(button) {
    state.inbound = parseFlight(button);
    markSelected("inbound", button);

    if (inboundPicked && inboundPickedBody) {
      inboundPickedBody.innerHTML = buildPickedHtml(state.inbound);
      inboundPicked.hidden = false;
    }

    if (inboundStage) {
      inboundStage.hidden = true;
    }

    updateStickySummary();
  }

  function resetOutbound() {
    state.outbound = null;
    state.inbound = null;

    clearSelection("outbound");
    clearSelection("inbound");

    if (outboundPicked) outboundPicked.hidden = true;
    if (inboundPicked) inboundPicked.hidden = true;

    if (outboundPickedBody) outboundPickedBody.innerHTML = "";
    if (inboundPickedBody) inboundPickedBody.innerHTML = "";

    outboundStage.hidden = false;

    if (inboundStage) inboundStage.hidden = true;

    updateStickySummary();
    outboundStage.scrollIntoView({ behavior: "smooth", block: "start" });
  }

  function resetInbound() {
    state.inbound = null;

    clearSelection("inbound");

    if (inboundPicked) inboundPicked.hidden = true;
    if (inboundPickedBody) inboundPickedBody.innerHTML = "";

    if (inboundStage) {
      inboundStage.hidden = false;
      inboundStage.scrollIntoView({ behavior: "smooth", block: "start" });
    }

    updateStickySummary();
  }

  function bindSelections() {
    selectButtons.forEach(button => {
      button.addEventListener("click", () => {
        if (button.disabled) {
          return;
        }

        const direction = button.dataset.direction;

        if (direction === "outbound") {
          selectOutbound(button);
          return;
        }

        if (direction === "inbound") {
          selectInbound(button);
        }
      });
    });
  }

  function bindChangeButtons() {
    if (changeOutboundBtn) {
      changeOutboundBtn.addEventListener("click", resetOutbound);
    }

    if (changeInboundBtn) {
      changeInboundBtn.addEventListener("click", resetInbound);
    }
  }

  async function holdBooking() {
    if (state.bookingInProgress) {
      return;
    }

    if (tripType === "one_way" && !state.outbound) {
      return;
    }

    if (tripType === "round_trip" && (!state.outbound || !state.inbound)) {
      return;
    }

    state.bookingInProgress = true;
    bookBtn.disabled = true;
    bookBtn.textContent = "홀드 처리 중...";

    try {
      const payload = {
        tripType: tripType === "round_trip" ? "ROUND_TRIP" : "ONE_WAY",
        outboundFlightId: state.outbound ? state.outbound.flightId : null,
        inboundFlightId: state.inbound ? state.inbound.flightId : null,
        adultCount: adultCount,
        childCount: childCount,
        infantCount: infantCount
      };

      const response = await fetch("/user/air-bookings/hold", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
      });

      if (!response.ok) {
        const text = await response.text();
        throw new Error(text || "임시 홀드에 실패했습니다.");
      }

      const result = await response.json();
      window.location.href = `/user/air/reserve?bookingCode=${encodeURIComponent(result.bookingCode)}`;
    } catch (error) {
      alert(error.message || "홀드 처리 중 오류가 발생했습니다.");
    } finally {
      state.bookingInProgress = false;
      bookBtn.disabled = false;
      bookBtn.textContent = "예약 진행";
    }
  }

  function bindBookButton() {
    bookBtn.addEventListener("click", holdBooking);
  }

  function init() {
    if (tripType === "round_trip") {
      if (inboundStage) inboundStage.hidden = true;
      if (inboundPicked) inboundPicked.hidden = true;
    }

    if (outboundPicked) outboundPicked.hidden = true;

    updateStickySummary();
    bindSelections();
    bindChangeButtons();
    bindBookButton();
  }

  init();
})();