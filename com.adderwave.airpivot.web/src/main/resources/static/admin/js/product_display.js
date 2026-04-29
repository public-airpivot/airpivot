(() => {
  function showToast(msg) {
    var t = document.getElementById('toast');
    if (!t) return;
    t.textContent = msg;
    t.classList.add('product-toast--show');
    setTimeout(function() { t.classList.remove('product-toast--show'); }, 2500);
  }

  // 검색
  var searchBtn = document.getElementById('searchBtn');
  var searchKeyword = document.getElementById('searchKeyword');
  var searchCategory = document.getElementById('searchCategory');
  var searchSort = document.getElementById('searchSort');
  var searchResultList = document.getElementById('searchResultList');

  // 초기 로딩 시 기본 리스트 표시
  doSearch();

  function doSearch() {
    var keyword = searchKeyword ? searchKeyword.value.trim() : '';
    var category = '';
    var sort = searchSort ? searchSort.value : '';

    if (DISPLAY_TYPE === 'CATEGORY' && typeof CATEGORY_NAME !== 'undefined') {
      category = CATEGORY_NAME;
    } else if (searchCategory) {
      category = searchCategory.value;
    }

    var url = '/admin/product-display/search?keyword=' + encodeURIComponent(keyword);
    if (category) url += '&category=' + encodeURIComponent(category);
    if (sort) url += '&sort=' + encodeURIComponent(sort);

    fetch(url).then(function(r) { return r.json(); }).then(function(products) {
      searchResultList.innerHTML = '';
      if (!products.length) {
        searchResultList.innerHTML = '<li class="md-empty">검색 결과가 없습니다.</li>';
        return;
      }
      products.forEach(function(p) {
        var li = document.createElement('li');
        li.className = 'md-item';
        li.innerHTML =
          (p.thumbnail ? '<div class="md-thumb"><img src="' + p.thumbnail + '" alt="" width="120" height="120" loading="lazy" /></div>' : '') +
          '<div class="md-item-main">' +
            '<span class="md-badge">' + (p.status || '') + '</span>' +
            '<div class="md-title-row"><span class="md-title">' + (p.name || '') + '</span></div>' +
            '<div class="md-tags">' +
              '<span class="md-tag md-tag--navy">' + (p.category_name || '') + '</span>' +
              (p.subtitle ? '<span class="md-tag md-tag--teal">' + p.subtitle + '</span>' : '') +
            '</div>' +
          '</div>' +
          '<button type="button" class="md-action md-action--add" data-product-id="' + p.product_id + '">추가</button>';
        searchResultList.appendChild(li);
      });

      // 추가 버튼 이벤트
      searchResultList.querySelectorAll('.md-action--add').forEach(function(btn) {
        btn.addEventListener('click', function() {
          addProduct(btn.dataset.productId);
        });
      });
    });
  }

  if (searchBtn) searchBtn.addEventListener('click', doSearch);
  if (searchKeyword) searchKeyword.addEventListener('keydown', function(e) {
    if (e.key === 'Enter') { e.preventDefault(); doSearch(); }
  });
  if (searchCategory) searchCategory.addEventListener('change', doSearch);
  if (searchSort) searchSort.addEventListener('change', doSearch);

  // 추가
  function addProduct(productId) {
    fetch('/admin/product-display/add', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ type: DISPLAY_TYPE, categoryId: CATEGORY_ID, productId: productId })
    }).then(function() {
      showToast('추천상품에 추가되었습니다.');
      setTimeout(function() { location.reload(); }, 500);
    });
  }

  // 제거
  document.querySelectorAll('.md-action--remove').forEach(function(btn) {
    btn.addEventListener('click', function() {
      var productId = btn.dataset.productId;
      fetch('/admin/product-display/remove', {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ type: DISPLAY_TYPE, categoryId: CATEGORY_ID, productId: productId })
      }).then(function() {
        showToast('추천상품에서 제거되었습니다.');
        setTimeout(function() { location.reload(); }, 500);
      });
    });
  });

  // 드래그 정렬
  var selectedList = document.getElementById('selectedList');
  if (selectedList) {
    var dragItem = null;

    selectedList.querySelectorAll('.md-item').forEach(function(item) {
      var handle = item.querySelector('.md-drag-handle');
      if (!handle) return;

      handle.addEventListener('mousedown', function() {
        dragItem = item;
        item.classList.add('md-item--dragging');
      });
    });

    selectedList.addEventListener('dragover', function(e) { e.preventDefault(); });

    document.addEventListener('mouseup', function() {
      if (!dragItem) return;
      dragItem.classList.remove('md-item--dragging');
      dragItem = null;
      saveOrder();
    });

    selectedList.addEventListener('mouseover', function(e) {
      if (!dragItem) return;
      var target = e.target.closest('.md-item');
      if (target && target !== dragItem) {
        var items = Array.from(selectedList.children);
        var dragIdx = items.indexOf(dragItem);
        var targetIdx = items.indexOf(target);
        if (dragIdx < targetIdx) {
          selectedList.insertBefore(dragItem, target.nextSibling);
        } else {
          selectedList.insertBefore(dragItem, target);
        }
      }
    });

    function saveOrder() {
      var ids = Array.from(selectedList.querySelectorAll('.md-item')).map(function(item) {
        return parseInt(item.dataset.displayId);
      });
      fetch('/admin/product-display/reorder', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ displayIds: ids })
      }).then(function() {
        showToast('순서가 저장되었습니다.');
      });
    }
  }
})();
