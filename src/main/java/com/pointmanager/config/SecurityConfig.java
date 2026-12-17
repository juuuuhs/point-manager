package com.pointmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 * - 어떤 URL 을 누가 볼 수 있는지 (권한) 정하는 곳
 * - 비밀번호 암호화 방식을 정하는 곳
 */
@Configuration      // 이 클래스는 "설정 파일" 이라고 Spring 에 알림
@EnableWebSecurity  // Spring Security 를 켬
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ── 1. URL 별 접근 권한 ─────────────────────────────
            .authorizeHttpRequests(auth -> auth
                // 로그인 안 해도 볼 수 있는 페이지 (메인, 회원가입, 로그인, CSS/JS)
                .requestMatchers("/", "/signup", "/login", "/css/**", "/js/**", "/images/**","/error").permitAll()
                // /admin/ 으로 시작하는 주소는 관리자(ADMIN)만
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // 나머지는 로그인한 사람이면 누구나 (USER, ADMIN)
                .anyRequest().authenticated()
            )
            // ── 2. 로그인 ───────────────────────────────────────
                .formLogin(form->form
                .loginPage("/login") //우리가 만든 로그인 화면 (get/login->login.html)
                .usernameParameter("email") //아이디 입력칸의 name 대신 email
                .defaultSuccessUrl("/dashboard",true) //로그인 성공 ->메인으로
                .failureUrl("/login?error") //로그인 실패 -> login?error
                .permitAll() //로그인 화면은 누구나 접근 가능하도록
                )
            // ── 3. 로그아웃 ─────────────────────────────────────
            .logout(logout -> logout
                .logoutUrl("/logout")       // 이 주소로 POST 하면 로그아웃
                .logoutSuccessUrl("/login?logout")      // 로그아웃 후 메인으로
            );

        return http.build();
    }

    /**
     * 비밀번호 암호화 도구
     * - 회원가입할 때: passwordEncoder.encode("mypassword")  →  "$2a$10$..." 로 바꿔서 DB 에 저장
     * - 로그인할 때: Spring Security 가 자동으로 비교해줌
     * - DB 가 유출되어도 원래 비밀번호를 알 수 없음 (BCrypt 는 되돌릴 수 없는 암호화)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
