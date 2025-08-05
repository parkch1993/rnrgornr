document.addEventListener("DOMContentLoaded", () => {
  // --- 유틸: CSRF 메타에서 즉시 꺼내는 함수 ---
  function getCsrf() {
    const tokenFromMeta = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const headerFromMeta = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    const token = tokenFromMeta || window._csrfToken || null;
    const header = headerFromMeta || window._csrfHeaderName || null;
    return {
      token,
      header
    };
  }


  // 댓글 삭제 팝업 (기존 HTML/CSS 기준으로 작동하게)
  const popover = document.getElementById("comment-delete-popover");
  const commentIdInput = document.getElementById("popover-comment-id");
  const postIdInput = document.getElementById("popover-post-id");
  const cancelBtn = document.getElementById("popover-cancel-btn");

  // 외부 클릭으로 닫기 (단, 내부 클릭은 무시)
  document.addEventListener("click", (e) => {
    if (!popover || popover.classList.contains("hidden")) return;
    if (!popover.contains(e.target)) {
      popover.classList.add("hidden");
    }
  });

  // 팝업 자체 클릭은 전파 막아서 외부 닫기 안 걸리게
  popover?.addEventListener("click", (e) => {
    e.stopPropagation();
  });

  // 삭제 버튼 눌렀을 때 팝업 띄우기
  document.querySelectorAll(".comment-delete-btn").forEach(btn => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation(); // 외부 클릭 핸들러가 바로 닫지 않도록
      const commentId = btn.dataset.commentId;
      const postId = btn.dataset.postId;
      if (commentIdInput) commentIdInput.value = commentId;
      if (postIdInput) postIdInput.value = postId;
      const rect = btn.getBoundingClientRect();
      if (popover) {
        popover.style.top = `${window.scrollY + rect.top}px`;
        popover.style.left = `${window.scrollX + rect.right + 8}px`;
        popover.classList.remove("hidden");
      }
    });
  });

  // 취소 클릭해서 닫기
  cancelBtn?.addEventListener("click", (e) => {
    e.stopPropagation();
    popover?.classList.add("hidden");
  });


  // --- 추천 로직 ---
  const recommendWrapper = document.querySelector(".recommend-buttons");
  if (!recommendWrapper) return;

  // context path 계산 (예: /ghg)
  function getContextPath() {
    const pathname = window.location.pathname;
    const parts = pathname.split('/');
    if (parts.length > 1 && parts[1]) {
      return '/' + parts[1];
    }
    return '';
  }
  const ctx = getContextPath();

  const postIdRaw = recommendWrapper.dataset.postId;
  const parsedPostId = parseInt(postIdRaw || "", 10);
  const currentUserId = recommendWrapper.dataset.currentUserId;
  const isAdmin = recommendWrapper.dataset.isAdmin === "true";

  const normalBtn = document.getElementById("normal-recommend-btn");
  const adminBtn = document.getElementById("admin-recommend-btn");
  const normalCountEl = document.getElementById("normal-count");
  const adminCountEl = document.getElementById("admin-count");

  // 서버가 렌더링 시 내려준 상태 (초기)
  let alreadyRecommended = recommendWrapper.dataset.alreadyRecommended === "true";
  let alreadyAdminRecommended = recommendWrapper.dataset.alreadyAdminRecommended === "true";

  async function sendRecommend(type) {
	
    if (!currentUserId) {
      alert("로그인해야 합니다.");
      return;
    }
    if (isNaN(parsedPostId)) {
      console.error("postId 파싱 실패:", postIdRaw);
      return;
    }

    const { token: csrfTokenLocal, header: csrfHeaderLocal } = getCsrf();
    if (!csrfHeaderLocal || !csrfTokenLocal) {
      console.warn("CSRF 헤더/토큰 누락:", csrfHeaderLocal, csrfTokenLocal);
      alert("보안 토큰이 없어서 추천할 수 없습니다. 새로고침 해보세요.");
      return;
    }

    const payload = { id: parsedPostId, type };
	const headers = {
	  "Content-Type": "application/json",
	  [csrfHeaderLocal]: csrfTokenLocal
	};

    let res;
    try {
      res = await fetch(`${ctx}/board/recommend`, {
        method: "POST",
        headers,
        body: JSON.stringify(payload),
        credentials: "same-origin"
      });
    } catch (e) {
      console.error("네트워크 오류:", e);
      alert("네트워크 오류가 발생했습니다.");
      return;
    }

    if (!res.ok) {
      const text = await res.text();
      console.error("추천 실패 응답:", res.status, text);
      if (res.status === 401) {
        alert("로그인해야 합니다.");
      } else if (res.status === 403) {
        alert("권한이 없습니다.");
      } else {
        alert("추천 처리에 실패했습니다.");
      }
      return;
    }

    let data;
    try {
      data = await res.json();
    } catch (e) {
      console.error("JSON 파싱 실패:", e, await res.text());
      alert("서버 응답을 처리하지 못했습니다.");
      return;
    }

    // 카운트 업데이트
    if (typeof data.recommendCount === "number" && normalCountEl) {
      normalCountEl.textContent = data.recommendCount;
    }
    if (typeof data.adminRecommendCount === "number" && adminCountEl) {
      adminCountEl.textContent = data.adminRecommendCount;
    }

    if (type === "normal") {
      if (data.alreadyRecommended) {
        alert("이미 추천하셨습니다.");
        alreadyRecommended = true;
      } else {
        alert("추천되었습니다.");
        alreadyRecommended = true;
      }
    } else if (type === "admin") {
      if (data.alreadyAdminRecommended) {
        alert("이미 관리자 추천하셨습니다.");
        alreadyAdminRecommended = true;
      } else {
        alert("관리자 추천되었습니다.");
        alreadyAdminRecommended = true;
      }
    }
  }

  normalBtn?.addEventListener("click", (e) => {
    e.preventDefault();
    if (alreadyRecommended) {
      alert("이미 추천하셨습니다.");
      return;
    }
    sendRecommend("normal");
  });

  if (isAdmin) {
    adminBtn?.addEventListener("click", (e) => {
      e.preventDefault();
      if (alreadyAdminRecommended) {
        alert("이미 관리자 추천하셨습니다.");
        return;
      }
      sendRecommend("admin");
    });
  }
});
