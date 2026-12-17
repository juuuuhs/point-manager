package com.pointmanager.mapper;

import com.pointmanager.dto.UserDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    //회원 저장
    void insertUser(UserDto user);

    //이메일로 회원 1명 찾기
    UserDto findByEmail(String email);



}
