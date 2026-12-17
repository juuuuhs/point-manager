package com.pointmanager.service;

import com.pointmanager.dto.PointServiceDto;
import com.pointmanager.mapper.PointServiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 포인트 서비스 마스터(楽天, PayPay 등) 관련 업무 규칙 — 관리자용
 */

@Service
@RequiredArgsConstructor
public class PointServiceService {

    //창고 담당(Mapper)를 불러다 쓰겠다
    private final PointServiceMapper pointServiceMapper;

    //2. [행동1: 목록보기용]
    public List<PointServiceDto> findAll() {
        return pointServiceMapper.findAll();
    }

    //3. [행동2: 등록하기 클릭용]
    @Transactional
    public void create(PointServiceDto dto) {
        //같은 이름이 이미 있다면 거절하는 로직
        if (pointServiceMapper.findByName(dto.getName()) != null) {
            throw new IllegalArgumentException("このサービス名は既に登録されています");
        }
        //저장
        pointServiceMapper.insert(dto);
    }
     // 수정 클릭용 : 번호로 하나 꺼내기
    public PointServiceDto findById(Long id) {
        PointServiceDto dto = pointServiceMapper.findById(id);
        if (dto == null) {
            throw new IllegalArgumentException("サービスが見つかりません");
        }
        return dto;
    }
    // [「更新する」 클릭] 용: 수정
    @Transactional
    public void update(PointServiceDto dto) {

        // 바꾸려는 이름으로 이미 등록된 서비스가 있는지 찾기
        PointServiceDto same = pointServiceMapper.findByName(dto.getName());

        // 같은 이름이 있는데, 그게 "나 자신"이 아니라면 거절
        if (same != null && !same.getId().equals(dto.getId())) {
            throw new IllegalArgumentException("このサービス名は既に登録されています");
        }

        pointServiceMapper.update(dto);
    }
    //[삭제 클릭용]
    @Transactional
    public void delete(Long id) {
        pointServiceMapper.delete(id);
    }

}
