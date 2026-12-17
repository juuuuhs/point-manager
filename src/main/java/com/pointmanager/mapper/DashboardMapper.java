package com.pointmanager.mapper;

import com.pointmanager.dto.DormantAccountDto;
import com.pointmanager.dto.ExpiringPointDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DashboardMapper {

    int totalPoints(Long userId); //내 포인트의 전체 합계
    int expiredPoints(Long userId); //30일 안에 사라지는 포인트 합계
    List<ExpiringPointDto> findExpiring(Long userId); //기한 임박 잔액 목록(바구니)
    List<DormantAccountDto> findDormant(Long userId); //휴먼 계정 목록(바구니)



}
