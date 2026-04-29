let currentCols = 4;
let selectedSeatsArray = []; 
let currentDepartureTime = '';
let bookedSeatsArray = [];

(function cleanUpSession() {
    if (searchData.tripType === 'oneway') {
        sessionStorage.removeItem('goBookingInfo');
        sessionStorage.removeItem('returnBookingInfo');
    } 
    else if (searchData.tripType === 'round') {
        const goInfoStr = sessionStorage.getItem('goBookingInfo');
        if (goInfoStr) {
            const goInfo = JSON.parse(goInfoStr);
            if (goInfo.arrivalStation !== searchData.start) {
                sessionStorage.removeItem('goBookingInfo');
                sessionStorage.removeItem('returnBookingInfo');
            }
        }
    }
})();

async function openBookModal(trainNo, seatType, fidx, departureTime) {
    const modal = document.getElementById('seatModal');
    selectedSeatsArray = []; 
    currentDepartureTime = departureTime;
    document.getElementById('selectedSeatNum').innerText = '없음';

    try {
        const response = await fetch(`${KTX_API_BASE}/ktx/calculateMoney`, { 
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ fidx, adultCount: searchData.adult, childCount: searchData.child, infantCount: searchData.infant })
        });
        
        if (!response.ok) throw new Error("서버 응답 실패");
        const money = await response.json();
        
        const goInfo = sessionStorage.getItem('goBookingInfo');
        const isReturnStep = searchData.tripType === 'round' && goInfo !== null;

        const targetDate = isReturnStep ? searchData.returnDate : searchData.goDate;
        try {
            const seatRes = await fetch(`${KTX_API_BASE}/ktx/booked-seats?trainNo=${trainNo}&date=${targetDate}`);
            if(seatRes.ok) {
                bookedSeatsArray = await seatRes.json();
            } else {
                bookedSeatsArray = [];
            }
        } catch(e) {
            console.error("팔린 좌석 가져오기 실패", e);
            bookedSeatsArray = [];
        }
        
        let currentStepPrice = (seatType === '특실') ? money.totalSpecial : 
                           (seatType === '우등실') ? money.totalSuperior : money.totalStandard;

        if (isReturnStep) {
            const goData = JSON.parse(goInfo);
            document.getElementById('modalTotalPrice').innerText = (goData.price + currentStepPrice).toLocaleString() + "원 (왕복 합계)";
            
            const routeStations = document.querySelectorAll('.route-info .station');
            if(routeStations.length >= 2) {
                routeStations[0].innerText = searchData.end;   
                routeStations[1].innerText = searchData.start; 
            }
        } else {
            document.getElementById('modalTotalPrice').innerText = currentStepPrice.toLocaleString() + "원";
        }

        const stepText = isReturnStep ? " [오는 편]" : (searchData.tripType === 'round' ? " [가는 편]" : "");
        document.getElementById('seatModalTitle').innerHTML = `${trainNo} 좌석 선택 <span style='color:#0A327B;'>${stepText}</span>`;
        
        if (isReturnStep) {
            document.getElementById('seatModalTitle').innerHTML += ` <button type="button" onclick="resetRoundTrip()" style="font-size:11px; cursor:pointer;">🔄 다시선택</button>`;
        }
        
        document.getElementById('seatClassText').innerText = seatType;
        
        let coaches = [];
        if (seatType === '특실') {
            currentCols = 3; coaches = [2, 3, 4, 5]; 
        } else if (seatType === '우등실') {
            currentCols = 3; coaches = [1]; 
        } else { 
            currentCols = 4;
            coaches = (money.totalSpecial > 0) ? [1, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17] : [2, 3, 4, 5, 6, 7, 8];
        }

        const tabContainer = document.getElementById('coachTabs');
        tabContainer.innerHTML = '';
        coaches.forEach((num, index) => {
            const tab = document.createElement('div');
            tab.className = `coach-tab ${index === 0 ? 'active' : ''}`;
            tab.innerText = num + "호차";
            tab.onclick = () => {
                document.querySelectorAll('.coach-tab').forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                drawSeats(currentCols, num);
            };
            tabContainer.appendChild(tab);
        });

        drawSeats(currentCols, coaches[0]);
        modal.style.display = 'flex';

    } catch (e) { console.error(e); }
}

function drawSeats(cols, coachNum) {
    const container = document.getElementById('seatMapContainer');
    container.innerHTML = ''; 
    const alphabet = ['A', 'B', 'C', 'D'];
    for (let i = 1; i <= 8; i++) { 
        const row = document.createElement('div');
        row.style.cssText = "display:flex; justify-content:center; margin-bottom:10px;";
        for (let j = 0; j < cols; j++) {
            if ((cols === 4 && j === 2) || (cols === 3 && j === 1)) {
                const aisle = document.createElement('div');
                aisle.style.width = "30px";
                row.appendChild(aisle);
            }
            const btn = document.createElement('button');
            btn.className = 'seat-btn'; 
            const seatId = i + alphabet[j];
            const fullSeatName = `${coachNum}호차 ${seatId}`; 
            btn.innerText = seatId;

            if (bookedSeatsArray.includes(fullSeatName)) {
                btn.disabled = true;
                btn.style.backgroundColor = "#e0e0e0";
                btn.style.color = "#aaa";
                btn.style.cursor = "not-allowed";
                btn.style.textDecoration = "line-through";
            } else {
                if (selectedSeatsArray.includes(fullSeatName)) btn.classList.add('active');
                btn.onclick = function() { selectSeat(this, fullSeatName); };
            }

            row.appendChild(btn);
        }
        container.appendChild(row);
    }
}

function selectSeat(btn, fullSeatName) {
    const total = searchData.adult + searchData.child + searchData.infant;
    if (btn.classList.contains('active')) {
        btn.classList.remove('active');
        selectedSeatsArray = selectedSeatsArray.filter(seat => seat !== fullSeatName);
    } else if (selectedSeatsArray.length < total) {
        btn.classList.add('active');
        selectedSeatsArray.push(fullSeatName);
    } else { alert(`총 ${total}명까지 선택 가능합니다.`); }
    document.getElementById('selectedSeatNum').innerText = selectedSeatsArray.join(', ') || '없음';
}

function closeModal(id) { document.getElementById(id).style.display = 'none'; }

async function goToPayment() { 
    const total = searchData.adult + searchData.child + searchData.infant;
    if (selectedSeatsArray.length < total) { 
        alert("좌석을 모두 선택해주세요."); 
        return; 
    }

    if (searchData.tripType === 'oneway') {
        sessionStorage.removeItem('goBookingInfo');
        sessionStorage.removeItem('returnBookingInfo');
    }

    const goInfoStr = sessionStorage.getItem('goBookingInfo');
    let goInfo = goInfoStr ? JSON.parse(goInfoStr) : null;

    if (goInfo && goInfo.arrivalStation !== searchData.start) {
        sessionStorage.removeItem('goBookingInfo');
        sessionStorage.removeItem('returnBookingInfo');
        goInfo = null;
    }

    const rawPriceText = document.getElementById('modalTotalPrice').innerText.split(' ')[0];
    let currentPrice = parseInt(rawPriceText.replace(/[^0-9]/g, ''));
    
    const fullTitle = document.getElementById('seatModalTitle').innerText;
    const extractedTrainNo = fullTitle.split(' 좌석')[0].trim(); 

    const currentBookingInfo = {
        trainNo: extractedTrainNo, 
        seatClass: document.getElementById('seatClassText').innerText,
        seats: [...selectedSeatsArray], 
        price: currentPrice,
        departureStation: searchData.start,
        arrivalStation: searchData.end,
        departureTime: currentDepartureTime,
        date: searchData.goDate 
    };
	
	try {
	        await fetch(`${KTX_API_BASE}/ktx/temp-hold`, {
	            method: 'POST',
	            headers: { 'Content-Type': 'application/json' },
	            body: JSON.stringify({
	                btrainno: currentBookingInfo.trainNo,
	                bgodate: currentBookingInfo.date,
	                bseat: currentBookingInfo.seats.join(',')
	            })
	        });
	    } catch(e) {
	        console.error("좌석 선점 요청 실패", e);
	    }

    if (searchData.tripType === 'round') {
        if (!goInfo) {
            sessionStorage.setItem('goBookingInfo', JSON.stringify(currentBookingInfo));
            location.href = `/user/ktx-list?start=${searchData.end}&end=${searchData.start}&goDate=${searchData.returnDate}&tripType=round&adult=${searchData.adult}&child=${searchData.child}&infant=${searchData.infant}&returnDate=${searchData.returnDate}`;
            return; 
        } else {
            sessionStorage.setItem('returnBookingInfo', JSON.stringify(currentBookingInfo));
        }
    } else { 
        sessionStorage.setItem('goBookingInfo', JSON.stringify(currentBookingInfo)); 
    }

    const finalGoInfo = JSON.parse(sessionStorage.getItem('goBookingInfo'));
    const finalReturnInfo = JSON.parse(sessionStorage.getItem('returnBookingInfo'));
    
    let payUrl = "/user/ktx-reserve";
    
    payUrl += `?tripType=${searchData.tripType}&start=${encodeURIComponent(finalGoInfo.departureStation)}&end=${encodeURIComponent(finalGoInfo.arrivalStation)}`;
    payUrl += `&goDate=${finalGoInfo.date}`;
    payUrl += `&bgotime=${encodeURIComponent(finalGoInfo.departureTime)}`; 
    
    payUrl += `&adult=${searchData.adult}&child=${searchData.child}&infant=${searchData.infant}`;
    payUrl += `&trainNo=${encodeURIComponent(finalGoInfo.trainNo)}&seatClass=${encodeURIComponent(finalGoInfo.seatClass)}&selectedSeats=${encodeURIComponent(finalGoInfo.seats.join(','))}&totalPrice=${currentPrice}`;

    if (searchData.tripType === 'round' && finalReturnInfo) {
        payUrl += `&returnTrainNo=${encodeURIComponent(finalReturnInfo.trainNo)}&returnSeatClass=${encodeURIComponent(finalReturnInfo.seatClass)}&returnSelectedSeats=${encodeURIComponent(finalReturnInfo.seats.join(','))}`;
        payUrl += `&returnDate=${finalReturnInfo.date}`; 
        payUrl += `&breturntime=${encodeURIComponent(finalReturnInfo.departureTime)}`;
    }

    location.href = payUrl; 
}

function resetRoundTrip() {
    sessionStorage.clear();
    location.reload();
}
function selectExtra(type) { alert(type + " 선택됨"); }

// 자유석 결제 함수
async function directBook(trainNo, seatType, fidx, departureTime) {
    const total = searchData.adult + searchData.child + searchData.infant;

    try {
        const response = await fetch(`${KTX_API_BASE}/ktx/calculateMoney`, { 
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ fidx, adultCount: searchData.adult, childCount: searchData.child, infantCount: searchData.infant })
        });
        if (!response.ok) throw new Error("서버 응답 실패");
        const money = await response.json();
        
        let currentPrice = money.totalFreeSeat;

        if (searchData.tripType === 'oneway') {
            sessionStorage.removeItem('goBookingInfo');
            sessionStorage.removeItem('returnBookingInfo');
        }

        const goInfoStr = sessionStorage.getItem('goBookingInfo');
        let goInfo = goInfoStr ? JSON.parse(goInfoStr) : null;

        if (goInfo && goInfo.arrivalStation !== searchData.start) {
            sessionStorage.removeItem('goBookingInfo');
            sessionStorage.removeItem('returnBookingInfo');
            goInfo = null;
        }

        if (searchData.tripType === 'round' && goInfo) {
            currentPrice = goInfo.price + currentPrice;
        }

        const dummySeats = Array(total).fill('자유석');

        const currentBookingInfo = {
            trainNo: trainNo, 
            seatClass: '자유석',
            seats: dummySeats, 
            price: currentPrice,
            departureStation: searchData.start,
            arrivalStation: searchData.end,
            departureTime: departureTime,
            date: searchData.goDate 
        };

        if (searchData.tripType === 'round') {
            if (!goInfo) {
                sessionStorage.setItem('goBookingInfo', JSON.stringify(currentBookingInfo));
                alert(`가는 편(자유석) 선택 완료! 오는 편 여정을 조회합니다.`);
                location.href = `/user/ktx-list?start=${searchData.end}&end=${searchData.start}&goDate=${searchData.returnDate}&tripType=round&adult=${searchData.adult}&child=${searchData.child}&infant=${searchData.infant}&returnDate=${searchData.returnDate}`;
                return; 
            } else {
                sessionStorage.setItem('returnBookingInfo', JSON.stringify(currentBookingInfo));
            }
        } else { 
            sessionStorage.setItem('goBookingInfo', JSON.stringify(currentBookingInfo)); 
        }

        const finalGoInfo = JSON.parse(sessionStorage.getItem('goBookingInfo'));
        const finalReturnInfo = JSON.parse(sessionStorage.getItem('returnBookingInfo'));
        
        let payUrl = "/user/ktx-reserve";
        
        payUrl += `?tripType=${searchData.tripType}&start=${encodeURIComponent(finalGoInfo.departureStation)}&end=${encodeURIComponent(finalGoInfo.arrivalStation)}`;
        payUrl += `&goDate=${finalGoInfo.date}`;
        payUrl += `&bgotime=${encodeURIComponent(finalGoInfo.departureTime)}`;
        
        payUrl += `&adult=${searchData.adult}&child=${searchData.child}&infant=${searchData.infant}`;
        payUrl += `&trainNo=${encodeURIComponent(finalGoInfo.trainNo)}&seatClass=${encodeURIComponent(finalGoInfo.seatClass)}&selectedSeats=${encodeURIComponent(finalGoInfo.seats.join(','))}&totalPrice=${currentPrice}`;

        if (searchData.tripType === 'round' && finalReturnInfo) {
            payUrl += `&returnTrainNo=${encodeURIComponent(finalReturnInfo.trainNo)}&returnSeatClass=${encodeURIComponent(finalReturnInfo.seatClass)}&returnSelectedSeats=${encodeURIComponent(finalReturnInfo.seats.join(','))}`;
            payUrl += `&returnDate=${finalReturnInfo.date}`;
            payUrl += `&breturntime=${encodeURIComponent(finalReturnInfo.departureTime)}`;
        }

        location.href = payUrl; 

    } catch (e) {
        console.error(e);
        alert("예매 처리 중 오류가 발생했습니다.");
    }
}
const KTX_API_BASE = `${window.location.protocol}//${window.location.hostname}:14580`;

