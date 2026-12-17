package com.pointmanager.service;

import com.pointmanager.dto.DormantAccountDto;
import com.pointmanager.dto.ExpiringPointDto;
import com.pointmanager.mapper.DashboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardMapper dashboardMapper;

    //합계 포인트
    public int totalPoints(Long userId) {
        return  dashboardMapper.totalPoints(userId);
    }
    //30일 안에 사라지는 포인트 합계
    public int expiredPoints(Long userId) {
        return dashboardMapper.expiredPoints(userId);
    }
    //기한 임박 목록
    public List<ExpiringPointDto> findExpiring(Long userId) {
        return dashboardMapper.findExpiring(userId);
    }
    //휴면 계정목록
    public List<DormantAccountDto> findDormant(Long userId) {
        return dashboardMapper.findDormant(userId);
    }
}
