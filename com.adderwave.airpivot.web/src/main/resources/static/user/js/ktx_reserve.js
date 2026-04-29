document.addEventListener('DOMContentLoaded', function() {
    const bookingForm = document.getElementById('bookingfrm');

    bookingForm.addEventListener('submit', async function(e) {
        e.preventDefault();

        const agreeAll = document.getElementById('nmoAgreeAll');
        if (!agreeAll.checked) {
            alert("개인정보 수집 및 이용약관에 동의해주세요.");
            return;
        }

        const formData = new FormData(bookingForm);
        const userInput = Object.fromEntries(formData.entries());

        const finalData = {
            ...userInput,
			btraintype: payInfo.tripType,
            btrainno: payInfo.trainNo,
            bseatclass: payInfo.seatClass,
            bstart: payInfo.start,
            bend: payInfo.end,
            bseat: payInfo.selectedSeats,
            bgodate: payInfo.goDate,
			bgotime: payInfo.bgotime,
            bpay: payInfo.totalPrice,
            badult: payInfo.adult,
            bchild: payInfo.child,
            binfant: payInfo.infant,
            
            breturntrainno: payInfo.returnTrainNo || null,
            breturnseatclass: payInfo.returnSeatClass || null,
            breturndate: payInfo.returnDate || null,
			breturntime: payInfo.breturntime || null,
            breturnseat: payInfo.returnSelectedSeats || null
        };

        try {
            const response = await fetch(`${KTX_API_BASE}/ktx/reserve`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(finalData)
            });
			const result = await response.json();
            if (response.ok) {
                location.href = result.nextUrl; 
            } else {
                alert(result.error);
            }
        } catch (error) {
            console.log(error);
            alert("통신 중 오류가 발생했습니다.");
        }
    });
});
const KTX_API_BASE = `${window.location.protocol}//${window.location.hostname}:14580`;

