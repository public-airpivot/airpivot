const USER_API_BASE = `${window.location.protocol}//${window.location.hostname}:14579`;

document.addEventListener('DOMContentLoaded', () => {
    // 1. 세션 스토리지에서 상품 상세 데이터 꺼내기
    const dataStr = sessionStorage.getItem('bookingData');
    if(!dataStr) { 
        alert('데이터가 없습니다.'); 
        history.back(); 
        return; 
    }
    const data = JSON.parse(dataStr);

    // 2. HTML(Thymeleaf) 브릿지에서 넘겨준 로그인 아이디 가져오기 (외부 JS 처리 방식)
    const currentLoginId = window.CURRENT_LOGIN_ID || 'GUEST';

    // 3. 화면에 데이터 렌더링 (상품명, 출발일, 금액 등)
    // 주의: 해당 ID를 가진 요소가 HTML에 존재하는지 확인 필요 (이전 코드 기준)
    const elDepartureDate = document.getElementById('ui_departure_date');
    const elPersonCount = document.getElementById('ui_person_count');
    const elPersonPrice = document.getElementById('ui_person_price');
    const elTotalPrice = document.getElementById('ui_total_price');

    if(elDepartureDate) elDepartureDate.innerText = "출발일: " + data.departure_date;
    if(elPersonCount) elPersonCount.innerText = "총 인원 (" + data.headcount + "명)";
    if(elPersonPrice) elPersonPrice.innerText = data.total_price.toLocaleString() + "원";
    if(elTotalPrice) elTotalPrice.innerText = data.total_price.toLocaleString() + "원";

    // 약관 전체동의 모달 및 체크박스 이벤트
    const checkAllBtn = document.getElementById('checkAll');
    if(checkAllBtn) {
        checkAllBtn.addEventListener('change', function(e) {
            document.querySelectorAll('.terms-chk').forEach(chk => chk.checked = e.target.checked);
        });
    }

    // 4. 예약하기(결제단계로) 버튼 이벤트
    const btnSubmitForm = document.getElementById('btnSubmitForm');
    if(btnSubmitForm) {
        btnSubmitForm.addEventListener('click', async () => {
            
            // 필수 약관 검증
            const terms = document.querySelectorAll('.terms-chk[required]');
            for(let chk of terms) {
                if(!chk.checked) {
                    alert('필수 약관에 동의해주세요.');
                    return;
                }
            }

            // 입력 필드 요소 가져오기
            const elBookerName = document.querySelector('input[name="bookerName"]');
            const elBookerPhone = document.querySelector('input[name="bookerPhone"]');
            const elBookerEmail = document.querySelector('input[name="bookerEmail"]');
            const elRequestMemo = document.querySelector('textarea[name="requestMemo"]');
            const elBranchName = document.querySelector('select[name="branchName"]');

            // 폼 데이터 수집
            const reqData = {
                departureId: data.departure_id,
                headcount: data.headcount,
                option1Qty: data.option1_qty,
                totalPrice: data.total_price,
                memberId: currentLoginId,  // 전역 변수에서 가져온 ID 세팅
                bookerName: elBookerName ? elBookerName.value : '',
                bookerPhone: elBookerPhone ? elBookerPhone.value : '',
                bookerEmail: elBookerEmail ? elBookerEmail.value : '',
                requestMemo: elRequestMemo ? elRequestMemo.value : '',
                branchName: elBranchName ? elBranchName.value : ''
            };

            if(!reqData.bookerName || !reqData.bookerPhone) {
                alert('예약자 이름과 휴대폰 번호를 확인해주세요.');
                return;
            }

            // JAR 서버(14579)로 전송
            try {
                const res = await fetch(`${USER_API_BASE}/pkg/reservations/hold`, {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify(reqData)
                });
                
                if(res.ok) {
                    const result = await res.json();
                    // 성공 시 방금 만든 예약번호를 들고 결제창으로 이동
                    location.href = '/user/pkg/payment/' + result.reservationId;
                } else {
                    const err = await res.json();
                    alert('오류: ' + (err.message || '좌석이 마감되었습니다.'));
                }
            } catch (error) {
                alert('서버 통신 중 오류가 발생했습니다.');
            }
        });
    }
});

// 모달 열기/닫기 함수 (HTML onclick 속성에서 호출하므로 전역 스코프에 노출)
window.openModal = function(id) { 
    var el = document.getElementById(id);
    if(el) el.style.display = 'flex'; 
};

window.closeModal = function(id) { 
    var el = document.getElementById(id);
    if(el) el.style.display = 'none'; 
};
