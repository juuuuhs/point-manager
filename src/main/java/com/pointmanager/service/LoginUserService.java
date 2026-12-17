package com.pointmanager.service;

import com.pointmanager.dto.LoginUser;
import com.pointmanager.dto.UserDto;
import com.pointmanager.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
 * 로그인할 때 Spring Security 가 자동으로 호출하는 Service
 * "이메일로 회원을 찾아서 LoginUser 포장지에 싸서 넘겨준다"
 */
@Service
@RequiredArgsConstructor
public class LoginUserService implements UserDetailsService {

    private final UserMapper userMapper;

    /*
     * 이름은 loadUserByUsername 이지만, 우리 앱의 로그인 ID 는 이메일이라 email 이 들어옴
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // ② DB 에서 이메일로 회원 찾기
        UserDto user = userMapper.findByEmail(email);

        // ③ 없으면 예외 → Security 가 받아서 /login?error 로 보냄
        if(user == null) {
            throw new UsernameNotFoundException("ユーザーが見つかりません: " + email);
        }

        // ④ 포장지에 싸서 돌려주기
        return new LoginUser(user);
    }
}