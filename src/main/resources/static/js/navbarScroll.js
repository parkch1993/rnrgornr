// src/main/resources/static/js/navbarScroll.js
window.addEventListener('scroll', () => {
  const wrapper = document.getElementById('navbar');
  const nav = wrapper.querySelector('nav');
  const triggerY = 50;

  if (window.scrollY > triggerY) {
    // fixed 상태 → z-index: 3
    wrapper.classList.remove('position-absolute', 'mt-5');
    wrapper.classList.add('position-fixed', 'z-3');
    nav.classList.replace('shadow-lg', 'shadow-sm');
  } else {
    // 원래 상태 → z-index 초기화
    wrapper.classList.remove('position-fixed', 'z-3');
    wrapper.classList.add('position-absolute', 'mt-5');
    nav.classList.replace('shadow-sm', 'shadow-lg');
  }
});
