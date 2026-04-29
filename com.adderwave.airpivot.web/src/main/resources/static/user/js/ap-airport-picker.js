(function(global) {
  "use strict";

  var departureGroupsPromise = null;
  var arrivalGroupsCache = {};

  function fetchJson(url) {
    return fetch(url, { method: "GET" }).then(function(r) {
      if (!r.ok) throw new Error("데이터를 불러오지 못했습니다.");
      return r.json();
    });
  }

  function loadDepartureGroups() {
    if (!departureGroupsPromise) {
      departureGroupsPromise = fetchJson("/user/flight-airports/departures/grouped");
    }
    return departureGroupsPromise;
  }

  function loadArrivalGroups(depCode) {
    if (arrivalGroupsCache[depCode]) return Promise.resolve(arrivalGroupsCache[depCode]);
    return fetchJson("/user/flight-airports/arrivals/grouped?dep=" + encodeURIComponent(depCode))
      .then(function(groups) {
        arrivalGroupsCache[depCode] = Array.isArray(groups) ? groups : [];
        return arrivalGroupsCache[depCode];
      });
  }

  function init(opts) {
    var state = {
      departure: null,
      arrival: null,
      arrivalGroups: [],
      activeArrivalRegionCode: null
    };

    // stacking context 탈출: 모달을 body 직속 자식으로 이동
    if (opts.departurePanel && opts.departurePanel.parentNode !== document.body) {
      document.body.appendChild(opts.departurePanel);
    }
    if (opts.arrivalPanel && opts.arrivalPanel.parentNode !== document.body) {
      document.body.appendChild(opts.arrivalPanel);
    }

    function closeAllModals() {
      if (opts.departurePanel) opts.departurePanel.hidden = true;
      if (opts.arrivalPanel) opts.arrivalPanel.hidden = true;
      document.body.classList.remove("oa-modal-open");
    }

    function openModal(panel) {
      closeAllModals();
      if (panel) {
        panel.hidden = false;
        document.body.classList.add("oa-modal-open");
      }
    }

    [opts.departurePanel, opts.arrivalPanel].forEach(function(panel) {
      if (!panel) return;
      panel.querySelectorAll("[data-oa-close]").forEach(function(btn) {
        btn.addEventListener("click", closeAllModals);
      });
      panel.addEventListener("click", function(e) {
        if (e.target === panel) closeAllModals();
      });
    });

    function renderDepartureGroups(groups) {
      opts.groupsEl.innerHTML = "";
      if (!Array.isArray(groups) || groups.length === 0) {
        var empty = document.createElement("div");
        empty.className = "oa-empty-box";
        empty.textContent = "선택 가능한 출발지가 없습니다.";
        opts.groupsEl.appendChild(empty);
        return;
      }
      groups.forEach(function(group) {
        var section = document.createElement("section");
        section.className = "oa-group-section";
        var title = document.createElement("h4");
        title.className = "oa-group-title";
        title.textContent = group.regionName;
        var chips = document.createElement("div");
        chips.className = "oa-chip-wrap";
        (group.airports || []).forEach(function(airport) {
          var btn = document.createElement("button");
          btn.type = "button";
          btn.className = "oa-chip";
          btn.textContent = airport.name + " (" + airport.code + ")";
          btn.addEventListener("click", function() {
            state.departure = airport;
            state.arrival = null;
            state.arrivalGroups = [];
            state.activeArrivalRegionCode = null;
            opts.departureLabel.textContent = airport.name + " (" + airport.code + ")";
            opts.departureLabel.classList.remove("is-placeholder");
            opts.departureInput.value = airport.code;
            if (opts.arrivalLabel) {
              opts.arrivalLabel.textContent = "도착지를 선택하세요";
              opts.arrivalLabel.classList.add("is-placeholder");
            }
            if (opts.arrivalInput) opts.arrivalInput.value = "";
            if (opts.arrivalTrigger) opts.arrivalTrigger.disabled = false;
            closeAllModals();
            loadArrivalGroups(airport.code).then(function(arrGroups) {
              state.arrivalGroups = arrGroups;
              state.activeArrivalRegionCode = arrGroups.length ? arrGroups[0].regionCode : null;
            }).catch(function() {
              alert("도착지 목록을 불러오지 못했습니다.");
            });
          });
          chips.appendChild(btn);
        });
        section.appendChild(title);
        section.appendChild(chips);
        opts.groupsEl.appendChild(section);
      });
    }

    function renderArrivalRegionTabs() {
      opts.regionTabsEl.innerHTML = "";
      if (!state.arrivalGroups.length) return;
      state.arrivalGroups.forEach(function(group) {
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "oa-region-tab";
        btn.textContent = group.regionName;
        if (group.regionCode === state.activeArrivalRegionCode) btn.classList.add("is-active");
        btn.addEventListener("click", function() {
          state.activeArrivalRegionCode = group.regionCode;
          renderArrivalRegionTabs();
          renderArrivalAirportList();
        });
        opts.regionTabsEl.appendChild(btn);
      });
    }

    function renderArrivalAirportList() {
      opts.airportListEl.innerHTML = "";
      var currentGroup = state.arrivalGroups.find(function(g) {
        return g.regionCode === state.activeArrivalRegionCode;
      });
      if (!currentGroup) {
        if (opts.regionTitleEl) opts.regionTitleEl.textContent = "도착지";
        var li = document.createElement("li");
        li.className = "oa-empty-list";
        li.textContent = "선택 가능한 도착지가 없습니다.";
        opts.airportListEl.appendChild(li);
        return;
      }
      if (opts.regionTitleEl) opts.regionTitleEl.textContent = currentGroup.regionName;
      (currentGroup.airports || []).forEach(function(airport) {
        var li = document.createElement("li");
        li.className = "oa-airport-item";
        var btn = document.createElement("button");
        btn.type = "button";
        btn.className = "oa-airport-btn";
        var nameSpan = document.createElement("span");
        nameSpan.className = "oa-airport-name";
        nameSpan.textContent = airport.name;
        var codeSpan = document.createElement("span");
        codeSpan.className = "oa-airport-code";
        codeSpan.textContent = airport.code;
        btn.appendChild(nameSpan);
        btn.appendChild(codeSpan);
        btn.addEventListener("click", function() {
          state.arrival = airport;
          if (opts.arrivalLabel) {
            opts.arrivalLabel.textContent = airport.name + " (" + airport.code + ")";
            opts.arrivalLabel.classList.remove("is-placeholder");
          }
          opts.arrivalInput.value = airport.code;
          closeAllModals();
        });
        li.appendChild(btn);
        opts.airportListEl.appendChild(li);
      });
    }

    if (opts.departureTrigger) {
      opts.departureTrigger.addEventListener("click", function() {
        openModal(opts.departurePanel);
        if (!opts.groupsEl.children.length) {
          loadDepartureGroups().then(renderDepartureGroups).catch(function() {
            alert("출발지 목록을 불러오지 못했습니다.");
          });
        }
      });
    }

    if (opts.arrivalTrigger) {
      opts.arrivalTrigger.addEventListener("click", function() {
        if (opts.arrivalTrigger.disabled) {
          alert("먼저 출발지를 선택해주세요.");
          return;
        }
        if (!state.arrivalGroups.length) {
          if (state.departure) {
            loadArrivalGroups(state.departure.code).then(function(arrGroups) {
              state.arrivalGroups = arrGroups;
              state.activeArrivalRegionCode = arrGroups.length ? arrGroups[0].regionCode : null;
              renderArrivalRegionTabs();
              renderArrivalAirportList();
              openModal(opts.arrivalPanel);
            }).catch(function() {
              alert("도착지 목록을 불러오지 못했습니다.");
            });
            return;
          }
          alert("선택 가능한 도착지가 없습니다.");
          return;
        }
        renderArrivalRegionTabs();
        renderArrivalAirportList();
        openModal(opts.arrivalPanel);
      });
    }

    document.addEventListener("keydown", function(e) {
      if (e.key === "Escape") closeAllModals();
    });

    // hidden input에 이미 값이 있으면 (subsearch URL 프리필) 라벨 복원
    function prefillFromInputs() {
      var depCode = (opts.departureInput && opts.departureInput.value || "").trim();
      if (!depCode) return;
      loadDepartureGroups().then(function(groups) {
        for (var i = 0; i < groups.length; i++) {
          var airs = groups[i].airports || [];
          for (var j = 0; j < airs.length; j++) {
            if (airs[j].code === depCode) {
              state.departure = airs[j];
              if (opts.departureLabel) {
                opts.departureLabel.textContent = airs[j].name + " (" + airs[j].code + ")";
                opts.departureLabel.classList.remove("is-placeholder");
              }
              if (opts.arrivalTrigger) opts.arrivalTrigger.disabled = false;
              loadArrivalGroups(depCode).then(function(arrGroups) {
                state.arrivalGroups = arrGroups;
                state.activeArrivalRegionCode = arrGroups.length ? arrGroups[0].regionCode : null;
                var arrCode = (opts.arrivalInput && opts.arrivalInput.value || "").trim();
                if (!arrCode) return;
                for (var x = 0; x < arrGroups.length; x++) {
                  var aa = arrGroups[x].airports || [];
                  for (var y = 0; y < aa.length; y++) {
                    if (aa[y].code === arrCode) {
                      state.arrival = aa[y];
                      if (opts.arrivalLabel) {
                        opts.arrivalLabel.textContent = aa[y].name + " (" + aa[y].code + ")";
                        opts.arrivalLabel.classList.remove("is-placeholder");
                      }
                      return;
                    }
                  }
                }
              });
              return;
            }
          }
        }
      }).catch(function() { /* noop */ });
    }
    prefillFromInputs();

    return { state: state };
  }

  global.APAirportPicker = { init: init };
})(window);
