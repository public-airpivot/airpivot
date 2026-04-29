(function(global) {
  "use strict";

  var stationsPromise = null;

  function fetchJson(url) {
    return fetch(url, { method: "GET" }).then(function(r) {
      if (!r.ok) throw new Error("데이터를 불러오지 못했습니다.");
      return r.json();
    });
  }

  function loadStations() {
    if (!stationsPromise) {
      stationsPromise = fetchJson("/api/ktx-stations").then(function(list) {
        return Array.isArray(list) ? list : [];
      });
    }
    return stationsPromise;
  }

  function init(opts) {
    // stacking context 탈출: 모달을 body 직속 자식으로 이동
    if (opts.startPanel && opts.startPanel.parentNode !== document.body) {
      document.body.appendChild(opts.startPanel);
    }
    if (opts.endPanel && opts.endPanel.parentNode !== document.body) {
      document.body.appendChild(opts.endPanel);
    }

    function closeAllModals() {
      if (opts.startPanel) opts.startPanel.hidden = true;
      if (opts.endPanel) opts.endPanel.hidden = true;
      document.body.classList.remove("oa-modal-open");
    }

    function openModal(panel) {
      closeAllModals();
      if (panel) {
        panel.hidden = false;
        document.body.classList.add("oa-modal-open");
      }
    }

    [opts.startPanel, opts.endPanel].forEach(function(panel) {
      if (!panel) return;
      panel.querySelectorAll("[data-oa-close]").forEach(function(btn) {
        btn.addEventListener("click", closeAllModals);
      });
      panel.addEventListener("click", function(e) {
        if (e.target === panel) closeAllModals();
      });
    });

    function renderGrid(gridEl, stations, side) {
      gridEl.innerHTML = "";
      if (!stations.length) {
        var empty = document.createElement("div");
        empty.className = "oa-empty-box";
        empty.textContent = "역 목록을 불러오지 못했습니다.";
        gridEl.appendChild(empty);
        return;
      }
      stations.forEach(function(st) {
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "oa-chip oa-station-chip";
        btn.textContent = st;
        btn.addEventListener("click", function() {
          if (side === "start") {
            if (opts.endInput.value && opts.endInput.value === st) {
              alert("출발역과 도착역이 같을 수 없습니다.");
              return;
            }
            opts.startInput.value = st;
            if (opts.startLabel) opts.startLabel.textContent = st;
          } else {
            if (opts.startInput.value && opts.startInput.value === st) {
              alert("출발역과 도착역이 같을 수 없습니다.");
              return;
            }
            opts.endInput.value = st;
            if (opts.endLabel) opts.endLabel.textContent = st;
          }
          closeAllModals();
        });
        gridEl.appendChild(btn);
      });
    }

    if (opts.startTrigger) {
      opts.startTrigger.addEventListener("click", function() {
        openModal(opts.startPanel);
        if (!opts.startGridEl.children.length) {
          loadStations().then(function(list) {
            renderGrid(opts.startGridEl, list, "start");
          }).catch(function() {
            alert("역 목록을 불러오지 못했습니다.");
          });
        }
      });
    }

    if (opts.endTrigger) {
      opts.endTrigger.addEventListener("click", function() {
        openModal(opts.endPanel);
        if (!opts.endGridEl.children.length) {
          loadStations().then(function(list) {
            renderGrid(opts.endGridEl, list, "end");
          }).catch(function() {
            alert("역 목록을 불러오지 못했습니다.");
          });
        }
      });
    }

    document.addEventListener("keydown", function(e) {
      if (e.key === "Escape") closeAllModals();
    });

    // hidden input에 값이 있으면 (URL 프리필) 라벨 복원
    if (opts.startInput && opts.startInput.value && opts.startLabel) {
      opts.startLabel.textContent = opts.startInput.value;
    }
    if (opts.endInput && opts.endInput.value && opts.endLabel) {
      opts.endLabel.textContent = opts.endInput.value;
    }
  }

  global.APStationPicker = { init: init };
})(window);
