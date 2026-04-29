(() => {
  "use strict";

  const saveId = document.body.dataset.bookingId;
  const bid = document.body.dataset.bid; 

  const fakePayBtn = document.getElementById("apFakePayBtn");
  const backReserveBtn = document.getElementById("apBackReserveBtn");

  let paying = false;

  async function fakePayComplete() {
    if (paying) return;

    paying = true;
    fakePayBtn.disabled = true;
    fakePayBtn.textContent = "가상 결제 처리 중...";

    try {
      let targetUrl = `${KTX_API_BASE}/ktx/complete/${encodeURIComponent(saveId)}`;
      
      if (bid && bid !== 'null' && bid.trim() !== '') {
          targetUrl += `?bid=${encodeURIComponent(bid)}`;
      }

      const response = await fetch(targetUrl, {
        method: "POST"
      });

      if (!response.ok) {
        throw new Error("예약 확정에 실패했습니다.");
      }
      
      const resultData = await response.json(); 
      window.location.href = `/user/ktx-complete?bresno=${resultData.bresno}`;
      
    } catch (e) {
      alert(e.message || "가상 결제 처리 중 오류가 발생했습니다.");
      
      paying = false;
      fakePayBtn.disabled = false;
      fakePayBtn.textContent = "가상 결제 완료";
    }
  }

  function bindEvents() {
    if (fakePayBtn) {
      fakePayBtn.addEventListener("click", fakePayComplete);
    }

    if (backReserveBtn) {
      backReserveBtn.addEventListener("click", () => {
        window.history.back();
      });
    }
  }

  function init() {
    if (!saveId) {
        console.error("결제할 예약 번호가 없습니다.");
        return;
    }
    bindEvents();
  }

  init();
})();
const KTX_API_BASE = `${window.location.protocol}//${window.location.hostname}:14580`;

