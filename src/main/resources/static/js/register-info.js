document.addEventListener("DOMContentLoaded", () => {
  function setError(el, errorDivId, message) {
    if (el) el.classList.add("is-invalid");
    const err = document.getElementById(errorDivId);
    if (err) {
      err.textContent = message;
      err.style.display = "block";
    }
  }
  function clearError(el, errorDivId) {
    if (el) el.classList.remove("is-invalid");
    const err = document.getElementById(errorDivId);
    if (err) err.style.display = "none";
  }

  let isUserIdAvailable = false;
  let isNicknameAvailable = false;

  const userIdEl = document.getElementById("userId");
  const nicknameEl = document.getElementById("nickname");
  const passwordEl = document.getElementById("password");
  const passwordConfirmEl = document.getElementById("passwordConfirm");
  const nameEl = document.getElementById("name");
  const emailEl = document.getElementById("email");
  const phoneEl = document.getElementById("phone");
  const addressEl = document.getElementById("address");
  const referralEl = document.getElementById("referral");
  let referralCustomEl = document.getElementById("referralCustom");
  const registerBtn = document.getElementById("registerBtn");
  const registerForm = document.getElementById("registerForm");

  function updateRegisterButton() {
    if (!registerBtn) return;

    const userId = userIdEl ? userIdEl.value.trim() : "";
    const password = passwordEl ? passwordEl.value : "";
    const passwordConfirm = passwordConfirmEl ? passwordConfirmEl.value : "";
    const name = nameEl ? nameEl.value.trim() : "";
    const nickname = nicknameEl ? nicknameEl.value.trim() : "";
    const email = emailEl ? emailEl.value.trim() : "";
    const phone = phoneEl ? phoneEl.value.trim() : "";
    const address = addressEl ? addressEl.value.trim() : "";
    const referral = referralEl ? referralEl.value : "";
    const referralCustom = referralCustomEl ? referralCustomEl.value.trim() : "";

    const pwFormatValid = /^(?=.*[A-Za-z])(?=.*\d).{4,}$/.test(password);
    const pwMatchValid = password === passwordConfirm;

    const valid =
      /^[A-Za-z0-9]{3,}$/.test(userId) &&
      pwFormatValid &&
      pwMatchValid &&
      name &&
      nickname &&
      /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) &&
      phone &&
      address &&
      referral &&
      (referral !== "직접입력" || referralCustom) &&
      isUserIdAvailable &&
      isNicknameAvailable;

    if (valid) {
      registerBtn.classList.remove("disabled");
      registerBtn.disabled = false;
    } else {
      registerBtn.classList.add("disabled");
      registerBtn.disabled = true;
    }
  }

  // 아이디: blur 시 형식 검사 + 중복 체크
  if (userIdEl) {
    function validUserIdFormat(v) {
      return /^[A-Za-z0-9]{3,}$/.test(v);
    }

    userIdEl.addEventListener("input", () => {
      // 입력 도중엔 에러만 제거, 검사 안 함
      clearError(userIdEl, "userIdError");
      isUserIdAvailable = false;
      updateRegisterButton();
    });

    userIdEl.addEventListener("blur", () => {
      const val = userIdEl.value.trim();
      clearError(userIdEl, "userIdError");

      if (!validUserIdFormat(val)) {
        setError(userIdEl, "userIdError", "아이디는 영문과 숫자 조합, 3자 이상이어야 합니다.");
        isUserIdAvailable = false;
        updateRegisterButton();
        return;
      }

      // 중복 체크
      fetch(`/ghg/login/check-duplicate?type=user_id&value=${encodeURIComponent(val)}`)
        .then(res => res.text())
        .then(text => {
          if (text.trim() === "duplicate") {
            setError(userIdEl, "userIdError", "이미 사용중인 아이디입니다.");
            isUserIdAvailable = false;
          } else {
            clearError(userIdEl, "userIdError");
            isUserIdAvailable = true;
          }
          updateRegisterButton();
        });
    });
  }

  // 닉네임: blur 시 형식 검사 + 중복 체크
  if (nicknameEl) {
    function validNicknameFormat(v) {
      return /^[가-힣a-zA-Z0-9]{1,10}$/.test(v);
    }

    nicknameEl.addEventListener("input", () => {
      clearError(nicknameEl, "nicknameError");
      isNicknameAvailable = false;
      updateRegisterButton();
    });

    nicknameEl.addEventListener("blur", () => {
      const val = nicknameEl.value.trim();
      clearError(nicknameEl, "nicknameError");

      if (!validNicknameFormat(val)) {
        setError(nicknameEl, "nicknameError", "닉네임은 1~10자, 한글/영문/숫자만 사용 가능합니다.");
        isNicknameAvailable = false;
        updateRegisterButton();
        return;
      }

      fetch(`/ghg/login/check-duplicate?type=nickname&value=${encodeURIComponent(val)}`)
        .then(res => res.text())
        .then(text => {
          if (text.trim() === "duplicate") {
            setError(nicknameEl, "nicknameError", "이미 사용중인 닉네임입니다.");
            isNicknameAvailable = false;
          } else {
            clearError(nicknameEl, "nicknameError");
            isNicknameAvailable = true;
          }
          updateRegisterButton();
        });
    });
  }

  // 비밀번호 / 확인
  if (passwordEl) {
    passwordEl.addEventListener("blur", () => {
      const pw = passwordEl.value;
      const formatValid = /^(?=.*[A-Za-z])(?=.*\d).{4,}$/.test(pw);
      if (!formatValid) {
        setError(passwordEl, "passwordFormatError", "영문+숫자 포함 4자 이상이어야 합니다.");
      } else {
        clearError(passwordEl, "passwordFormatError");
      }

      if (passwordConfirmEl) {
        const matchValid = pw === passwordConfirmEl.value;
        if (!matchValid || !formatValid) {
          setError(passwordConfirmEl, "passwordMatchError", "비밀번호와 일치해야 합니다.");
        } else {
          clearError(passwordConfirmEl, "passwordMatchError");
        }
      }
      updateRegisterButton();
    });
  }
  if (passwordConfirmEl) {
    passwordConfirmEl.addEventListener("blur", () => {
      const pw = passwordEl ? passwordEl.value : "";
      const confirm = passwordConfirmEl.value;
      const formatValid = /^(?=.*[A-Za-z])(?=.*\d).{4,}$/.test(pw);
      const matchValid = pw === confirm;
      if (!matchValid || !formatValid) {
        setError(passwordConfirmEl, "passwordMatchError", "비밀번호와 일치해야 합니다.");
      } else {
        clearError(passwordConfirmEl, "passwordMatchError");
      }
      updateRegisterButton();
    });
  }

  // 이름
  if (nameEl) {
    nameEl.addEventListener("blur", () => {
      const filled = nameEl.value.trim() !== "";
      if (!filled) {
        setError(nameEl, "nameError", "이름을 입력해 주세요.");
      } else {
        clearError(nameEl, "nameError");
      }
      updateRegisterButton();
    });
  }

  // 이메일
  if (emailEl) {
    emailEl.addEventListener("blur", () => {
      const ok = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailEl.value);
      if (!ok) {
        setError(emailEl, "emailError", "유효한 이메일 주소를 입력해 주세요.");
      } else {
        clearError(emailEl, "emailError");
      }
      updateRegisterButton();
    });
  }

  // 휴대폰
  if (phoneEl) {
    phoneEl.addEventListener("blur", () => {
      const val = phoneEl.value.trim();
      const empty = val === "";
      const validFormat = /^01[0-9]{1}-?[0-9]{3,4}-?[0-9]{4}$/.test(val);

      if (empty) {
        setError(phoneEl, "phoneErrorEmpty", "휴대폰 번호를 입력해 주세요.");
      } else {
        clearError(phoneEl, "phoneErrorEmpty");
      }

      if (!empty && !validFormat) {
        setError(phoneEl, "phoneErrorFormat", "유효한 휴대폰 번호 형식이 아닙니다.");
      } else {
        clearError(phoneEl, "phoneErrorFormat");
      }
      updateRegisterButton();
    });
  }

  // 주소
  if (addressEl) {
    addressEl.addEventListener("blur", () => {
      const filled = addressEl.value.trim() !== "";
      if (!filled) {
        setError(addressEl, "addressError", "주소를 입력해 주세요.");
      } else {
        clearError(addressEl, "addressError");
      }
      updateRegisterButton();
    });
  }

  // 유입경로
  if (referralEl) {
    referralEl.addEventListener("change", () => {
      const val = referralEl.value;
      if (!val) {
        setError(referralEl, "referralError", "유입경로를 선택해 주세요.");
      } else {
        clearError(referralEl, "referralError");
      }

      const customWrapper = document.getElementById("referralCustomWrapper");
      if (val === "직접입력") {
        if (customWrapper) customWrapper.style.display = "block";
      } else {
        if (customWrapper) customWrapper.style.display = "none";
        clearError(null, "referralCustomError");
      }

      referralCustomEl = document.getElementById("referralCustom");
      if (referralCustomEl) {
        referralCustomEl.addEventListener("blur", () => {
          if (val === "직접입력") {
            const rcVal = referralCustomEl.value.trim();
            if (!rcVal) {
              setError(referralCustomEl, "referralCustomError", "유입경로를 직접 입력해 주세요.");
            } else {
              clearError(referralCustomEl, "referralCustomError");
            }
          }
          updateRegisterButton();
        });
      }

      updateRegisterButton();
    });
  }

  // 제출 방지 (클라이언트 기준)
  if (registerForm) {
    registerForm.addEventListener("submit", (e) => {
      if (registerBtn && registerBtn.disabled) {
        e.preventDefault();
      } else if (registerBtn) {
        registerBtn.disabled = true;
      }
    });
  }

  updateRegisterButton();
});
