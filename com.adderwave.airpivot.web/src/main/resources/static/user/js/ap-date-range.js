/* 체크인/체크아웃 날짜 쌍 자동 보정 + 유효성 검사 공용 유틸
 * - 체크인 변경 시 체크아웃이 체크인 이전이면 체크인+1일로 자동 보정 후 달력 오픈
 * - 체크아웃 변경 시 체크인 이전이면 빨간 border + 인라인 에러 메시지
 * - form submit 시 잘못된 조합이면 preventDefault + 에러 표시
 */
(function(global) {
  function fmt(d) {
    var y = d.getFullYear();
    var m = String(d.getMonth() + 1).padStart(2, '0');
    var day = String(d.getDate()).padStart(2, '0');
    return y + '-' + m + '-' + day;
  }

  function parseDate(s) {
    if (!s) return null;
    var parts = s.split('-');
    if (parts.length !== 3) return null;
    var d = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    return isNaN(d.getTime()) ? null : d;
  }

  function today() {
    var d = new Date();
    d.setHours(0, 0, 0, 0);
    return d;
  }

  function openPicker(input) {
    if (!input) return;
    try {
      if (typeof input.showPicker === 'function') {
        input.showPicker();
        return;
      }
    } catch (e) { /* noop */ }
    input.focus({ preventScroll: true });
  }

  function ensureMsgEl(checkoutEl) {
    var field = checkoutEl.closest('[data-date-field]') || checkoutEl.parentNode;
    if (!field) return null;
    var msg = field.querySelector('.ap-date-error-msg');
    if (!msg) {
      msg = document.createElement('span');
      msg.className = 'ap-date-error-msg';
      msg.hidden = true;
      field.appendChild(msg);
    }
    return msg;
  }

  function setError(checkoutEl, text) {
    checkoutEl.classList.add('is-date-error');
    var msg = ensureMsgEl(checkoutEl);
    if (msg) {
      msg.textContent = text;
      msg.hidden = false;
    }
  }

  function clearError(checkoutEl) {
    checkoutEl.classList.remove('is-date-error');
    var msg = ensureMsgEl(checkoutEl);
    if (msg) msg.hidden = true;
  }

  function updateCheckoutMin(checkinEl, checkoutEl) {
    var base = today();
    var ci = parseDate(checkinEl.value);
    checkinEl.min = fmt(base);
    if (ci && ci.getTime() < base.getTime()) {
      ci = new Date(base.getTime());
      checkinEl.value = fmt(ci);
    }
    var anchor = ci && ci.getTime() >= base.getTime() ? ci : base;
    var minCo = new Date(anchor.getTime() + 86400000);
    checkoutEl.min = fmt(minCo);
    return { checkIn: ci, minCheckout: minCo };
  }

  function normalizeRange(checkinEl, checkoutEl) {
    var state = updateCheckoutMin(checkinEl, checkoutEl);
    var ci = state ? state.checkIn : parseDate(checkinEl.value);
    var minCo = state ? state.minCheckout : null;
    var co = parseDate(checkoutEl.value);
    if (minCo && (!co || co.getTime() < minCo.getTime())) {
      checkoutEl.value = fmt(minCo);
      return true;
    }
    return false;
  }

  function bind(checkinEl, checkoutEl) {
    if (!checkinEl || !checkoutEl) return;
    if (checkinEl.dataset.apDateBound === '1') return;
    checkinEl.dataset.apDateBound = '1';
    checkoutEl.dataset.apDateBound = '1';

    normalizeRange(checkinEl, checkoutEl);

    checkinEl.addEventListener('change', function() {
      var before = checkoutEl.value;
      var ci = parseDate(checkinEl.value);
      if (!ci) return;
      var co = parseDate(checkoutEl.value);
      var corrected = normalizeRange(checkinEl, checkoutEl);
      ci = parseDate(checkinEl.value);
      co = parseDate(checkoutEl.value);
      if (!co || co.getTime() <= ci.getTime()) {
        clearError(checkoutEl);
        setTimeout(function() { openPicker(checkoutEl); }, 60);
      } else if (corrected && checkoutEl.value !== before) {
        clearError(checkoutEl);
        setTimeout(function() { openPicker(checkoutEl); }, 60);
      } else {
        clearError(checkoutEl);
      }
    });

    checkoutEl.addEventListener('change', function() {
      normalizeRange(checkinEl, checkoutEl);
      var ci = parseDate(checkinEl.value);
      var co = parseDate(checkoutEl.value);
      if (!ci || !co) {
        clearError(checkoutEl);
        return;
      }
      if (co.getTime() <= ci.getTime()) {
        setError(checkoutEl, '체크아웃은 체크인 다음 날 이후여야 합니다.');
      } else {
        clearError(checkoutEl);
      }
    });

    var form = checkinEl.closest('form');
    if (form) {
      form.addEventListener('submit', function(e) {
        normalizeRange(checkinEl, checkoutEl);
        var ci = parseDate(checkinEl.value);
        var co = parseDate(checkoutEl.value);
        if (!ci || !co) return;
        if (ci.getTime() < today().getTime()) {
          e.preventDefault();
          checkinEl.value = fmt(today());
          normalizeRange(checkinEl, checkoutEl);
          openPicker(checkinEl);
          return;
        }
        if (co.getTime() <= ci.getTime()) {
          e.preventDefault();
          setError(checkoutEl, '체크아웃은 체크인 다음 날 이후여야 합니다.');
          openPicker(checkoutEl);
        }
      });
    }
  }

  global.APDateRange = { bind: bind };
})(window);
