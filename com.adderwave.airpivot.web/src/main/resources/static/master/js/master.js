(function () {
  // 등록 모달
  window.openCreateModal = function () {
    document.getElementById("createModal").style.display = "flex";
  };

  // 수정 모달
  window.openEditModal = function (aid, aname, aemail, aphone) {
    document.getElementById("e-aid").value = aid;
    document.getElementById("e-aid-display").value = aid;
    document.getElementById("e-aname").value = aname;
    document.getElementById("e-aemail").value = aemail || "";
    document.getElementById("e-aphone").value = aphone || "";
    document.getElementById("editModal").style.display = "flex";
  };

  // 삭제 모달
  window.openDeleteModal = function (aid, aname) {
    document.getElementById("d-aid").value = aid;
    document.getElementById("d-aid-display").textContent = aid;
    document.getElementById("d-name").textContent = aname;
    document.getElementById("deleteModal").style.display = "flex";
  };

  // 모달 닫기
  window.closeModal = function (id) {
    document.getElementById(id).style.display = "none";
  };

  // 오버레이 클릭으로 닫기
  document.querySelectorAll(".modal-overlay").forEach(function (overlay) {
    overlay.addEventListener("click", function (e) {
      if (e.target === overlay) {
        overlay.style.display = "none";
      }
    });
  });
})();
