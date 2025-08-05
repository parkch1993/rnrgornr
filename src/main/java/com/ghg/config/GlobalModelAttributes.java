//로그인 여부 판단

package com.ghg.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void addCommonAttributes(Model model, Authentication authentication, HttpSession session) {
        boolean isGuest;
        String currentUserId = null;

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            isGuest = true;
            Object uid = session.getAttribute("user_id");
            if (uid instanceof String) {
                currentUserId = (String) uid;
            }
        } else {
            isGuest = false;
            currentUserId = authentication.getName();
        }

        model.addAttribute("isGuest", isGuest);
        model.addAttribute("currentUserId", currentUserId);
    }
}
