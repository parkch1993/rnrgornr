//백엔드 검증, UserService.java가 요청
package com.ghg.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class RegisterInfoDTO {

    @NotBlank(message = "아이디는 필수입니다.")
    @Pattern(regexp = "^[A-Za-z0-9]{3,}$", message = "아이디는 영문/숫자 조합 3자 이상이어야 합니다.")
    private String user_id;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{4,}$", message = "비밀번호는 영문+숫자 4자 이상이어야 합니다.")
    private String password;

    @NotBlank(message = "비밀번호 확인은 필수입니다.")
    private String passwordConfirm;

    @NotBlank(message = "이름은 필수입니다.")
    private String name;

    @NotBlank(message = "닉네임은 필수입니다.")
    @Size(max = 20, message = "닉네임은 최대 20자입니다.")
    private String nickname;

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 아닙니다.")
    private String email;

    @NotBlank(message = "휴대폰 번호는 필수입니다.")
    private String phone;

    @NotBlank(message = "주소는 필수입니다.")
    private String address;

    @NotBlank(message = "유입경로를 선택해 주세요.")
    private String referral_path;

    private String referral_custom;
    
    @AssertTrue(message = "이용약관에 동의해야 합니다.")
    private Boolean agreeTerms;

    @AssertTrue(message = "개인정보 처리방침에 동의해야 합니다.")
    private Boolean agreePrivacy;


    // 체크박스들을 boolean으로
    private boolean receive_email_update;
    private boolean receive_sms_update;

    public boolean isPasswordMatching() {
        if (password == null || passwordConfirm == null) return false;
        return password.equals(passwordConfirm);
    }

    public boolean isReferralCustomRequired() {
        return "직접입력".equals(referral_path);
    }

    public boolean isReceiveEmail() {
        return receive_email_update;
    }

    public boolean isReceiveSms() {
        return receive_sms_update;
    }

}
