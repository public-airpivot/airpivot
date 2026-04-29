const $ = id => document.getElementById(id);
const API_BASE = window.TOUR_API_URL + "/notices";

// 1. 전역 변수로 quill 선언 (함수 밖에서도 접근 가능하게)
let quill; 

document.addEventListener("DOMContentLoaded", () => {
  // 2. Quill 에디터 초기화
  quill = new Quill('#editor', {
    theme: 'snow',
    placeholder: '내용을 입력하세요.',
    modules: {
      toolbar: [
        ['bold', 'italic', 'underline', 'strike'],
        [{ header: [1, 2, 3, false] }],
        [{ list: 'ordered' }, { list: 'bullet' }],
        [{ color: [] }, { background: [] }],
        [{ align: [] }],
        ['link'],
        ['clean']
      ]
    }
  });

  // 3. 폼 제출 이벤트 연결 (id 확인: noticeForm)
  const noticeForm = $('noticeForm');
  if (noticeForm) {
    noticeForm.addEventListener("submit", handleSave);
  }
});

// 4. 데이터 저장 함수 (이름 오타 수정: handlesave -> handleSave)
const handleSave = async (e) => {
  e.preventDefault();
  
  try {
    // 5. 데이터 수집 (Quill 방식에 맞게 수정)
    const title = $('notice_title').value.trim();
    const author = $('notice_author').value.trim();
    const content = quill.root.innerHTML.trim(); 
    const file = $('notice_attachment').files[0];
    
    // Quill은 비어있어도 <p><br></p>를 생성하므로 체크 필요
    if (!title || !author || content === '<p><br></p>' || content === '') {
      throw new Error("제목, 글쓴이, 내용은 필수 입력입니다.");
    }
    
    // 6. FormData 조립
    const fd = new FormData();
    fd.append("title", title);
    fd.append("author", author);
    fd.append("content", content);
    if (file) fd.append("file", file);
    
    // 7. 서버로 전송 (POST)
    const res = await fetch(API_BASE, { method: "POST", body: fd });
    const data = await res.json();
        
    if (!res.ok) throw new Error(data.result || "등록 실패");

    alert(data.result);
    location.href = "/admin/notice"; 

  } catch (error) {
    console.error(error); 
    alert(error.message);
  }
};