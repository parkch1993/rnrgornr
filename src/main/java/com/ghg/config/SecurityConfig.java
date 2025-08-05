// 접근 제한

package com.ghg.config;

import com.ghg.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    // UserDetailsService를 userId 기준으로 정의
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
    	return username -> userRepository.findByUserId(username)
    		    .map(user -> {
    		        var builder = org.springframework.security.core.userdetails.User.withUsername(user.getUserId())
    		            .password(user.getPassword());
    		        if (Boolean.TRUE.equals(user.getIsAdmin())) {
    		            builder.roles("USER", "ADMIN"); // 이게 ROLE_ADMIN을 붙여줌
    		        } else {
    		            builder.roles("USER");
    		        }
    		        return builder.build();
    		    })
    		    .orElseThrow(() -> new UsernameNotFoundException("사용자 없음"));


    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler customSuccessHandler() {
        return (request, response, authentication) -> {
            // 1. 명시적 redirect 파라미터 우선
            String redirectParam = request.getParameter("redirect");
            if (redirectParam != null && !redirectParam.isBlank()) {
                response.sendRedirect(redirectParam);
                return;
            }

            // 2. 저장된 요청 (강제 인증 리다이렉트 케이스)
            HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
            SavedRequest savedRequest = requestCache.getRequest(request, response);
            if (savedRequest != null) {
                String targetUrl = savedRequest.getRedirectUrl();
                requestCache.removeRequest(request, response);
                response.sendRedirect(targetUrl);
                return;
            }

            // 3. Referer 헤더
            String referer = request.getHeader("Referer");
            if (referer != null && !referer.isBlank()) {
                response.sendRedirect(referer);
                return;
            }

            // 4. 기본
            response.sendRedirect("/");
        };
    }

    @Bean
    public LogoutSuccessHandler redirectToRefererLogoutSuccessHandler() {
        return new SimpleUrlLogoutSuccessHandler() {
            @Override
            public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication)
                    throws IOException, ServletException {
                String referer = request.getHeader("Referer");
                if (referer != null && !referer.isBlank()) {
                    getRedirectStrategy().sendRedirect(request, response, referer);
                } else {
                    super.onLogoutSuccess(request, response, authentication);
                }
            }
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
          .authorizeHttpRequests(auth -> auth
              .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
              .requestMatchers("/", "/ghg", "/login/**", "/signup/**", "/public/**", "/board/**").permitAll()
              .anyRequest().authenticated()
          )
          .formLogin(form -> form
                .loginProcessingUrl("/login/process")
                .usernameParameter("user_id")
                .passwordParameter("password")
                .successHandler(customSuccessHandler())
                .failureUrl("/?error")
                .permitAll()
          )
          .logout(logout -> logout
              .logoutUrl("/login/logout")
              .logoutSuccessHandler(redirectToRefererLogoutSuccessHandler())
              .permitAll()
          )
          .sessionManagement(session -> session
              .sessionFixation(sf -> sf.migrateSession())
          );
        return http.build();
    }
}
