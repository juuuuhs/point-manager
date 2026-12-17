package com.pointmanager.mapper;

import com.pointmanager.dto.PointAccountDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointAccountMapper {
    //내 계정 목록 (서비스 이름까지 join)

    List<PointAccountDto> findByUserId(Long userId);

    // 번호로 하나 찾기 단, 내 것만 -> 받는 값이 2개
    PointAccountDto findByIdAndUserId(@Param("id") Long id, @Param("userId")
                                      Long userId);
    //저장
    void insert(PointAccountDto account);

    //수정
    void update(PointAccountDto account);
    //삭제 내 것만
    void delete(@Param("id") Long id,@Param("userId")
                Long userId);
    // 최종이용일을 오늘로
    void updateLastUsedDate(Long id);

}
