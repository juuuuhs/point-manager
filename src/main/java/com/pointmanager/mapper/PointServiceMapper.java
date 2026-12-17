package com.pointmanager.mapper;

import com.pointmanager.dto.PointServiceDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PointServiceMapper {
    //전체 목록(여러개 -> 바구니로 돌려주기)
    List<PointServiceDto> findAll();
    //이름으로 1개 찾기 (없으면 null)
    PointServiceDto findByName(String name);
    //저장하기
    void insert(PointServiceDto service);
    // 수정하기 (먼저 입력칸에 채워야함)
    PointServiceDto findById(Long id);
    //찐으루 수정 후 그 값으로 저장
    void update(PointServiceDto service);
    //삭제하기
    void delete(Long id);
}
