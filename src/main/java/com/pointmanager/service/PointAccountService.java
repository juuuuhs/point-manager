package com.pointmanager.service;

import com.pointmanager.dto.PointAccountDto;
import com.pointmanager.mapper.PointAccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PointAccountService {

    private final PointAccountMapper pointAccountMapper;

    //[목록보기] 내 계정 목록
    public List<PointAccountDto> findMyAccounts(Long userId) {
        return pointAccountMapper.findByUserId(userId);
    }
    // 내 것만 번호로 꺼내기 편집 버튼 눌렀을 때
    public PointAccountDto findMyAccount(Long id ,Long userId) {
        PointAccountDto account = pointAccountMapper.findByIdAndUserId(id,userId);
        if(account == null){
            throw new IllegalArgumentException("アカウントが見つかりません");
        }
        return account;
    }
    // 등록버튼 클릭 -> 저장
    @Transactional
    public void create(PointAccountDto dto) {
        pointAccountMapper.insert(dto);
    }
    // 변경하기 클릭 - 수정
    @Transactional
    public  void update(PointAccountDto dto) {
        findMyAccount(dto.getId(),dto.getUserId()); //내 것인 지 먼저 확인
        pointAccountMapper.update(dto);
    }
    // 삭제 버튼 클릭
    @Transactional
    public void delete(Long id,Long userId) {
        findMyAccount(id,userId);
        pointAccountMapper.delete(id, userId);
    }
}
