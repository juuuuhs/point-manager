package com.pointmanager.mapper;

import com.pointmanager.dto.PointUsageDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PointUsageMapper {

    // 내역 저장
    void insert(PointUsageDto usage);

    // 이 계정의 최근 내역 10건
    List<PointUsageDto> findRecentByAccountId(Long accountId);
}