package com.pointmanager.service;

import com.pointmanager.dto.PointCampaignDto;
import com.pointmanager.mapper.CamPaignMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignService {
    private final CamPaignMapper campaignMapper;

    //[관리자] 전체 목록
    public List<PointCampaignDto> findAll() {
        return campaignMapper.findAll();
    }

    //[관리자] 번호로 하나 (없으면 거절)
    public PointCampaignDto findById(Long id) {
        PointCampaignDto dto = campaignMapper.findById(id);
        if (dto == null) {
            throw new IllegalArgumentException("キャンペーンが見つかりません");
        }
        return dto;
    }
        // [관리자] 등록
        @Transactional
        public void create (PointCampaignDto dto){
            checkPeriod(dto);               // 기간 확인 (아래 도우미 메서드)
            campaignMapper.insert(dto);
        }
        //[관리자] 수정
        @Transactional
        public void update (PointCampaignDto dto){
            findById(dto.getId());
            checkPeriod(dto);
            campaignMapper.update(dto);
        }
        // [관리자] 삭제
        @Transactional
        public void delete (Long id){
            campaignMapper.delete(id);
        }
        // [사용자] 대시보드: 내 서비스의 진행 중 캠페인
        public List<PointCampaignDto> findActiveForUser (Long userId){
            return campaignMapper.findActiveForUser(userId);
        }
        // 도우미: 종료일이 시작일보다 앞이면 거절
        private void checkPeriod (PointCampaignDto dto){
            if (dto.getEndDate().isBefore(dto.getStartDate())) {
                throw new IllegalArgumentException("終了日は開始日以降の日付を入力してください");
            }
        }
    }
