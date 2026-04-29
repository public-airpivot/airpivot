(() => {
  var payList = document.getElementById("rsvvPayList");
  var payRow = payList ? payList.closest(".rsvv-pay-row--pay") : null;

  if (payList && payRow) {
    var addBtn = payRow.querySelector(".rsvv-pay-actions .rsvv-btn--outline");

    function buildEntry() {
      var entry = document.createElement("div");
      entry.className = "rsvv-pay-entry";

      entry.innerHTML =
        '<div class="rsvv-pay-mid">' +
        '  <input class="rsvv-pay-date" type="date" aria-label="결제일" />' +
        '  <select class="rsvv-pay-select" aria-label="결제 구분">' +
        '    <option selected>입금</option>' +
        "    <option>출금</option>" +
        "  </select>" +
        '  <input class="rsvv-pay-input" type="text" value="" placeholder="금액" aria-label="결제금액" />' +
        '  <span class="rsvv-pay-method">직접입력</span>' +
        '  <button type="button" class="rsvv-pay-cancel" aria-label="결제취소">결제취소</button>' +
        "</div>";

      return entry;
    }

    if (addBtn) {
      addBtn.addEventListener("click", function () {
        payList.appendChild(buildEntry());
      });
    }
  }

  var modal = document.getElementById("rsvvCardModal");
  var openBtn = document.getElementById("rsvvCardPayOpen");
  var submitBtn = document.getElementById("rsvvCardPaySubmit");

  function openModal() {
    if (!modal) return;
    modal.hidden = false;
    modal.setAttribute("aria-hidden", "false");
    document.body.style.overflow = "hidden";

    var first = modal.querySelector("input, select, button");
    if (first) first.focus();
  }

  function closeModal() {
    if (!modal) return;
    modal.hidden = true;
    modal.setAttribute("aria-hidden", "true");
    document.body.style.overflow = "";
    if (openBtn) openBtn.focus();
  }

  if (openBtn) {
    openBtn.addEventListener("click", function () {
      openModal();
    });
  }

  if (modal) {
    modal.addEventListener("click", function (e) {
      var t = e.target;
      if (t && t.getAttribute && t.getAttribute("data-close") === "true") {
        closeModal();
      }
    });
  }

  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && modal && !modal.hidden) {
      closeModal();
    }
  });
  if (submitBtn) {
    submitBtn.addEventListener("click", function () {
      closeModal();
    });
  }


  var cancelBtn = document.getElementById("rsvvPayCancel");
  if (cancelBtn) {
    cancelBtn.addEventListener("click", function () {
      if(confirm("결제를 취소 하시겠습니까?\n취소 할 경우 결제 내역이 삭제됩니다.")) {
      
      }
    });
  }
})();

