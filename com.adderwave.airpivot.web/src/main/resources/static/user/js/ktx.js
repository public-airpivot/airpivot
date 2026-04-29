let currentSelecting = 'start'; 
let currentTripType = 'oneway'; 

// 초기 세팅
document.addEventListener("DOMContentLoaded", () => {
    // 가는 날, 오는 날 모두 오늘 날짜로 기본 셋팅
    document.getElementById('dateInput').valueAsDate = new Date();
    document.getElementById('returnDateInput').valueAsDate = new Date();
});

// 탭 전환 (편도/왕복)
function setTab(element, type) {
    currentTripType = type;
    
    // 탭 UI 활성화/비활성화
    document.querySelectorAll('.tab').forEach(tab => tab.classList.remove('active'));
    element.classList.add('active');
    
    // 왕복일 경우 '오는 날' 입력창 표시
    const returnDateGroup = document.getElementById('returnDateGroup');
    if (type === 'round') {
        returnDateGroup.style.display = 'flex';
    } else {
        returnDateGroup.style.display = 'none';
    }
}

// 스왑 버튼 동작
function swapStations() {
    const startElem = document.getElementById('startStation');
    const endElem = document.getElementById('endStation');
    
    const temp = startElem.innerText;
    startElem.innerText = endElem.innerText;
    endElem.innerText = temp;
}

// 모달 공통 함수
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.style.display = 'flex';
    setTimeout(() => modal.classList.add('show'), 10); // 애니메이션 트리거
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.remove('show');
    setTimeout(() => modal.style.display = 'none', 300); 
}

function closeOnOutsideClick(event, modalId) {
    if (event.target.id === modalId) {
        closeModal(modalId);
    }
}

// 역 선택 모달 열기
function openStationModal(type) {
    currentSelecting = type;
    document.getElementById('stationModalTitle').innerText = (type === 'start' ? '출발역' : '도착역') + ' 선택';
    openModal('stationModal');
}

// 타임리프가 그린 버튼을 클릭했을 때 실행됨
function selectStation(stationName) {
    const startElem = document.getElementById('startStation');
    const endElem = document.getElementById('endStation');

    if (currentSelecting === 'start') {
        if(endElem.innerText === stationName) {
            alert("출발역과 도착역이 같을 수 없습니다.");
            return;
        }
        startElem.innerText = stationName;
    } else {
        if(startElem.innerText === stationName) {
            alert("출발역과 도착역이 같을 수 없습니다.");
            return;
        }
        endElem.innerText = stationName;
    }
    closeModal('stationModal');
}

// 인원 선택 로직
const counts = { adult: 1, child: 0, infant: 0 };

function openPersonModal() {
    openModal('personModal');
}

function changeCount(type, delta) {
    const newCount = counts[type] + delta;
    if (newCount < 0) return; 
    if (type === 'adult' && newCount === 0 && counts.child === 0 && counts.infant === 0) return; 
    
    counts[type] = newCount;
    document.getElementById(type + 'Count').innerText = counts[type];
}

function applyPersonCount() {
	const totalPersons = counts.adult + counts.child + counts.infant;

	if (totalPersons === 0) {
		alert('최소 1명 이상의 승객을 선택해주세요.');
		return;
	}

	if (counts.adult === 0 && counts.child === 0 && counts.infant > 0) {
		alert('유아는 단독으로 탑승할 수 없습니다. 어른이나 어린이와 함께 선택해주세요.');
		return;
	}
	
	let textParts = [];
    if (counts.adult > 0) textParts.push(`어른 ${counts.adult}명`);
    if (counts.child > 0) textParts.push(`어린이 ${counts.child}명`);
    if (counts.infant > 0) textParts.push(`유아 ${counts.infant}명`);
    
    document.getElementById('personText').innerText = textParts.join(', ');
    closeModal('personModal');
}

function searchTickets() {
    const start = document.getElementById('startStation').innerText;
    const end = document.getElementById('endStation').innerText;
    const goDate = document.getElementById('dateInput').value;
    const returnDate = document.getElementById('returnDateInput').value;

    let url = `/user/ktx-list?tripType=${currentTripType}&start=${start}&end=${end}&goDate=${goDate}&adult=${counts.adult}&child=${counts.child}&infant=${counts.infant}`;
    
    if (currentTripType === 'round') {
        url += `&returnDate=${returnDate}`;
    }

    window.location.href = url;
}

// 초기 세팅
document.addEventListener("DOMContentLoaded", () => {
    const dateInput = document.getElementById('dateInput');
    const returnDateInput = document.getElementById('returnDateInput');

    // 1. 오늘 날짜 구하기
    const today = new Date();
    
    // 2. 한 달 뒤 날짜 구하기
    const nextMonth = new Date();
    nextMonth.setMonth(today.getMonth() + 1);

    // 3. 날짜를 'YYYY-MM-DD' 형식의 텍스트로 변환하는 함수
    const formatDate = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
    };

    const todayStr = formatDate(today);
    const nextMonthStr = formatDate(nextMonth);

    // 4. 입력창에 기본값(오늘) 세팅
    dateInput.value = todayStr;
    returnDateInput.value = todayStr;

    // 5. 선택 가능한 날짜 범위(min, max) 제한
    dateInput.min = todayStr;
    dateInput.max = nextMonthStr;
    
    returnDateInput.min = todayStr;
    returnDateInput.max = nextMonthStr;

    // 6. [디테일] 가는 날을 변경하면, 오는 날의 최소 선택 가능 날짜를 '가는 날'로 변경
    dateInput.addEventListener('change', function() {
        returnDateInput.min = this.value; // 오는 날은 최소한 가는 날과 같거나 그 이후여야 함
        
        // 만약 이미 선택된 오는 날이 새로 바꾼 가는 날보다 과거라면, 오는 날을 가는 날과 똑같이 맞춰줌
        if (returnDateInput.value < this.value) {
            returnDateInput.value = this.value;
        }
    });
});