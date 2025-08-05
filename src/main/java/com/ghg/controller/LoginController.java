// 회원가입 폼 입력값을 UserService.java를 이용해 검증시키고, 검증 통과 시 새 사용자 생성 및 저장하는 컨트롤러

// 로그인 시 회원가입 페이지 접근 차단

package com.ghg.controller;

import com.ghg.domain.User;
import com.ghg.dto.RegisterInfoDTO;
import com.ghg.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/login")
public class LoginController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public LoginController(UserService userService,
                           PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/agree")
    public String showAgreePage(Authentication authentication) {;
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            // 실제로 로그인된 사용자면 접근 금지
            return "redirect:/";
        }
        return "login/login-agree";
    }

    @GetMapping("/register-info")
    public String showRegisterInfo(
            @RequestParam(name = "agree_terms", defaultValue = "false") boolean agreeTerms,
            @RequestParam(name = "agree_privacy", defaultValue = "false") boolean agreePrivacy,
            Model model,
            Authentication authentication
    ) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        if (!agreeTerms || !agreePrivacy) {
            return "redirect:/login/agree";
        }
        
        RegisterInfoDTO dto = new RegisterInfoDTO();
        dto.setAgreeTerms(agreeTerms);
        dto.setAgreePrivacy(agreePrivacy);

        model.addAttribute("registerInfo", dto);
        model.addAttribute("agreeTerms", agreeTerms);
        model.addAttribute("agreePrivacy", agreePrivacy);

        return "login/register-info";
    }

    @PostMapping("/register-info")
    public String processRegistration(
            @Valid @ModelAttribute("registerInfo") RegisterInfoDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttrs
    ) {
        // 디버그: 바인딩된 동의 값 확인
        System.out.println("DEBUG: agreeTerms=" + dto.getAgreeTerms() + ", agreePrivacy=" + dto.getAgreePrivacy());

        // 공통 검증을 서비스로 위임
        userService.validateRegistration(dto, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("registerInfo", dto);
            return "login/register-info";
        }

        // 저장 (trim 적용)
        User user = new User();
        user.setUserId(dto.getUser_id().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setNickname(dto.getNickname().trim());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setReferralPath(dto.getReferral_path());
        user.setReferralCustom(dto.getReferral_custom());
        user.setReceiveEmail(dto.isReceiveEmail());
        user.setReceiveSms(dto.isReceiveSms());

        // **동의값 반영** (추가)
        user.setAgreeTerms(Boolean.TRUE.equals(dto.getAgreeTerms()));
        user.setAgreePrivacy(Boolean.TRUE.equals(dto.getAgreePrivacy()));

        userService.save(user);

        redirectAttrs.addFlashAttribute("nickname", user.getNickname());

        return "redirect:/login/register-success";
    }


    @GetMapping(value = "/check-duplicate", produces = "text/plain")
    public ResponseEntity<String> checkDuplicate(
            @RequestParam("type") String type,
            @RequestParam("value") String value) {
        try {
            if ("user_id".equals(type)) {
                boolean taken = userService.isUserIdTaken(value);
                return ResponseEntity.ok(taken ? "duplicate" : "available");
            } else if ("nickname".equals(type)) {
                boolean taken = userService.isNicknameTaken(value);
                return ResponseEntity.ok(taken ? "duplicate" : "available");
            }
            return ResponseEntity.badRequest().body("unknown");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("error");
        }
    }

    @GetMapping("/register-success")
    public String showRegisterSuccess(@ModelAttribute("nickname") String nickname) {
        // 플래시 속성으로 닉네임이 없으면 직접 접근한 것: 막기
        if (nickname == null || nickname.isEmpty()) {
            return "redirect:/"; // 또는 404 처리: "error/404"
        }
        return "login/register-success";
    }

}
