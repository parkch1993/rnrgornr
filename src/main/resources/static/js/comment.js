document.addEventListener('DOMContentLoaded', function () {
  // contextPath가 서버에서 안 내려오면 자동 추출 (예: /ghg/board/.. 기준)
  const contextPath = window.__CONTEXT_PATH__ || (() => {
    const parts = window.location.pathname.split('/');
    return parts.length > 1 ? '/' + parts[1] : '';
  })();

  const deleteButtons = document.querySelectorAll('.comment-delete-btn');
  const modal = document.getElementById('guest-comment-delete-modal');
  const modalForm = document.getElementById('guest-delete-form');
  const closeBtn = document.querySelector('.modal-close');
  const cancelBtn = document.getElementById('modal-cancel-btn');

  // CSRF info from meta fallback
  function getCsrfFields() {
    const tokenName = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') ||
                      window._csrfHeaderName || '';
    const tokenValue = document.querySelector('meta[name="_csrf"]')?.getAttribute('content') ||
                       window._csrfToken || '';
    // Thymeleaf uses parameterName/token; for header-style we may need both
    const paramName = document.querySelector('meta[name="_csrf_parameterName"]')?.getAttribute('content');
    // Fallback: derive from header name (e.g., X-CSRF-TOKEN) to parameterName if needed
    return {
      headerName: tokenName,
      token: tokenValue,
      parameterName: paramName || (tokenName === 'X-CSRF-TOKEN' ? '_csrf' : '_csrf')
    };
  }

  deleteButtons.forEach(btn => {
    btn.addEventListener('click', function () {
      const isGuest = btn.dataset.isGuest === 'true';
      const commentId = btn.dataset.commentId;
      const postId = btn.dataset.postId;

      if (isGuest) {
        // 비회원인 경우 모달 띄움, 값 채우기
        document.getElementById('modal-comment-id').value = commentId;
        document.getElementById('modal-post-id').value = postId;
        modal.classList.remove('hidden');
        // 포커스 강제 (접근성)
        modal.querySelector('input[name="guest_password"]')?.focus();
      } else {
        // 회원은 동적 form + CSRF 포함해서 제출
        const form = document.createElement('form');
        form.method = 'post';
        form.action = `${contextPath}/board/comment-delete`;

        // comment_id
        const cid = document.createElement('input');
        cid.type = 'hidden';
        cid.name = 'comment_id';
        cid.value = commentId;
        form.appendChild(cid);

        // post_id
        const pid = document.createElement('input');
        pid.type = 'hidden';
        pid.name = 'post_id';
        pid.value = postId;
        form.appendChild(pid);

        // CSRF (Thymeleaf가 meta와 window 변수 둘 다 채워줬다는 전제)
        const csrf = getCsrfFields();
        if (csrf.parameterName && csrf.token) {
          const csrfInput = document.createElement('input');
          csrfInput.type = 'hidden';
          csrfInput.name = csrf.parameterName;
          csrfInput.value = csrf.token;
          form.appendChild(csrfInput);
        }

        document.body.appendChild(form);
        form.submit();
      }
    });
  });

  // 모달 닫기
  closeBtn?.addEventListener('click', () => {
    modal.classList.add('hidden');
  });
  cancelBtn?.addEventListener('click', () => {
    modal.classList.add('hidden');
  });

  // 비회원 모달 폼 제출 시 검증
  modalForm?.addEventListener('submit', function (e) {
    const pwd = modalForm.querySelector('input[name="guest_password"]')?.value;
    if (!pwd || pwd.trim() === '') {
      e.preventDefault();
      alert('비밀번호를 입력해 주세요.');
      return;
    }
    // CSRF hidden input이 폼에 없으면 자동 삽입 (Thymeleaf가 넣었다면 생략 가능)
    const csrf = getCsrfFields();
    if (csrf.parameterName && csrf.token) {
      if (!modalForm.querySelector(`input[name="${csrf.parameterName}"]`)) {
        const csrfInput = document.createElement('input');
        csrfInput.type = 'hidden';
        csrfInput.name = csrf.parameterName;
        csrfInput.value = csrf.token;
        modalForm.appendChild(csrfInput);
      }
    }
  });
});
