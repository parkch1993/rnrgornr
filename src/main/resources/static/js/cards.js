document.addEventListener("DOMContentLoaded", () => {
  const cards = document.querySelectorAll(".card");
  cards.forEach((card, i) => {
    setTimeout(() => {
      // reflow 강제: 이전 상태를 확실히 반영하게 해서 animation이 동작하도록
      void card.offsetWidth;
      card.classList.add("animate");
    }, i * 100);
  });
});
