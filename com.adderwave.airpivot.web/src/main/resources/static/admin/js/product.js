(() => {
  /* ── 토스트 ── */
  function showToast(msg) {
    const t = document.getElementById('toast');
    if (!t) return;
    t.textContent = msg;
    t.classList.add('product-toast--show');
    setTimeout(() => t.classList.remove('product-toast--show'), 2500);
  }

  /* ── 현재 URL 파라미터 유지하며 이동 ── */
  function currentParams() {
    return new URLSearchParams(location.search);
  }

  /* ── 정렬 셀렉트 ── */
  const sortSelect = document.getElementById('sortSelect');
  if (sortSelect) {
    sortSelect.addEventListener('change', function () {
      const p = currentParams();
      p.set('sort', this.value);
      p.delete('page');
      location.href = '/admin/product?' + p.toString();
    });
  }

  const closeReasonFilter = document.getElementById('closeReasonFilter');
  if (closeReasonFilter) {
    closeReasonFilter.addEventListener('change', function () {
      const p = currentParams();
      p.delete('page');
      if (this.value === 'ALL') {
        p.delete('closeReason');
      } else {
        p.set('closeReason', this.value);
      }
      location.href = '/admin/product?' + p.toString();
    });
  }

  /* ── 노출 필터 (숨김 제외 / 숨김 포함 / 숨김만) ── */
  const visibleFilter = document.getElementById('visibleFilter');
  if (visibleFilter) {
    visibleFilter.addEventListener('change', function () {
      const p = currentParams();
      p.delete('page');
      if (this.value === 'hidden') {
        p.set('includeHidden', 'true');
        p.set('visibleOnly', 'hidden');
      } else if (this.value === 'all') {
        p.set('includeHidden', 'true');
        p.delete('visibleOnly');
      } else {
        p.set('includeHidden', 'false');
        p.delete('visibleOnly');
      }
      location.href = '/admin/product?' + p.toString();
    });
  }

  /* ── 판매상태 드롭다운 ── */
  var statusMenu = document.getElementById('productStatusMenu');
  var statusMenuAnchor = null;

  function closeAllStatusDropdowns() {
    if (!statusMenu) return;
    statusMenu.classList.remove('product-status-dropdown--open');
    statusMenu.setAttribute('aria-hidden', 'true');
    statusMenu.style.top = '';
    statusMenu.style.left = '';
    statusMenu.style.visibility = '';
    if (statusMenuAnchor) {
      statusMenuAnchor.classList.remove('product-status-chip--open');
      statusMenuAnchor.setAttribute('aria-expanded', 'false');
      statusMenuAnchor = null;
    }
  }

  function positionStatusDropdown(anchor) {
    if (!statusMenu || !anchor) return;

    var rect = anchor.getBoundingClientRect();
    statusMenu.style.visibility = 'hidden';
    statusMenu.classList.add('product-status-dropdown--open');

    var menuRect = statusMenu.getBoundingClientRect();
    var gap = 6;
    var viewportPadding = 8;
    var left = rect.left + (rect.width - menuRect.width) / 2;
    left = Math.max(viewportPadding, Math.min(left, window.innerWidth - menuRect.width - viewportPadding));

    var top = rect.bottom + gap;
    if (top + menuRect.height > window.innerHeight - viewportPadding && rect.top - gap - menuRect.height >= viewportPadding) {
      top = rect.top - gap - menuRect.height;
    } else if (top + menuRect.height > window.innerHeight - viewportPadding) {
      top = Math.max(viewportPadding, window.innerHeight - menuRect.height - viewportPadding);
    }

    statusMenu.style.left = left + 'px';
    statusMenu.style.top = top + 'px';
    statusMenu.style.visibility = '';
    statusMenu.setAttribute('aria-hidden', 'false');
  }

  function openStatusDropdown(wrap, chip) {
    if (!statusMenu || !wrap || !chip) return;

    var isSameAnchor = statusMenuAnchor === chip && statusMenu.classList.contains('product-status-dropdown--open');
    closeAllStatusDropdowns();
    if (isSameAnchor) return;

    statusMenuAnchor = chip;
    chip.classList.add('product-status-chip--open');
    chip.setAttribute('aria-expanded', 'true');
    statusMenu.dataset.id = wrap.dataset.id || '';

    /* 현재 상태에 따라 옵션 표시/숨김 */
    var currentStatus = (wrap.dataset.status || '').trim();
    var closeReason = (wrap.dataset.closeReason || '').trim();

    /* 판매마감(완판/기간만료): 변경 불가 → 드롭다운 열지 않음 */
    if (currentStatus === '판매마감' && closeReason !== '기타' && closeReason !== '수동마감') {
      showToast('판매마감(' + (closeReason || '완판') + ') 상태는 변경할 수 없습니다.');
      closeAllStatusDropdowns();
      return;
    }

    statusMenu.querySelectorAll('.product-status-option').forEach(function(opt) {
      var val = opt.dataset.value;
      var show = false;
      if (currentStatus === '판매중' || currentStatus === '판매대기') {
        show = (val === '판매일시중지' || val === '판매마감');
      } else if (currentStatus === '판매일시중지' || (currentStatus === '판매마감' && (closeReason === '기타' || closeReason === '수동마감'))) {
        show = (val === '판매활성화');
      }
      opt.style.display = show ? '' : 'none';
    });
    /* 구분선: 판매중/판매대기일 때만 */
    statusMenu.querySelectorAll('.product-status-divider').forEach(function(d) {
      d.style.display = (currentStatus === '판매중' || currentStatus === '판매대기') ? '' : 'none';
    });

    positionStatusDropdown(chip);
  }

  document.querySelectorAll('.product-status-wrap').forEach(function (wrap) {
    var chip = wrap.querySelector('.product-status-chip');
    if (!chip) return;

    chip.addEventListener('click', function (e) {
      e.stopPropagation();
      openStatusDropdown(wrap, chip);
    });
  });

  if (statusMenu) {
    statusMenu.addEventListener('click', function (e) {
      e.stopPropagation();
    });

    statusMenu.querySelectorAll('.product-status-option').forEach(function (opt) {
      opt.addEventListener('click', function (e) {
        e.stopPropagation();
        var id = statusMenu.dataset.id;
        var newStatus = opt.dataset.value;
        var reason = opt.dataset.reason || null;

        if (newStatus === '판매활성화') {
          fetch('/admin/product-activate', {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ id: id })
          }).then(function(r) { return r.json(); }).then(function(data) {
            if (data.result === 'error') {
              alert(data.message || '활성화에 실패했습니다.');
            } else {
              showToast('판매상태가 "' + (data.newStatus || '판매중') + '"로 활성화되었습니다.');
              setTimeout(function () { location.reload(); }, 600);
            }
          });
        } else {
          var payload = { id: id, status: newStatus };
          if (reason) payload.closeReason = reason;
          var label = reason ? newStatus + ' (' + reason + ')' : newStatus;

          fetch('/admin/product-status', {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
          }).then(function () {
            showToast('판매상태가 "' + label + '"로 변경되었습니다.');
            setTimeout(function () { location.reload(); }, 600);
          });
        }

        closeAllStatusDropdowns();
      });
    });
  }

  document.addEventListener('click', closeAllStatusDropdowns);
  window.addEventListener('resize', closeAllStatusDropdowns);
  window.addEventListener('scroll', closeAllStatusDropdowns, true);
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') closeAllStatusDropdowns();
  });

  /* ── 노출 토글 (눈 아이콘) ── */
  document.querySelectorAll('.product-visible-toggle').forEach(function (btn) {
    btn.addEventListener('click', function (e) {
      e.stopPropagation();
      var id = btn.dataset.id;
      var current = btn.dataset.visible;
      var newVal = current === 'N' ? 'Y' : 'N';
      if (newVal === 'N' && btn.dataset.recommended === 'true') {
        alert('MD추천상품 지정을 해제하여야 숨김처리가 가능합니다.');
        return;
      }
      fetch('/admin/product-visible', {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ id: id, visible: newVal })
      }).then(function () {
        showToast(newVal === 'Y' ? '상품이 표시됩니다.' : '상품이 숨김 처리되었습니다.');
        setTimeout(function () { location.reload(); }, 600);
      });
    });
  });

  /* ── 복제 ── */
  document.querySelectorAll('.product-icon-btn--copy').forEach(function (btn) {
    btn.addEventListener('click', function (e) {
      e.stopPropagation();
      if (!confirm('이 상품을 복제하시겠습니까?\n(숨김+판매일시중지 상태로 생성됩니다)')) return;
      var id = btn.dataset.id;
      fetch('/admin/product-copy', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ id: id })
      }).then(function () {
        showToast('상품이 복제되었습니다. (숨김 상태)');
        setTimeout(function () {
          var p = currentParams();
          p.set('includeHidden', 'true');
          location.href = '/admin/product?' + p.toString();
        }, 600);
      });
    });
  });
})();
