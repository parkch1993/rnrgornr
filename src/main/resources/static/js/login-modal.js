// src/main/resources/static/js/login-modal.js

// 1) 함수 정의
window.openLoginModal = function () {
  const modal   = document.querySelector('.login-modal');
  const overlay = document.querySelector('.login-overlay');
  if (modal)   modal.classList.add('show');
  if (overlay) overlay.classList.add('show');
  sessionStorage.setItem("redirectAfterLogin", window.location.href);
};

window.closeLoginModal = function () {
  const modal   = document.querySelector('.login-modal');
  const overlay = document.querySelector('.login-overlay');
  if (modal)   modal.classList.remove('show');
  if (overlay) overlay.classList.remove('show');
};

// 2) DOMContentLoaded 안에서 이벤트 바인딩
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.login-btn').forEach(btn => {
    btn.addEventListener('click', openLoginModal);
  });
  document.querySelectorAll('.modal-close-btn, .login-overlay').forEach(el => {
    el.addEventListener('click', closeLoginModal);
  });
});
