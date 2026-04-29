(function () {
  let hardDeleteExpectedName = "";

  function normalizeForConfirm(value) {
    return (value || "").replace(/\s+/g, " ").trim();
  }

  function syncHardDeleteButton() {
    const confirmInput = document.getElementById("hardDeleteConfirmInput");
    const submitButton = document.getElementById("hardDeleteSubmit");
    if (!confirmInput || !submitButton) {
      return;
    }
    submitButton.disabled = normalizeForConfirm(confirmInput.value) !== normalizeForConfirm(hardDeleteExpectedName);
  }

  function setCommonFields(prefix, button) {
    document.getElementById(prefix + "ProductId").value = button.dataset.id || "";
    document.getElementById(prefix + "Tab").value = button.dataset.tab || "active";
    document.getElementById(prefix + "CategoryId").value = button.dataset.categoryId || "";
    document.getElementById(prefix + "Keyword").value = button.dataset.keyword || "";
    document.getElementById(prefix + "Sort").value = button.dataset.sort || "latest";
  }

  function formatMeta(button) {
    const departures = button.dataset.departures || "0";
    const displays = button.dataset.displays || "0";
    return "연결 데이터: 출발일 " + departures + "건, 추천상품 " + displays + "건";
  }

  window.openSoftDeleteModal = function (button) {
    document.getElementById("softDeleteName").textContent = button.dataset.name || "";
    document.getElementById("softDeleteMeta").textContent = formatMeta(button);
    setCommonFields("softDelete", button);
    document.getElementById("softDeleteModal").style.display = "flex";
  };

  window.openRestoreModal = function (button) {
    document.getElementById("restoreName").textContent = button.dataset.name || "";
    setCommonFields("restore", button);
    document.getElementById("restoreModal").style.display = "flex";
  };

  window.openHardDeleteModal = function (button) {
    hardDeleteExpectedName = button.dataset.name || "";
    document.getElementById("hardDeleteName").textContent = hardDeleteExpectedName;
    document.getElementById("hardDeleteMeta").textContent = formatMeta(button);
    document.getElementById("hardDeleteConfirmInput").value = "";
    setCommonFields("hardDelete", button);
    syncHardDeleteButton();
    document.getElementById("hardDeleteModal").style.display = "flex";
  };

  window.closeMasterModal = function (id) {
    const modal = document.getElementById(id);
    if (modal) {
      modal.style.display = "none";
    }
  };

  document.addEventListener("DOMContentLoaded", function () {
    const confirmInput = document.getElementById("hardDeleteConfirmInput");
    const submitButton = document.getElementById("hardDeleteSubmit");

    if (confirmInput && submitButton) {
      ["input", "change", "keyup", "compositionend", "paste"].forEach(function (eventName) {
        confirmInput.addEventListener(eventName, syncHardDeleteButton);
      });
    }

    document.querySelectorAll(".modal-overlay").forEach(function (overlay) {
      overlay.addEventListener("click", function (e) {
        if (e.target === overlay) {
          overlay.style.display = "none";
        }
      });
    });
  });
})();
