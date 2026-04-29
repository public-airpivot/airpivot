(() => {
  "use strict";

  const bookingCodeInput = document.getElementById("ablBookingCode");
  const memberIdInput = document.getElementById("ablMemberId");
  const statusInput = document.getElementById("ablStatus");
  const fromDateInput = document.getElementById("ablFromDate");
  const toDateInput = document.getElementById("ablToDate");
  const limitInput = document.getElementById("ablLimit");
  const searchBtn = document.getElementById("ablSearchBtn");
  const tableBody = document.getElementById("ablTableBody");

  function formatDateTime(value) {
    if (!value) return "-";
    return String(value).replace("T", " ").substring(0, 16);
  }

  function formatMoney(value) {
    return Number(value || 0).toLocaleString("ko-KR") + "원";
  }

  function createEmptyRow(text) {
    tableBody.innerHTML = `
      <tr>
        <td colspan="11" class="abl-empty">${text}</td>
      </tr>
    `;
  }

  async function fetchList() {
    const params = new URLSearchParams();

    if (bookingCodeInput.value.trim()) params.set("bookingCode", bookingCodeInput.value.trim());
    if (memberIdInput.value.trim()) params.set("memberId", memberIdInput.value.trim());
    if (statusInput.value) params.set("bookingStatus", statusInput.value);
    if (fromDateInput.value) params.set("fromDate", fromDateInput.value);
    if (toDateInput.value) params.set("toDate", toDateInput.value);
    params.set("limit", limitInput.value);

    const response = await fetch(`/admin/air-bookings/list?${params.toString()}`);
    if (!response.ok) {
      throw new Error("예약 목록 조회에 실패했습니다.");
    }

    return response.json();
  }

  function statusBadge(status) {
    const map = {
      HELD: "abl-badge abl-badge--held",
      CONFIRMED: "abl-badge abl-badge--confirmed",
      CANCELLED: "abl-badge abl-badge--cancelled",
      EXPIRED: "abl-badge abl-badge--expired"
    };

    const cls = map[status] || "abl-badge";
    return `<span class="${cls}">${status || "-"}</span>`;
  }

  function passengerSummary(row) {
    return `성인 ${row.adultCount} / 소아 ${row.childCount} / 유아 ${row.infantCount}`;
  }

  function renderRows(rows) {
    if (!rows || rows.length === 0) {
      createEmptyRow("조회 결과가 없습니다.");
      return;
    }

    tableBody.innerHTML = rows.map(row => `
      <tr>
        <td class="abl-code">${row.bookingCode}</td>
        <td>${row.memberId || "-"}</td>
        <td>${statusBadge(row.bookingStatus)}</td>
        <td>${row.depAirportCode || "-"} → ${row.arrAirportCode || "-"}</td>
        <td>${formatDateTime(row.departTime)}</td>
        <td>${formatDateTime(row.returnTime)}</td>
        <td>${row.tripType || "-"}</td>
        <td>${passengerSummary(row)}</td>
        <td class="abl-money">${formatMoney(row.totalPrice)}</td>
        <td>${formatDateTime(row.createdAt)}</td>
        <td>
          <a class="abl-detail-link" href="/admin/air-bookings/${encodeURIComponent(row.bookingCode)}">상세</a>
        </td>
      </tr>
    `).join("");
  }

  async function loadList() {
    try {
      createEmptyRow("조회 중...");
      const rows = await fetchList();
      renderRows(rows);
    } catch (e) {
      createEmptyRow("조회 실패");
      alert(e.message || "예약 목록 조회 중 오류가 발생했습니다.");
    }
  }

  function init() {
    searchBtn.addEventListener("click", loadList);
  }

  init();
})();