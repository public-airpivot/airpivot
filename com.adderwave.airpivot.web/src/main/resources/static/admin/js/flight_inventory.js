(() => {
  "use strict";

  const dateInput = document.getElementById("fiDate");
  const depInput = document.getElementById("fiDep");
  const arrInput = document.getElementById("fiArr");
  const airlineInput = document.getElementById("fiAirline");

  const searchBtn = document.getElementById("fiSearchBtn");
  const initBtn = document.getElementById("fiInitBtn");
  const bulkApplyBtn = document.getElementById("fiBulkApplyBtn");

  const bulkSeatsInput = document.getElementById("fiBulkSeats");
  const bulkStopSaleSelect = document.getElementById("fiBulkStopSale");

  const tableBody = document.getElementById("fiTableBody");

  function todayString() {
    const now = new Date();
    const yyyy = now.getFullYear();
    const mm = String(now.getMonth() + 1).padStart(2, "0");
    const dd = String(now.getDate()).padStart(2, "0");
    return `${yyyy}-${mm}-${dd}`;
  }

  function formatTime(value) {
    if (!value) return "";
    return String(value).substring(11, 16);
  }

  function currentFilterPayload() {
    return {
      date: dateInput.value,
      departure: depInput.value.trim(),
      arrival: arrInput.value.trim(),
      airline: airlineInput.value.trim()
    };
  }

  function createEmptyRow(text) {
    tableBody.innerHTML = `
      <tr>
        <td colspan="14" class="fi-empty">${text}</td>
      </tr>
    `;
  }

  async function fetchList() {
    const payload = currentFilterPayload();
    if (!payload.date) {
      alert("출발일을 선택해주세요.");
      return [];
    }

    const params = new URLSearchParams();
    params.set("date", payload.date);
    if (payload.departure) params.set("departure", payload.departure);
    if (payload.arrival) params.set("arrival", payload.arrival);
    if (payload.airline) params.set("airline", payload.airline);

    const response = await fetch(`/admin/flight/inventory/list?${params.toString()}`);
    if (!response.ok) {
      throw new Error("목록 조회에 실패했습니다.");
    }

    return response.json();
  }

  async function initializeMissing() {
    const payload = currentFilterPayload();
    if (!payload.date) {
      alert("출발일을 선택해주세요.");
      return;
    }

    const response = await fetch("/admin/flight/inventory/initialize", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(payload)
    });

    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || "자동 생성 실패");
    }

    return response.json();
  }

  async function bulkApply() {
    const payload = currentFilterPayload();
    if (!payload.date) {
      alert("출발일을 선택해주세요.");
      return;
    }

    const totalSeatsRaw = bulkSeatsInput.value.trim();
    const stopSale = bulkStopSaleSelect.value;

    if (!totalSeatsRaw && !stopSale) {
      alert("일괄 수정할 값을 입력해주세요.");
      return;
    }

    const requestBody = {
      ...payload,
      totalSeats: totalSeatsRaw ? Number(totalSeatsRaw) : null,
      stopSale: stopSale
    };

    const response = await fetch("/admin/flight/inventory/bulk", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(requestBody)
    });

    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || "일괄 수정 실패");
    }

    return response.json();
  }

  function renderRows(rows) {
    if (!rows || rows.length === 0) {
      createEmptyRow("조회 결과가 없습니다.");
      return;
    }

    tableBody.innerHTML = rows.map(row => `
      <tr data-flight-id="${row.flightId}">
        <td>${row.flightId}</td>
        <td>${row.airline ?? ""}</td>
        <td>${row.flightNo ?? ""}</td>
        <td>${row.flightDate ?? ""}</td>
        <td>${formatTime(row.depTime)}</td>
        <td>${row.depAirportCode ?? ""}</td>
        <td>${row.arrAirportCode ?? ""}</td>
        <td>
          <input type="number" class="fi-seat-input" min="0" value="${row.totalSeats}" />
        </td>
        <td>${row.reservedSeats}</td>
        <td>${row.heldSeats}</td>
        <td>${row.availableSeats}</td>
        <td>${row.bookingStatus}</td>
        <td>
          <select class="fi-stop-select">
            <option value="N" ${row.stopSale === "N" ? "selected" : ""}>판매중</option>
            <option value="Y" ${row.stopSale === "Y" ? "selected" : ""}>판매중지</option>
          </select>
        </td>
        <td>
          <button type="button" class="fi-btn fi-btn--save">저장</button>
        </td>
      </tr>
    `).join("");

    bindSaveButtons();
  }

  async function saveRow(tr) {
    const flightId = tr.dataset.flightId;
    const totalSeats = tr.querySelector(".fi-seat-input").value;
    const stopSale = tr.querySelector(".fi-stop-select").value;

    const response = await fetch(`/admin/flight/inventory/${flightId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        totalSeats: Number(totalSeats),
        stopSale: stopSale
      })
    });

    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || "저장 실패");
    }

    alert("저장되었습니다.");
    await loadList();
  }

  function bindSaveButtons() {
    document.querySelectorAll(".fi-btn--save").forEach(btn => {
      btn.addEventListener("click", async function () {
        const tr = this.closest("tr");
        try {
          await saveRow(tr);
        } catch (e) {
          alert(e.message || "저장 중 오류가 발생했습니다.");
        }
      });
    });
  }

  async function loadList() {
    try {
      createEmptyRow("조회 중...");
      const rows = await fetchList();
      renderRows(rows);
    } catch (e) {
      createEmptyRow("조회 실패");
      alert(e.message || "조회 중 오류가 발생했습니다.");
    }
  }

  function init() {
    dateInput.value = todayString();

    searchBtn.addEventListener("click", loadList);

    initBtn.addEventListener("click", async () => {
      try {
        const result = await initializeMissing();
        alert(`${result.message}\n대상: ${result.targetCount}건 / 생성: ${result.createdCount}건`);
        await loadList();
      } catch (e) {
        alert(e.message || "자동 생성 중 오류가 발생했습니다.");
      }
    });

    bulkApplyBtn.addEventListener("click", async () => {
      try {
        const result = await bulkApply();
        alert(`${result.message}\n대상: ${result.targetCount}건 / 생성: ${result.createdCount}건 / 수정: ${result.updatedCount}건`);
        await loadList();
      } catch (e) {
        alert(e.message || "일괄 수정 중 오류가 발생했습니다.");
      }
    });
  }

  init();
})();