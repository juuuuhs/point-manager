package com.pointmanager.mapper;

import com.pointmanager.dto.PointCampaignDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CamPaignMapper {
    List<PointCampaignDto> findAll();
    PointCampaignDto findById(Long id);
    void insert(PointCampaignDto campaign);
    void update(PointCampaignDto campaign);
    void delete(Long id);
    List<PointCampaignDto> findActiveForUser(Long userId);
}
