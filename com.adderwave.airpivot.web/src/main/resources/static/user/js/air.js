(() => {
  "use strict";

  const state = {
    tripType: "one_way",
    departure: null,
    arrival: null,
    arrivalGroups: [],
    activeArrivalRegionCode: null
  };

  const departureTrigger = document.getElementById("oaDepartureTrigger");
  const arrivalTrigger = document.getElementById("oaArrivalTrigger");

  const departDateInput = document.getElementById("oaDepartDateInput");
  const returnDateInput = document.getElementById("oaReturnDateInput");
  const returnField = document.getElementById("oaReturnField");
  const dateGrid = document.getElementById("oaDateGrid");

  const adultInput = document.getElementById("oaAdultCnt");
  const childInput = document.getElementById("oaChildCnt");
  const infantInput = document.getElementById("oaInfantCnt");

  const searchBtn = document.getElementById("oaSearchBtn");
  const roundTripBtn = document.getElementById("oaRoundTripBtn");
  const oneWayBtn = document.getElementById("oaOneWayBtn");

  const departureModal = document.getElementById("oaDepartureModal");
  const arrivalModal = document.getElementById("oaArrivalModal");

  const departureGroupsEl = document.getElementById("oaDepartureGroups");
  const arrivalRegionTabsEl = document.getElementById("oaArrivalRegionTabs");
  const arrivalRegionTitleEl = document.getElementById("oaArrivalRegionTitle");
  const arrivalAirportListEl = document.getElementById("oaArrivalAirportList");

  const modals = [departureModal, arrivalModal].filter(Boolean);

  if (
    !departureTrigger ||
    !arrivalTrigger ||
    !departDateInput ||
    !searchBtn ||
    !roundTripBtn ||
    !oneWayBtn
  ) {
    return;
  }

  function todayString() {
    const now = new Date();
    const yyyy = now.getFullYear();
    const mm = String(now.getMonth() + 1).padStart(2, "0");
    const dd = String(now.getDate()).padStart(2, "0");
    return `${yyyy}-${mm}-${dd}`;
  }

  function setDefaultDates() {
    const today = todayString();
    departDateInput.value = today;
    departDateInput.min = today;

    if (returnDateInput) {
      returnDateInput.min = today;
    }
  }

  function syncReturnMinDate() {
    if (!returnDateInput) return;

    const minDate = departDateInput.value || todayString();
    returnDateInput.min = minDate;

    if (returnDateInput.value && returnDateInput.value < minDate) {
      returnDateInput.value = "";
    }
  }

  function updateTripTypeUI() {
    const isRoundTrip = state.tripType === "round_trip";

    roundTripBtn.classList.toggle("is-active", isRoundTrip);
    oneWayBtn.classList.toggle("is-active", !isRoundTrip);

    if (returnField) {
      returnField.hidden = !isRoundTrip;
    }

    if (dateGrid) {
      dateGrid.classList.toggle("is-one-way", !isRoundTrip);
    }

    if (!isRoundTrip && returnDateInput) {
      returnDateInput.value = "";
    }
  }

  function closeAllModals() {
    modals.forEach(modal => {
      modal.hidden = true;
    });
    document.body.classList.remove("oa-modal-open");
  }

  function openModal(targetModal) {
    modals.forEach(modal => {
      modal.hidden = modal !== targetModal;
    });

    if (targetModal) {
      targetModal.hidden = false;
      document.body.classList.add("oa-modal-open");
    } else {
      document.body.classList.remove("oa-modal-open");
    }
  }

  async function fetchJson(url) {
    const response = await fetch(url, { method: "GET" });
    if (!response.ok) {
      throw new Error("데이터를 불러오지 못했습니다.");
    }
    return response.json();
  }

  function createEmptyBox(text) {
    const div = document.createElement("div");
    div.className = "oa-empty-box";
    div.textContent = text;
    return div;
  }

  function createEmptyListItem(text) {
    const li = document.createElement("li");
    li.className = "oa-empty-list";
    li.textContent = text;
    return li;
  }

  function renderDepartureGroups(groups) {
    departureGroupsEl.innerHTML = "";

    if (!Array.isArray(groups) || groups.length === 0) {
      departureGroupsEl.appendChild(createEmptyBox("선택 가능한 출발지가 없습니다."));
      return;
    }

    groups.forEach(group => {
      const section = document.createElement("section");
      section.className = "oa-group-section";

      const title = document.createElement("h4");
      title.className = "oa-group-title";
      title.textContent = group.regionName;

      const chips = document.createElement("div");
      chips.className = "oa-chip-wrap";

      (group.airports || []).forEach(airport => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "oa-chip";
        btn.textContent = `${airport.name} (${airport.code})`;

        btn.addEventListener("click", async () => {
          state.departure = airport;
          state.arrival = null;
          state.arrivalGroups = [];
          state.activeArrivalRegionCode = null;

          departureTrigger.textContent = `${airport.name} (${airport.code})`;
          arrivalTrigger.textContent = "도착지를 선택하세요";
          arrivalTrigger.disabled = false;

          closeAllModals();

          try {
            await loadArrivalGroups(airport.code);
          } catch (error) {
            console.error(error);
            alert("도착지 목록을 불러오지 못했습니다.");
          }
        });

        chips.appendChild(btn);
      });

      section.appendChild(title);
      section.appendChild(chips);
      departureGroupsEl.appendChild(section);
    });
  }

  function renderArrivalRegionTabs() {
    arrivalRegionTabsEl.innerHTML = "";

    if (!Array.isArray(state.arrivalGroups) || state.arrivalGroups.length === 0) {
      return;
    }

    state.arrivalGroups.forEach(group => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "oa-region-tab";
      btn.textContent = group.regionName;

      if (group.regionCode === state.activeArrivalRegionCode) {
        btn.classList.add("is-active");
      }

      btn.addEventListener("click", () => {
        state.activeArrivalRegionCode = group.regionCode;
        renderArrivalRegionTabs();
        renderArrivalAirportList();
      });

      arrivalRegionTabsEl.appendChild(btn);
    });
  }

  function renderArrivalAirportList() {
    arrivalAirportListEl.innerHTML = "";

    const currentGroup = state.arrivalGroups.find(
      group => group.regionCode === state.activeArrivalRegionCode
    );

    if (!currentGroup) {
      arrivalRegionTitleEl.textContent = "도착지";
      arrivalAirportListEl.appendChild(createEmptyListItem("선택 가능한 도착지가 없습니다."));
      return;
    }

    arrivalRegionTitleEl.textContent = currentGroup.regionName;

    if (!Array.isArray(currentGroup.airports) || currentGroup.airports.length === 0) {
      arrivalAirportListEl.appendChild(createEmptyListItem("선택 가능한 도착지가 없습니다."));
      return;
    }

    currentGroup.airports.forEach(airport => {
      const li = document.createElement("li");
      li.className = "oa-airport-item";

      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "oa-airport-btn";
      btn.innerHTML = `
        <span class="oa-airport-name">${airport.name}</span>
        <span class="oa-airport-code">${airport.code}</span>
      `;

      btn.addEventListener("click", () => {
        state.arrival = airport;
        arrivalTrigger.textContent = `${airport.name} (${airport.code})`;
        closeAllModals();
      });

      li.appendChild(btn);
      arrivalAirportListEl.appendChild(li);
    });
  }

  async function loadDepartureGroups() {
    const groups = await fetchJson("/user/flight-airports/departures/grouped");
    renderDepartureGroups(groups);
  }

  async function loadArrivalGroups(depCode) {
    const groups = await fetchJson(
      `/user/flight-airports/arrivals/grouped?dep=${encodeURIComponent(depCode)}`
    );

    state.arrivalGroups = Array.isArray(groups) ? groups : [];
    state.activeArrivalRegionCode =
      state.arrivalGroups.length > 0 ? state.arrivalGroups[0].regionCode : null;
  }

  function bindModalClose() {
    document.querySelectorAll("[data-oa-close]").forEach(btn => {
      btn.addEventListener("click", closeAllModals);
    });

    modals.forEach(modal => {
      modal.addEventListener("click", e => {
        if (e.target === modal) {
          closeAllModals();
        }
      });
    });

    document.addEventListener("keydown", e => {
      if (e.key === "Escape") {
        closeAllModals();
      }
    });
  }

  function bindOpenButtons() {
    departureTrigger.addEventListener("click", () => {
      openModal(departureModal);
    });

    arrivalTrigger.addEventListener("click", () => {
      if (arrivalTrigger.disabled) {
        alert("먼저 출발지를 선택해주세요.");
        return;
      }

      if (!state.arrivalGroups.length) {
        alert("선택 가능한 도착지가 없습니다.");
        return;
      }

      renderArrivalRegionTabs();
      renderArrivalAirportList();
      openModal(arrivalModal);
    });
  }

  function bindTripTabs() {
    roundTripBtn.addEventListener("click", () => {
      state.tripType = "round_trip";
      updateTripTypeUI();
    });

    oneWayBtn.addEventListener("click", () => {
      state.tripType = "one_way";
      updateTripTypeUI();
    });
  }

  function bindDateSync() {
    departDateInput.addEventListener("change", syncReturnMinDate);
  }

  function bindSearch() {
    searchBtn.addEventListener("click", () => {
      if (!state.departure) {
        alert("출발지를 선택해주세요.");
        return;
      }

      if (!state.arrival) {
        alert("도착지를 선택해주세요.");
        return;
      }

      if (!departDateInput.value) {
        alert("가는 날을 선택해주세요.");
        return;
      }

      if (state.tripType === "round_trip" && (!returnDateInput || !returnDateInput.value)) {
        alert("오는 날을 선택해주세요.");
        return;
      }

      if (state.tripType === "round_trip" && returnDateInput.value < departDateInput.value) {
        alert("오는 날은 가는 날보다 빠를 수 없습니다.");
        return;
      }

      if (state.departure.code === state.arrival.code) {
        alert("출발지와 도착지는 같을 수 없습니다.");
        return;
      }

      const adult = adultInput.value || "1";
      const child = childInput.value || "0";
      const infant = infantInput.value || "0";

      let url =
        `/user/results?tripType=${encodeURIComponent(state.tripType)}` +
        `&departure=${encodeURIComponent(state.departure.code)}` +
        `&arrival=${encodeURIComponent(state.arrival.code)}` +
        `&departDate=${encodeURIComponent(departDateInput.value)}` +
        `&adult=${encodeURIComponent(adult)}` +
        `&child=${encodeURIComponent(child)}` +
        `&infant=${encodeURIComponent(infant)}`;

      if (state.tripType === "round_trip" && returnDateInput && returnDateInput.value) {
        url += `&returnDate=${encodeURIComponent(returnDateInput.value)}`;
      }

      window.location.href = url;
    });
  }

  async function init() {
    closeAllModals();
    setDefaultDates();
    updateTripTypeUI();
    syncReturnMinDate();

    bindModalClose();
    bindOpenButtons();
    bindTripTabs();
    bindDateSync();
    bindSearch();

    try {
      await loadDepartureGroups();
    } catch (error) {
      console.error(error);
      alert("출발지 목록을 불러오지 못했습니다.");
    }
  }

  init();
})();