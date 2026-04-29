/**
 * AirPivot 공용 모달 유틸
 *   window.apModal.alert(message, opts)  -> Promise<void>
 *   window.apModal.confirm(message, opts) -> Promise<boolean>
 *
 * opts:
 *   title:      헤더 텍스트 (선택)
 *   okText:     기본 '확인'
 *   cancelText: 기본 '취소'
 *   tone:       'default' | 'danger' | 'info'
 */
(function() {
  if (window.apModal) return;

  var STYLE_ID = 'apModalStyle';
  var Z = 99000;

  function injectStyle() {
    if (document.getElementById(STYLE_ID)) return;
    var css = [
      '.apm-root{position:fixed;inset:0;z-index:' + Z + ';display:flex;align-items:center;justify-content:center;font-family:inherit;}',
      '.apm-root[hidden]{display:none !important;}',
      '.apm-backdrop{position:absolute;inset:0;background:rgba(17,12,32,.46);backdrop-filter:blur(2px);animation:apmFade .18s ease;}',
      '.apm-dialog{position:relative;width:min(420px,calc(100vw - 32px));background:#fff;border-radius:18px;box-shadow:0 24px 64px rgba(26,15,54,.22),0 4px 16px rgba(26,15,54,.10);overflow:hidden;animation:apmPop .18s cubic-bezier(.2,.9,.3,1);}',
      '.apm-body{padding:30px 26px 22px;}',
      '.apm-title{margin:0 0 10px;font-size:17px;font-weight:800;color:#1A0F36;letter-spacing:-.01em;}',
      '.apm-message{margin:0;font-size:14px;line-height:1.65;color:#3d2d5d;white-space:pre-line;}',
      '.apm-actions{display:flex;gap:8px;padding:14px 18px 18px;justify-content:flex-end;background:#fbfafd;border-top:1px solid #efeaf7;}',
      '.apm-btn{min-width:82px;padding:9px 16px;border-radius:999px;border:1px solid transparent;font-size:13px;font-weight:700;cursor:pointer;font-family:inherit;transition:background .15s,color .15s,border-color .15s,transform .08s;}',
      '.apm-btn:active{transform:translateY(1px);}',
      '.apm-btn--ghost{background:#fff;color:#4e3b74;border-color:#dcd1ee;}',
      '.apm-btn--ghost:hover{background:#f1ecfa;color:#2d1c52;}',
      '.apm-btn--primary{background:#5E3D96;color:#fff;}',
      '.apm-btn--primary:hover{background:#4C307D;}',
      '.apm-btn--danger{background:#D9536E;color:#fff;}',
      '.apm-btn--danger:hover{background:#B93F5A;}',
      '.apm-tone-icon{display:flex;align-items:center;justify-content:center;width:44px;height:44px;border-radius:50%;margin-bottom:14px;font-size:22px;font-weight:900;}',
      '.apm-tone-default .apm-tone-icon{background:#EEE7F7;color:#5E3D96;}',
      '.apm-tone-danger .apm-tone-icon{background:#FCE5EB;color:#D9536E;}',
      '.apm-tone-info .apm-tone-icon{background:#E5F0FC;color:#2B6BC0;}',
      '@keyframes apmFade{from{opacity:0;}to{opacity:1;}}',
      '@keyframes apmPop{from{opacity:0;transform:translateY(8px) scale(.97);}to{opacity:1;transform:translateY(0) scale(1);}}'
    ].join('');
    var s = document.createElement('style');
    s.id = STYLE_ID;
    s.textContent = css;
    document.head.appendChild(s);
  }

  function escapeText(v) {
    return String(v == null ? '' : v)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  function iconFor(tone) {
    if (tone === 'danger') return '!';
    if (tone === 'info') return 'i';
    return '?';
  }

  function open(opts) {
    injectStyle();
    opts = opts || {};
    var isConfirm = !!opts.confirm;
    var tone = opts.tone || (isConfirm ? 'danger' : 'default');
    var title = opts.title || (isConfirm ? '확인이 필요합니다' : '안내');
    var okText = opts.okText || '확인';
    var cancelText = opts.cancelText || '취소';
    var message = opts.message || '';

    var primaryClass = tone === 'danger' ? 'apm-btn--danger' : 'apm-btn--primary';

    var root = document.createElement('div');
    root.className = 'apm-root apm-tone-' + tone;
    root.setAttribute('role', 'dialog');
    root.setAttribute('aria-modal', 'true');
    root.innerHTML = ''
      + '<div class="apm-backdrop"></div>'
      + '<div class="apm-dialog">'
      +   '<div class="apm-body">'
      +     '<div class="apm-tone-icon" aria-hidden="true">' + escapeText(iconFor(tone)) + '</div>'
      +     '<h3 class="apm-title">' + escapeText(title) + '</h3>'
      +     '<p class="apm-message">' + escapeText(message) + '</p>'
      +   '</div>'
      +   '<div class="apm-actions">'
      +     (isConfirm ? '<button type="button" class="apm-btn apm-btn--ghost" data-apm-action="cancel">' + escapeText(cancelText) + '</button>' : '')
      +     '<button type="button" class="apm-btn ' + primaryClass + '" data-apm-action="ok">' + escapeText(okText) + '</button>'
      +   '</div>'
      + '</div>';

    document.body.appendChild(root);

    return new Promise(function(resolve) {
      function close(result) {
        document.removeEventListener('keydown', onKey);
        if (root.parentNode) root.parentNode.removeChild(root);
        resolve(result);
      }
      function onKey(e) {
        if (e.key === 'Escape') close(isConfirm ? false : undefined);
        if (e.key === 'Enter') close(isConfirm ? true : undefined);
      }
      document.addEventListener('keydown', onKey);

      root.addEventListener('click', function(e) {
        var action = e.target.getAttribute && e.target.getAttribute('data-apm-action');
        if (action === 'ok') close(isConfirm ? true : undefined);
        else if (action === 'cancel') close(false);
        else if (e.target.classList && e.target.classList.contains('apm-backdrop')) close(isConfirm ? false : undefined);
      });

      setTimeout(function() {
        var btn = root.querySelector('.apm-btn--primary,.apm-btn--danger');
        if (btn) btn.focus();
      }, 30);
    });
  }

  window.apModal = {
    alert: function(message, opts) {
      opts = opts || {};
      opts.message = message;
      opts.confirm = false;
      return open(opts);
    },
    confirm: function(message, opts) {
      opts = opts || {};
      opts.message = message;
      opts.confirm = true;
      return open(opts);
    }
  };
})();
