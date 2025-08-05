// src/main/resources/static/js/login-agree.js
document.addEventListener('DOMContentLoaded', () => {
  const agreeTermsEl   = document.getElementById("agreeTerms");
  const agreePrivacyEl = document.getElementById("agreePrivacy");
  const agreeAllEl     = document.getElementById("agreeAll");
  const registerBtn    = document.getElementById("registerBtn");

  const termsInput     = document.getElementById("agreeTermsInput");
  const privacyInput   = document.getElementById("agreePrivacyInput");

  // 상태 변경 UI 반영
  function updateSwitchUI(el, checked) {
    el.setAttribute("aria-checked", checked);
    if (checked) {
      el.classList.add("on");
    } else {
      el.classList.remove("on");
    }
  }

  function refreshState() {
    const termsOn   = termsInput.value === "true";
    const privacyOn = privacyInput.value === "true";
    const allAgreed  = termsOn && privacyOn;

    updateSwitchUI(agreeTermsEl, termsOn);
    updateSwitchUI(agreePrivacyEl, privacyOn);
    updateSwitchUI(agreeAllEl, allAgreed);

    registerBtn.disabled = !allAgreed;
    registerBtn.classList.toggle("disabled", !allAgreed);
    registerBtn.classList.toggle("enabled", allAgreed);
  }

  function toggleSingle(el, input) {
    const currentlyOn = input.value === "true";
    input.value = currentlyOn ? "false" : "true";
    refreshState();
  }

  // 개별 토글
  agreeTermsEl.addEventListener("click", () => {
    toggleSingle(agreeTermsEl, termsInput);
  });
  agreePrivacyEl.addEventListener("click", () => {
    toggleSingle(agreePrivacyEl, privacyInput);
  });

  // 전체 동의 토글
  agreeAllEl.addEventListener("click", () => {
    const allCurrentlyOn = termsInput.value === "true" && privacyInput.value === "true";
    const newState = !allCurrentlyOn;
    termsInput.value = newState ? "true" : "false";
    privacyInput.value = newState ? "true" : "false";
    refreshState();
  });

  // 초기 반영
  refreshState();
});
