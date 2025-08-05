// edit-info.js

// — 요소 가져오기 —
const referral        = document.getElementById('referral');
const customWrapper   = document.getElementById('referralCustomWrapper');
const customInput     = document.getElementById('referralCustom');
const customError     = document.getElementById('referralCustomError');
const pwInput         = document.getElementById('password');
const pwConfirmInput  = document.getElementById('passwordConfirm');
const pwFormatError   = document.getElementById('passwordFormatError');
const pwMatchError    = document.getElementById('passwordMatchError');
const nickInput       = document.getElementById('nickname');
const nickError       = document.getElementById('nicknameError');
const emailInput      = document.getElementById('email');
const emailError      = document.getElementById('emailError');
const phoneInput      = document.getElementById('phone');
const phoneErrorEmpty = document.getElementById('phoneErrorEmpty');
const phoneErrorFmt   = document.getElementById('phoneErrorFormat');
const addressInput    = document.getElementById('address');
const addressError    = document.getElementById('addressError');
const saveBtn         = document.getElementById('registerBtn');

// 원본 닉네임 저장 (JSP의 data-original 속성)
const originalNick    = nickInput.dataset.original;

// 상태 플래그
let pwTouched    = false;
let isNickOk     = nickInput.value.trim() === originalNick;
let customTouched = false;  // 커스텀 입력란 블러 여부

// — 유틸 함수들 (validatePasswordFormat 등 기존 그대로) —
// ...

// 8) 유입경로 검사 (커스텀 터치 플래그 반영)
function validateReferral() {
  let ok = true;

  // 기본 select 검사
  if (referral.value === '') {
    document.getElementById('referralError').style.display = 'block';
    ok = false;
  } else {
    document.getElementById('referralError').style.display = 'none';
  }

  // 직접입력일 때만, 그리고 blur 후에만 에러 노출
  if (referral.value === '직접입력') {
    if (customTouched) {
      const v = customInput.value.trim();
      if (v === '') {
        customError.style.display = 'block';
        ok = false;
      } else {
        customError.style.display = 'none';
      }
    } else {
      // 아직 터치 전에는 에러 숨김
      customError.style.display = 'none';
    }
  } else {
    // 직접입력 아닌 경우, 항상 숨김
    customError.style.display = 'none';
  }

  return ok;
}

// 9) referralCustom 표시 토글
function toggleReferralCustom() {
  if (referral.value === '직접입력') {
    customWrapper.style.display = 'block';
  } else {
    customWrapper.style.display = 'none';
    customError.style.display   = 'none';
  }
}

// 10) 버튼 활성화 제어
function updateSaveBtn() {
  const pwOk       = validatePasswordFormat() && validatePasswordMatch();
  const nickOk     = (nickInput.value.trim() === originalNick) || isNickOk;
  const emailOk    = validateEmail();
  const phoneOk    = validatePhone();
  const addrOk     = validateAddress();
  const referralOk = validateReferral();
  saveBtn.disabled = !(pwOk && nickOk && emailOk && phoneOk && addrOk && referralOk);
}

// — 이벤트 바인딩 —

// referral change: 토글만, 에러는 blur 후에
referral.addEventListener('change', () => {
  toggleReferralCustom();
  updateSaveBtn();
});

// customInput blur: 터치 플래그 올리고 validation
customInput.addEventListener('blur', () => {
  customTouched = true;
  validateReferral();
  updateSaveBtn();
});

// (이하 기존 이벤트 바인딩)
// pwInput, pwConfirmInput, nickInput, emailInput, phoneInput, addressInput ...
// ...

// 페이지 로드 시 초기 설정
toggleReferralCustom();
updateSaveBtn();
