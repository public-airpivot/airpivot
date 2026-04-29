/**
 * 관리자 대시보드 — KPI 카드와 하단 요약 표를 실시간 데이터로 채운다.
 * GET /api/admin/dashboard/summary 응답 JSON:
 *  {
 *    newReservations, canceledReservations, expiringProducts,
 *    newMembers, unansweredQa, pendingEstimates
 *  }
 */
(function () {
  var KPI_MAP = {
    kpiTotalNewReservations:  'totalNewReservations',
    kpiNewPackage:            'newReservations',
    kpiNewHotel:              'hotelReservations',
    kpiNewAir:                'airReservations',
    kpiNewKtx:                'ktxReservations',
    kpiExpiringProducts:      'expiringProducts',
    kpiNewMembers:            'newMembers',
    kpiUnansweredQa:          'unansweredQa',
    kpiPendingEstimates:      'pendingEstimates'
  };

  function setUpdatedTime() {
    var el = document.getElementById('updatedAt');
    if (!el) return;
    el.textContent = '업데이트: ' + new Date().toLocaleString('ko-KR');
  }

  function bindCards(data) {
    Object.keys(KPI_MAP).forEach(function (id) {
      var el = document.getElementById(id);
      if (!el) return;
      var value = data[KPI_MAP[id]];
      el.textContent = (typeof value === 'number') ? value.toLocaleString('ko-KR') : '0';
    });
  }

  function bindSummary(data) {
    var rows = {
      reservation: (data.totalNewReservations || 0) + (data.canceledReservations || 0),
      qa: data.unansweredQa || 0,
      estimate: data.pendingEstimates || 0
    };
    Object.keys(rows).forEach(function (key) {
      var cell = document.querySelector('#summaryTable tr[data-row="' + key + '"] .summary-count');
      if (cell) cell.textContent = rows[key].toLocaleString('ko-KR');
    });
  }

  function showFallback() {
    // 네트워크 실패 시 — 숫자는 0, 안내는 안 띄움 (조용한 실패)
    var zeros = {
      totalNewReservations: 0, newReservations: 0,
      hotelReservations: 0, airReservations: 0, ktxReservations: 0,
      canceledReservations: 0, expiringProducts: 0,
      newMembers: 0, unansweredQa: 0, pendingEstimates: 0
    };
    bindCards(zeros);
    bindSummary(zeros);
  }

  function loadSummary() {
    fetch('/api/admin/dashboard/summary', { credentials: 'same-origin' })
      .then(function (r) {
        if (!r.ok) throw new Error('status ' + r.status);
        return r.json();
      })
      .then(function (data) {
        if (!data || typeof data !== 'object') { showFallback(); return; }
        bindCards(data);
        bindSummary(data);
        setUpdatedTime();
      })
      .catch(function () { showFallback(); setUpdatedTime(); });
  }

  // ============ Chart.js 기반 그래프 ============
  var trendsChart = null;
  var statusChart = null;

  function renderTrends(data) {
    var canvas = document.getElementById('trendsChart');
    if (!canvas || typeof Chart === 'undefined') return;
    var labels = (data && data.days) || [];
    var newCnt = (data && data.newCnt) || [];
    var canceled = (data && data.canceled) || [];
    if (trendsChart) { trendsChart.destroy(); trendsChart = null; }
    trendsChart = new Chart(canvas.getContext('2d'), {
      type: 'line',
      data: {
        labels: labels,
        datasets: [
          {
            label: '신규 예약',
            data: newCnt,
            borderColor: '#5E3D96',
            backgroundColor: 'rgba(94,61,150,0.12)',
            fill: true,
            tension: 0.3,
            pointRadius: 3,
            pointBackgroundColor: '#5E3D96',
            borderWidth: 2
          },
          {
            label: '취소 예약',
            data: canceled,
            borderColor: '#D9536E',
            backgroundColor: 'rgba(217,83,110,0.10)',
            fill: true,
            tension: 0.3,
            pointRadius: 3,
            pointBackgroundColor: '#D9536E',
            borderWidth: 2
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: { position: 'top', labels: { font: { size: 12, weight: '700' }, color: '#1A0F36' } },
          tooltip: { backgroundColor: '#1A0F36', titleFont: { weight: '800' } }
        },
        scales: {
          x: { grid: { display: false }, ticks: { color: '#6f677f' } },
          y: { beginAtZero: true, ticks: { precision: 0, color: '#6f677f' }, grid: { color: '#f0eaf6' } }
        }
      }
    });
  }

  function renderStatus(data) {
    var canvas = document.getElementById('statusChart');
    if (!canvas || typeof Chart === 'undefined') return;
    var labels = (data && data.labels) || [];
    var values = (data && data.values) || [];
    var palette = ['#5E3D96', '#8B6BC7', '#D9536E', '#F59E0B', '#2B6BC0', '#00B894', '#B93F5A', '#4C307D'];
    var colors = labels.map(function (_, i) { return palette[i % palette.length]; });
    if (statusChart) { statusChart.destroy(); statusChart = null; }
    statusChart = new Chart(canvas.getContext('2d'), {
      type: 'doughnut',
      data: {
        labels: labels,
        datasets: [{
          data: values,
          backgroundColor: colors,
          borderColor: '#fff',
          borderWidth: 2,
          hoverOffset: 8
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'right', labels: { font: { size: 12, weight: '600' }, color: '#1A0F36', boxWidth: 14 } },
          tooltip: {
            backgroundColor: '#1A0F36',
            titleFont: { weight: '800' },
            callbacks: {
              label: function (ctx) {
                var total = ctx.dataset.data.reduce(function (a, b) { return a + b; }, 0);
                var v = ctx.parsed;
                var pct = total > 0 ? Math.round(v / total * 100) : 0;
                return ctx.label + ': ' + v.toLocaleString('ko-KR') + '건 (' + pct + '%)';
              }
            }
          }
        },
        cutout: '58%'
      }
    });
  }

  function loadTrends() {
    fetch('/api/admin/dashboard/trends?days=7', { credentials: 'same-origin' })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (data) { if (data) renderTrends(data); })
      .catch(function () {});
  }

  function loadStatusDistribution() {
    fetch('/api/admin/dashboard/status-distribution?days=30', { credentials: 'same-origin' })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (data) { if (data) renderStatus(data); })
      .catch(function () {});
  }

  function escapeHtml(v) {
    return String(v == null ? '' : v)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  function renderFeedList(ulId, items, buildItem, emptyMsg) {
    var ul = document.getElementById(ulId);
    if (!ul) return;
    if (!Array.isArray(items) || items.length === 0) {
      ul.innerHTML = '<li class="feed-empty">' + escapeHtml(emptyMsg) + '</li>';
      return;
    }
    ul.innerHTML = items.map(buildItem).join('');
  }

  function feedItemHtml(href, title, meta) {
    return '<li class="feed-item">' +
             '<a href="' + escapeHtml(href) + '" class="feed-link">' +
               '<span class="feed-title">' + title + '</span>' +
               '<span class="feed-meta">' + meta + '</span>' +
             '</a>' +
           '</li>';
  }

  function renderFeed(data) {
    if (!data) data = {};
    renderFeedList('feedQa', data.qa, function (q) {
      return feedItemHtml('/admin/qa', escapeHtml(q.title || '(제목 없음)'),
        '<span class="feed-sub">' + escapeHtml(q.writer || '') + '</span> · ' + escapeHtml(q.qdate || ''));
    }, '미답변 문의가 없습니다.');

    renderFeedList('feedEstimates', data.estimates, function (e) {
      var customer = escapeHtml(e.customerName || '고객');
      var type = e.travelType ? ' <span class="feed-sub">' + escapeHtml(e.travelType) + '</span>' : '';
      return feedItemHtml('/admin/estimate/list', customer + type, escapeHtml(e.regDate || ''));
    }, '등록된 견적 요청이 없습니다.');

    renderFeedList('feedPackages', data.packages, function (p) {
      var title = escapeHtml(p.productName || p.reservationCode || '상품');
      var meta = '<span class="feed-sub">' + escapeHtml(p.reserverName || '') + '</span>';
      if (p.status) meta += ' · ' + escapeHtml(p.status);
      if (p.createdAt) meta += ' · ' + escapeHtml(p.createdAt);
      return feedItemHtml('/admin/package-reservations', title, meta);
    }, '등록된 패키지 예약이 없습니다.');

    renderFeedList('feedHotels', data.hotels, function (h) {
      var title = escapeHtml(h.hotelName || h.bookingNo || '호텔');
      var meta = '<span class="feed-sub">' + escapeHtml(h.guestName || '') + '</span>';
      if (h.status) meta += ' · ' + escapeHtml(h.status);
      if (h.createdAt) meta += ' · ' + escapeHtml(h.createdAt);
      return feedItemHtml('/admin/hotel-bookings', title, meta);
    }, '등록된 호텔 예약이 없습니다.');

    renderFeedList('feedMembers', data.members, function (m) {
      var name = escapeHtml(m.name || m.id || '회원');
      var id = m.id ? '@' + escapeHtml(m.id) : '';
      return feedItemHtml('/admin/member', name + (id ? ' <span class="feed-sub">' + id + '</span>' : ''), escapeHtml(m.joinDate || ''));
    }, '신규 가입한 회원이 없습니다.');

    renderFeedList('feedNotices', data.notices, function (n) {
      var no = n.noticeNo != null ? n.noticeNo : '';
      var href = no !== '' ? '/admin/notice-edit/' + encodeURIComponent(no) : '/admin/notice';
      return feedItemHtml(href, escapeHtml(n.title || '(제목 없음)'), escapeHtml(n.regDate || ''));
    }, '등록된 공지사항이 없습니다.');
  }

  function loadRecentFeed() {
    fetch('/api/admin/dashboard/recent-feed?limit=4', { credentials: 'same-origin' })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (data) { renderFeed(data); })
      .catch(function () { renderFeed({}); });
  }

  document.addEventListener('DOMContentLoaded', function () {
    loadSummary();
    loadTrends();
    loadStatusDistribution();
    loadRecentFeed();
  });
})();
