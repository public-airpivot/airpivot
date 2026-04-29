const FLIGHT_API_BASE = `${window.location.protocol}//${window.location.hostname}:14580`;

document.addEventListener('DOMContentLoaded', function() {
    
    // 탭 클릭 시 UI 전환 이벤트 (클릭한 탭 활성화)
    const tabs = document.querySelectorAll('.air-tab');
    tabs.forEach(tab => {
        tab.addEventListener('click', function() {
            tabs.forEach(t => t.classList.remove('air-tab--active'));
            this.classList.add('air-tab--active');

        });
    });

    // 2. 설정 저장 버튼 클릭 이벤트
    const saveBtn = document.querySelector('.pn-btn--primary');
    saveBtn.addEventListener('click', function() {
        
        // 현재 선택된 항공사 (예: 대한항공)
        const activeAirline = document.querySelector('.air-tab--active').innerText.trim();

        // 비수기 그룹 데이터 파싱
        const offGroup = document.querySelectorAll('.air-group')[0];
        const offInputs = offGroup.querySelectorAll('.air-row .air-input');

        // 성수기 그룹 데이터 파싱
        const peakGroup = document.querySelectorAll('.air-group')[1];
        const peakInputs = peakGroup.querySelectorAll('.air-row .air-input');
        
        // 성수기 체크된 월(ex: 1월, 2월 -> "01,02" 형태로 조립)
        const peakMonths = Array.from(peakGroup.querySelectorAll('.air-check:checked'))
            .map(cb => {
                const monthText = cb.parentElement.innerText.replace('월', '').trim();
                return monthText.padStart(2, '0'); // 한 자리 수면 앞에 0을 붙임
            }).join(',');

        // 특정일정 데이터 파싱 (10개의 달력 데이터 중 값이 있는 것만 골라냄)
        const specialDates = [];
        const scheduleRows = document.querySelectorAll('.air-schedule-row');
        scheduleRows.forEach(row => {
            const sDate = row.querySelector('input[name="startDate"]').value;
            const eDate = row.querySelector('input[name="endDate"]').value;
            const pct = row.querySelector('.air-input--pct').value;

            // 3칸이 모두 입력된 경우에만 배열에 담기
            if (sDate && eDate && pct) {
                specialDates.push({
                    startDate: sDate,
                    endDate: eDate,
                    marginRate: parseFloat(pct)
                });
            }
        });

        // 소아/유아 할인율 데이터 파싱
        const discountInputs = document.querySelectorAll('.air-discount-row .air-input');

        // 서버로 보낼 JSON 페이로드(Payload) 최종 조립
        const payload = {
            airlineName: activeAirline,
            peakMonths: peakMonths,
            offMon: parseFloat(offInputs[0].value) || 0,
            offTueThu: parseFloat(offInputs[1].value) || 0,
            offFriSat: parseFloat(offInputs[2].value) || 0,
            offSun: parseFloat(offInputs[3].value) || 0,
            peakMon: parseFloat(peakInputs[0].value) || 0,
            peakTueThu: parseFloat(peakInputs[1].value) || 0,
            peakFriSat: parseFloat(peakInputs[2].value) || 0,
            peakSun: parseFloat(peakInputs[3].value) || 0,
            childDiscount: parseFloat(discountInputs[0].value) || 0,
            infantDiscount: parseFloat(discountInputs[1].value) || 0,
            specialMarginsJson: JSON.stringify(specialDates) // JSON 객체 배열을 통째로 문자열로 변환하여 전송
        };

        // User JAR의 AdminMarginController로 POST 전송
        fetch(`${FLIGHT_API_BASE}/admin/flight/margin/save`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        })
        .then(response => {
            if (response.ok) {
                return response.text();
            }
            throw new Error('서버 통신 중 문제가 발생했습니다.');
        })
        .then(msg => {
            alert('[' + activeAirline + '] 설정이 정상적으로 저장되었습니다.');
        })
        .catch(error => {
            alert(error.message);
            console.error('Save Error:', error);
        });
    });
});
