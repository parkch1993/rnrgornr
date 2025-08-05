//회원가입시 유효성 검사 (백엔드용), RegisterInfoDTO, userRepository를 이용함

package com.ghg.service;

import com.ghg.domain.User;
import com.ghg.dto.RegisterInfoDTO;
import com.ghg.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 아이디 중복인지 검사
     */
    public boolean isUserIdTaken(String userId) {
        if (userId == null) return false;
        return userRepository.existsByUserId(userId.trim());
    }

    /**
     * 닉네임 중복인지 검사
     */
    public boolean isNicknameTaken(String nickname) {
        if (nickname == null) return false;
        return userRepository.existsByNickname(nickname.trim());
    }

    /**
     * 사용자 저장
     */
    public void save(User user) {
        userRepository.save(user);
    }

    /**
     * 회원가입 DTO에 대한 서버 측 유효성 검증을 수행하고, 문제가 있으면 BindingResult에 에러를 추가한다.
     */
    public void validateRegistration(RegisterInfoDTO dto, BindingResult bindingResult) {
        // 비밀번호 일치 여부
        if (!dto.isPasswordMatching()) {
            bindingResult.rejectValue("passwordConfirm", "mismatch", "비밀번호가 일치하지 않습니다.");
        }

        // 직접입력 유입경로일 때 입력 검증
        if (dto.isReferralCustomRequired() && (dto.getReferral_custom() == null || dto.getReferral_custom().trim().isEmpty())) {
            bindingResult.rejectValue("referral_custom", "required", "유입경로를 직접 입력해 주세요.");
        }

        // 중복 체크 (trim 적용)
        String userId = dto.getUser_id();
        if (userId != null && isUserIdTaken(userId)) {
            bindingResult.rejectValue("user_id", "duplicate", "이미 사용 중인 아이디입니다.");
        }

        String nickname = dto.getNickname();
        if (nickname != null && isNicknameTaken(nickname)) {
            bindingResult.rejectValue("nickname", "duplicate", "이미 사용 중인 닉네임입니다.");
        }
    }
}
