package com.pointmanager.service;

import com.pointmanager.dto.UserDto;
import com.pointmanager.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserMapper userMapper; //sql실행담당
    private final PasswordEncoder passwordEncoder; //SecurityConfig에서 만든 Bcrypt

    @Transactional //DB 작업을 하나로 묶음(중간에 실패하면 전부 취소)
    public void register(UserDto user) {
        //이메일 중복 확인
        if(userMapper.findByEmail(user.getEmail()) != null){
            throw new IllegalArgumentException("このメールアドレスは既に登録されています");
        }
        //비밀번호 암호화
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        //권한 정하기
        user.setRole("ROLE_USER");

        //저장
        userMapper.insertUser(user);
    }
}
