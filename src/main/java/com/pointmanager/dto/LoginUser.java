package com.pointmanager.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class LoginUser implements UserDetails {
    //감싸고 있는 우리 상자
    private final UserDto user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getRole()));
    }
    //비밀번호가 Security와 입력값 비교
    @Override
    public String getPassword(){
        return user.getPassword();
    }
    //로그인 ID → 우리 앱은 이메일
    @Override
    public String getUsername(){
        return user.getEmail();
    }
    // 사용 가능한 계정인가? (false 면 로그인 거절 → 기능 7 회원 정지에서 사용)
    @Override
    public boolean isEnabled(){
        return user.isEnabled();
    }
}
