(function () {
  // Jackson 이 Lombok @Data getter(getBSIZE_L 등) 를 직렬화할 때 bsize_L 같은 mixed case 키로 내려주는 경우가 있어,
  // JS 에서는 모든 row 키를 소문자로 정규화한 뒤 사용한다.
  function normalizeRow(row) {
    if (row == null || typeof row !== 'object') return row;
    const out = {};
    for (const k in row) { out[k.toLowerCase()] = row[k]; }
    return out;
  }
  const rows = Array.isArray(window.__HERO_DATA__) ? window.__HERO_DATA__.map(normalizeRow) : [];
  function findRow(tab, layer) {
    return rows.find(function (r) { return r.btab === tab && r.blayer === layer; }) || {};
  }
  function val(row, key) {
    // row 는 이미 normalize 되어 있음. key 는 lower 형태로 들어온다.
    const lower = key.toLowerCase();
    return row[lower] != null ? row[lower] : null;
  }

  // 탭 전환
  const tabs = document.querySelectorAll('#heroTabs .hero-tab');
  const panels = document.querySelectorAll('.hero-panel');
  function activateTab(tab) {
    tabs.forEach(function (b) { b.classList.toggle('is-active', b.dataset.tab === tab); });
    panels.forEach(function (p) { p.classList.toggle('is-active', p.dataset.tab === tab); });
  }
  tabs.forEach(function (b) { b.addEventListener('click', function () { activateTab(b.dataset.tab); }); });
  activateTab('hotel');

  // 각 슬롯 초기화
  document.querySelectorAll('.hero-slot').forEach(initSlot);

  function initSlot(slot) {
    const tab = slot.dataset.tab;
    const layer = slot.dataset.layer;
    const row = findRow(tab, layer);

    const picker = slot.querySelector('.hero-picker');
    const pickerImg = slot.querySelector('.hero-picker-img');
    const frame = slot.querySelector('.hero-picker-frame');
    const fileInput = slot.querySelector('.hero-file');
    const fileName = slot.querySelector('.hero-file-name');
    const previewBg = slot.querySelector('.hero-preview-bg');
    const previewEl = slot.querySelector('.hero-preview');
    const rotateInput = slot.querySelector('.hero-rotate');
    const rotateVal = slot.querySelector('.hero-rotate-val');
    const darkenInput = slot.querySelector('.hero-darken');
    const darkenVal = slot.querySelector('.hero-darken-val');
    const scaleInput = slot.querySelector('.hero-scale');
    const scaleVal = slot.querySelector('.hero-scale-val');
    const focusReset = slot.querySelector('.hero-focus-reset');
    const blargeInput = slot.querySelector('.hero-blarge');
    const bsmallInput = slot.querySelector('.hero-bsmall');
    const saveBtn = slot.querySelector('.hero-save-btn');
    const resetBtn = slot.querySelector('.hero-reset-btn');
    const status = slot.querySelector('.hero-status');

    // 아주 작은 이미지(파손·아이콘 수준)만 차단. 확대 slider 가 있으므로 중간 크기도 자유롭게 허용.
    const MIN_SIZE = layer === 'primary'
      ? { w: 400, h: 120, label: '1차 히어로' }
      : { w: 400, h: 80, label: '2차 히어로' };

    // 초기 상태. BIMG NOT NULL 제약을 우회하려고 DB에 단일 공백(' ')으로 초기화해 둔 경우가 있어
    // trim 후 비어 있는 값은 placeholder 로 취급한다. 과거엔 공백이 truthy 로 잡혀 has-image 클래스가 붙고
    // <img src=' '> 로 broken 아이콘이 뜨는 UX 문제가 있었다.
    const rawImg = (val(row, 'bimg') || '').trim();
    const initialBlarge = val(row, 'blarge') || '';
    const initialBsmall = val(row, 'bsmall') || '';
    const initialFocusX = toNum(val(row, 'bfocus_x'), 50);
    const initialFocusY = toNum(val(row, 'bfocus_y'), 50);
    const initialRotate = toNum(val(row, 'brotate'), 0);
    const initialDarken = toNum(val(row, 'bdarken'), 0);
    // BSIZE_L 은 이미지 scale 레벨(0~20, 10%당 1단계)로 재정의. 실제 scale%는 100 + sizeL*10 (100~300).
    // DB 컬럼 크기 제약(NUMBER(2)) 안전 수용.
    const rawSizeL = toNum(val(row, 'bsize_l'), 0);
    const normalizedSizeL = Math.max(0, Math.min(20, Math.round(rawSizeL)));
    const initialScale = 100 + normalizedSizeL * 10;
    const initialSizeS = 0;
    const initialPosX = 0;
    const initialPosY = 0;
    const state = {
      imageUrl: rawImg,
      focusX: initialFocusX,
      focusY: initialFocusY,
      rotate: initialRotate,
      darken: initialDarken,
      scale: initialScale,
      sizeS: initialSizeS,
      posX: initialPosX,
      posY: initialPosY,
      newFile: null,
      // "현재 사이트에 노출 중" 뷰에 반영할 저장된 상태 스냅샷
      savedImageUrl: rawImg,
      savedFocusX: initialFocusX,
      savedFocusY: initialFocusY,
      savedRotate: initialRotate,
      savedDarken: initialDarken,
      savedScale: initialScale,
      savedSizeS: initialSizeS,
      savedPosX: initialPosX,
      savedPosY: initialPosY,
      savedBlarge: initialBlarge,
      savedBsmall: initialBsmall
    };

    if (state.imageUrl) {
      pickerImg.src = state.imageUrl;
      picker.classList.add('has-image');
    }
    if (blargeInput) blargeInput.value = initialBlarge;
    if (bsmallInput) bsmallInput.value = initialBsmall;
    if (rotateInput) rotateInput.value = state.rotate;
    if (darkenInput) darkenInput.value = state.darken;
    if (darkenVal) darkenVal.textContent = state.darken;
    if (scaleInput) scaleInput.value = state.scale;
    if (scaleVal) scaleVal.textContent = state.scale;

    // 현재 사이트 노출 중 뷰 요소 + 하드코딩 fallback (관리자가 올린 이미지가 없을 때 사용자에게 실제 노출되는 기본 이미지/카피)
    const currentPreview = slot.querySelector('.hero-current-preview');
    const currentBg = slot.querySelector('.hero-current-bg');
    const currentHeadline = slot.querySelector('.hero-current-headline');
    const currentSub = slot.querySelector('.hero-current-sub');
    const fallbackImage = slot.dataset.fallbackImage || '';
    const fallbackHeadline = slot.dataset.fallbackHeadline || '';

    function paintCurrent() {
      if (!currentPreview) return;
      // 업로드된 이미지(savedImageUrl) 가 있으면 그것을, 없으면 하드코딩 fallback 이미지(사용자 사이트에서 실제 노출되는 기본 이미지)를 표시
      const effectiveImage = state.savedImageUrl || fallbackImage;
      const effectiveHeadline = state.savedBlarge || fallbackHeadline;
      const effectiveSub = state.savedBsmall || '';

      if (effectiveImage) {
        currentBg.style.backgroundImage = 'url(' + effectiveImage + ')';
        // 업로드 이미지면 저장된 focus/scale, fallback 이미지면 중앙·100%로 표시
        if (state.savedImageUrl) {
          const savedScaleFactor = ((state.savedScale || 100) / 100);
          currentBg.style.backgroundPosition = state.savedFocusX + '% ' + state.savedFocusY + '%';
          currentBg.style.backgroundSize = (100 * savedScaleFactor) + '% auto';
          currentBg.style.transform = 'rotate(' + state.savedRotate + 'deg)';
        } else {
          currentBg.style.backgroundPosition = 'center';
          currentBg.style.backgroundSize = 'cover';
          currentBg.style.transform = 'none';
        }
      } else {
        currentBg.style.backgroundImage = '';
        currentBg.style.backgroundSize = '';
        currentBg.style.transform = 'none';
      }

      if (currentHeadline) currentHeadline.textContent = effectiveHeadline;
      if (currentSub) currentSub.textContent = effectiveSub;

      // 검은 레이어 오버레이 (저장된 BDARKEN 반영. fallback 이미지에도 동일하게 저장된 값 반영)
      currentPreview.style.setProperty('--hero-darken', (state.savedDarken || 0) / 100);

      // 저장된 카피 크기/위치 미세조정 반영
      currentPreview.style.setProperty('--hero-size-l', '1');
      currentPreview.style.setProperty('--hero-size-s', (1 + (state.savedSizeS || 0) * 0.08).toFixed(2));
      currentPreview.style.setProperty('--hero-copy-x', ((state.savedPosX || 0) * 8) + 'px');
      currentPreview.style.setProperty('--hero-copy-y', ((state.savedPosY || 0) * 8) + 'px');

      // has-image 는 "관리자가 업로드한 이미지가 DB에 있을 때만" 추가 (뱃지 숨김 조건)
      if (state.savedImageUrl) {
        currentPreview.classList.add('has-image');
      } else {
        currentPreview.classList.remove('has-image');
      }
    }
    paintCurrent();

    render();

    // 파일 업로드 선택 — 이미지 크기 검증 후 허용/차단
    fileInput.addEventListener('change', function () {
      const f = fileInput.files[0];
      if (!f) return;
      const reader = new FileReader();
      reader.onload = function (e) {
        const dataUrl = e.target.result;
        const probe = new Image();
        probe.onload = function () {
          const w = probe.naturalWidth || 0;
          const h = probe.naturalHeight || 0;
          if (w < MIN_SIZE.w || h < MIN_SIZE.h) {
            // 극단적으로 작은 이미지만 차단 (아이콘/썸네일 수준)
            fileInput.value = '';
            const msg = '이미지가 너무 작습니다.\n' +
                        '업로드한 이미지: ' + w + ' × ' + h + ' 픽셀\n' +
                        '최소 ' + MIN_SIZE.w + ' × ' + MIN_SIZE.h + ' 픽셀 이상이 필요합니다.\n' +
                        '작은 이미지라도 확대 슬라이더로 원하는 부분을 크게 보여줄 수 있습니다.';
            if (window.apModal) window.apModal.alert(msg, { title: '이미지 크기 부족', tone: 'danger' });
            else alert(msg);
            return;
          }
          state.newFile = f;
          fileName.textContent = f.name;
          state.imageUrl = dataUrl;
          pickerImg.src = dataUrl;
          picker.classList.add('has-image');
          render();
        };
        probe.onerror = function () {
          fileInput.value = '';
          const msg = '이미지를 읽을 수 없습니다. 다른 파일을 선택해 주세요.';
          if (window.apModal) window.apModal.alert(msg, { title: '파일 오류', tone: 'danger' });
          else alert(msg);
        };
        probe.src = dataUrl;
      };
      reader.readAsDataURL(f);
    });

    // 포커스 픽커 드래그
    let dragging = false;
    function movePick(e) {
      const rect = picker.getBoundingClientRect();
      const x = ((e.clientX - rect.left) / rect.width) * 100;
      const y = ((e.clientY - rect.top) / rect.height) * 100;
      state.focusX = clamp(x, 0, 100);
      state.focusY = clamp(y, 0, 100);
      render();
    }
    picker.addEventListener('mousedown', function (e) {
      if (!picker.classList.contains('has-image')) return;
      dragging = true;
      movePick(e);
      e.preventDefault();
    });
    document.addEventListener('mousemove', function (e) { if (dragging) movePick(e); });
    document.addEventListener('mouseup', function () { dragging = false; });

    focusReset.addEventListener('click', function () {
      state.focusX = 50;
      state.focusY = 50;
      state.scale = 100;
      if (scaleInput) scaleInput.value = 100;
      if (scaleVal) scaleVal.textContent = 100;
      render();
    });

    if (scaleInput) {
      scaleInput.addEventListener('input', function () {
        state.scale = clampInt(parseInt(scaleInput.value, 10), 100, 300);
        if (scaleVal) scaleVal.textContent = state.scale;
        render();
      });
    }

    if (rotateInput) {
      rotateInput.addEventListener('input', function () {
        state.rotate = parseFloat(rotateInput.value) || 0;
        render();
      });
    }

    if (darkenInput) {
      darkenInput.addEventListener('input', function () {
        state.darken = parseInt(darkenInput.value, 10) || 0;
        render();
      });
    }

    // 카피 미세조정 버튼 (헤드라인/서브카피 크기 +/- 및 위치 상/하/좌/우/리셋)
    const tweakValSizeL = slot.querySelector('.hero-tweak-val--size-l');
    const tweakValSizeS = slot.querySelector('.hero-tweak-val--size-s');
    const tweakValPos = slot.querySelector('.hero-tweak-val--pos');
    function updateTweakDisplays() {
      // 카피 tweak UI 는 제거됨 (2026-04-22). 잔존 버튼이 HTML 에 있을 때만 반영.
      if (tweakValSizeS) tweakValSizeS.textContent = formatStep(state.sizeS);
      if (tweakValPos) tweakValPos.textContent = '(' + formatStep(state.posX) + ', ' + formatStep(-state.posY) + ')';
    }
    updateTweakDisplays();
    slot.querySelectorAll('.hero-tweak-btn, .hero-pos-btn').forEach(function (btn) {
      btn.addEventListener('click', function () {
        const act = btn.dataset.action;
        if (act === 'size-s-plus')  state.sizeS = clampInt(state.sizeS + 1, -2, 2);
        else if (act === 'size-s-minus') state.sizeS = clampInt(state.sizeS - 1, -2, 2);
        else if (act === 'pos-up')    state.posY = clampInt(state.posY - 1, -2, 2);
        else if (act === 'pos-down')  state.posY = clampInt(state.posY + 1, -2, 2);
        else if (act === 'pos-left')  state.posX = clampInt(state.posX - 1, -2, 2);
        else if (act === 'pos-right') state.posX = clampInt(state.posX + 1, -2, 2);
        else if (act === 'pos-reset') { state.posX = 0; state.posY = 0; }
        updateTweakDisplays();
        render();
      });
    });

    saveBtn.addEventListener('click', function () {
      save();
    });

    if (resetBtn) {
      resetBtn.addEventListener('click', function () {
        var promise = window.apModal
          ? window.apModal.confirm(
              '업로드된 이미지와 카피가 제거됩니다.\n이 슬롯을 초기 히어로 셋팅으로 되돌리시겠습니까?',
              { title: '슬롯 초기화', okText: '초기화', cancelText: '취소', tone: 'danger' }
            )
          : Promise.resolve(window.confirm('이 슬롯을 초기 히어로 셋팅으로 되돌리시겠습니까? 업로드된 이미지와 카피가 제거됩니다.'));
        promise.then(function (ok) { if (ok) reset(); });
      });
    }

    function render() {
      // 프레임은 선택한 focus 중심으로 이동
      frame.style.left = state.focusX + '%';
      frame.style.top = state.focusY + '%';
      if (rotateVal) rotateVal.textContent = state.rotate.toFixed(1);
      if (darkenVal) darkenVal.textContent = Math.round(state.darken);
      if (scaleVal) scaleVal.textContent = state.scale;

      // picker 이미지 자체도 focus 중심으로 확대 (drag + zoom 실감)
      const scaleFactor = (state.scale || 100) / 100;
      if (state.imageUrl) {
        pickerImg.style.transformOrigin = state.focusX + '% ' + state.focusY + '%';
        pickerImg.style.transform = 'scale(' + scaleFactor + ')';
      } else {
        pickerImg.style.transform = '';
      }

      // 최종 미리보기 (편집 중 상태) — 기존 기본 1.12 확대는 제거하고 slider 만 반영
      if (state.imageUrl) {
        previewBg.style.backgroundImage = 'url(' + state.imageUrl + ')';
        previewBg.style.backgroundPosition = state.focusX + '% ' + state.focusY + '%';
        previewBg.style.backgroundSize = (100 * scaleFactor) + '% auto';
        previewBg.style.transform = 'rotate(' + state.rotate + 'deg)';
      } else {
        previewBg.style.backgroundImage = '';
        previewBg.style.backgroundSize = '';
        previewBg.style.transform = '';
      }
      // 편집 미리보기의 검은 레이어 오버레이
      if (previewEl) previewEl.style.setProperty('--hero-darken', (state.darken || 0) / 100);

      // 편집 중 상태의 카피 크기/위치를 "현재 사이트에 노출 중" 뷰에 실시간 반영 (저장 전 미리보기 용도)
      applyCopyTweaksLive();
    }

    function applyCopyTweaksLive() {
      if (!currentPreview) return;
      // 카피 tweak 기능 제거 이후엔 기본값으로만 유지 (이미지 scale 은 paintCurrent 에서 별도 처리)
      currentPreview.style.setProperty('--hero-size-l', '1');
      currentPreview.style.setProperty('--hero-size-s', (1 + state.sizeS * 0.08).toFixed(2));
      currentPreview.style.setProperty('--hero-copy-x', (state.posX * 8) + 'px');
      currentPreview.style.setProperty('--hero-copy-y', (state.posY * 8) + 'px');
    }

    function reset() {
      if (resetBtn) resetBtn.disabled = true;
      saveBtn.disabled = true;
      status.classList.remove('is-error');
      status.textContent = '초기화 중...';

      const fd = new FormData();
      fd.append('tab', tab);
      fd.append('layer', layer);

      fetch('/admin/hero/reset', { method: 'POST', body: fd, credentials: 'same-origin' })
        .then(function (r) { return r.json().then(function (j) { return { ok: r.ok, data: j }; }); })
        .then(function (x) {
          if (!x.ok || x.data.error) {
            status.classList.add('is-error');
            status.textContent = x.data.error || '초기화 실패';
            return;
          }
          status.textContent = '초기화되었습니다';
          state.imageUrl = '';
          state.focusX = 50;
          state.focusY = 50;
          state.rotate = 0;
          state.darken = 0;
          state.scale = 100;
          state.sizeS = 0;
          state.posX = 0;
          state.posY = 0;
          state.newFile = null;
          pickerImg.removeAttribute('src');
          picker.classList.remove('has-image');
          fileInput.value = '';
          fileName.textContent = '선택된 파일 없음';
          if (rotateInput) rotateInput.value = 0;
          if (darkenInput) darkenInput.value = 0;
          if (scaleInput) scaleInput.value = 100;
          if (scaleVal) scaleVal.textContent = 100;
          if (blargeInput) blargeInput.value = '';
          if (bsmallInput) bsmallInput.value = '';
          updateTweakDisplays();
          render();
          // 현재 사이트 노출 중 뷰도 초기 상태로 복귀
          state.savedImageUrl = '';
          state.savedFocusX = 50;
          state.savedFocusY = 50;
          state.savedRotate = 0;
          state.savedDarken = 0;
          state.savedScale = 100;
          state.savedSizeS = 0;
          state.savedPosX = 0;
          state.savedPosY = 0;
          state.savedBlarge = '';
          state.savedBsmall = '';
          paintCurrent();
        })
        .catch(function () {
          status.classList.add('is-error');
          status.textContent = '네트워크 오류';
        })
        .finally(function () {
          if (resetBtn) resetBtn.disabled = false;
          saveBtn.disabled = false;
          setTimeout(function () {
            if (!status.classList.contains('is-error')) status.textContent = '';
          }, 3000);
        });
    }

    function save() {
      saveBtn.disabled = true;
      status.classList.remove('is-error');
      status.textContent = '저장 중...';

      const fd = new FormData();
      fd.append('tab', tab);
      fd.append('layer', layer);
      fd.append('focusX', state.focusX.toFixed(2));
      fd.append('focusY', state.focusY.toFixed(2));
      fd.append('rotate', state.rotate.toFixed(1));
      fd.append('darken', String(Math.round(state.darken || 0)));
      // BSIZE_L 컬럼은 scale 레벨(0~20) 로 저장. 실제 scale%는 100 + lvl*10.
      const scaleLevel = Math.max(0, Math.min(20, Math.round(((state.scale || 100) - 100) / 10)));
      fd.append('sizeL', String(scaleLevel));
      fd.append('sizeS', String(state.sizeS));
      fd.append('posX', String(state.posX));
      fd.append('posY', String(state.posY));
      if (blargeInput) fd.append('blarge', blargeInput.value);
      if (bsmallInput) fd.append('bsmall', bsmallInput.value);
      if (state.newFile) fd.append('file', state.newFile);

      fetch('/admin/hero/save', { method: 'POST', body: fd, credentials: 'same-origin' })
        .then(function (r) {
          return r.text().then(function (txt) {
            var data = {};
            try { data = txt ? JSON.parse(txt) : {}; } catch (e) { data = { error: txt || ('HTTP ' + r.status) }; }
            return { ok: r.ok, data: data };
          });
        })
        .then(function (x) {
          if (!x.ok || x.data.error) {
            status.classList.add('is-error');
            status.textContent = '저장에 실패했습니다';
            const friendly = '히어로 이미지 저장 중 오류가 발생했습니다.\n다른 이미지로 다시 시도해 주세요.';
            if (window.apModal) window.apModal.alert(friendly, { title: '저장 실패', tone: 'danger' });
          } else {
            status.textContent = '저장되었습니다';
            state.newFile = null;
            fileInput.value = '';
            // 저장 성공 응답에 업로드 결과 URL 이 있으면 그걸로, 없으면 현재 편집 상태 값을 스냅샷
            var savedBimg = x.data && typeof x.data.bimg === 'string' ? x.data.bimg : state.imageUrl;
            state.savedImageUrl = savedBimg || '';
            state.savedFocusX = state.focusX;
            state.savedFocusY = state.focusY;
            state.savedRotate = state.rotate;
            state.savedDarken = state.darken;
            state.savedScale = state.scale;
            state.savedSizeS = state.sizeS;
            state.savedPosX = state.posX;
            state.savedPosY = state.posY;
            state.savedBlarge = blargeInput ? blargeInput.value : '';
            state.savedBsmall = bsmallInput ? bsmallInput.value : '';
            paintCurrent();
          }
        })
        .catch(function () {
          status.classList.add('is-error');
          status.textContent = '네트워크 오류';
        })
        .finally(function () {
          saveBtn.disabled = false;
          setTimeout(function () {
            if (!status.classList.contains('is-error')) status.textContent = '';
          }, 3000);
        });
    }
  }

  function toNum(v, d) {
    if (v == null || v === '') return d;
    const n = parseFloat(v);
    return isNaN(n) ? d : n;
  }
  function clamp(v, min, max) { return Math.max(min, Math.min(max, v)); }
  function clampInt(v, min, max) { return Math.max(min, Math.min(max, Math.round(Number(v) || 0))); }
  function formatStep(n) { return n > 0 ? ('+' + n) : String(n); }
})();
