package com.pointmanager.service;

import com.pointmanager.dto.PointBalanceDto;
import com.pointmanager.dto.PointUsageDto;
import com.pointmanager.mapper.PointAccountMapper;
import com.pointmanager.mapper.PointBalanceMapper;
import com.pointmanager.mapper.PointUsageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 포인트 잔액 업무 규칙
 * 모든 메서드가 "내 계정인지"를 먼저 확인함
 */
@Service
@RequiredArgsConstructor
public class PointBalanceService {

    private final PointUsageMapper pointUsageMapper; //내역 저장 조회
    private final PointAccountMapper  pointAccountMapper; // 최종 이용일 갱신
    private final PointBalanceMapper pointBalanceMapper;
    private final PointAccountService pointAccountService;   // 기능 4 의 "내 계정 확인"을 빌려 씀

    // 잔액 목록
    public List<PointBalanceDto> findBalances(Long accountId, Long userId) {
        pointAccountService.findMyAccount(accountId, userId);   // 내 계정인지 확인
        return pointBalanceMapper.findByAccountId(accountId);
    }

    // 합계 (목록을 본 다음에 부르니까 확인은 생략)
    public int total(Long accountId) {
        return pointBalanceMapper.sum(accountId);
    }

    // 추가
    @Transactional
    public void add(PointBalanceDto dto, Long userId) {
        pointAccountService.findMyAccount(dto.getAccountId(), userId);
        pointBalanceMapper.insert(dto);
    }

    // 삭제
    @Transactional
    public void delete(Long id, Long accountId, Long userId) {
        pointAccountService.findMyAccount(accountId, userId);
        pointBalanceMapper.delete(id, accountId);
    }
    // 이용 내역 (최근 10건)
    public List<PointUsageDto> findUsages(Long accountId) {
        return pointUsageMapper.findRecentByAccountId(accountId);
    }

    // [「使う」 클릭] 포인트 사용
    @Transactional
    public void use(Long accountId, Long balanceId, int amount, Long userId) {

        // ① 내 계정인가? (아니면 여기서 예외)
        pointAccountService.findMyAccount(accountId, userId);

        // ② 그 계정의 잔액인가?
        PointBalanceDto balance = pointBalanceMapper.findByIdAndAccountId(balanceId, accountId);
        if (balance == null) {
            throw new IllegalArgumentException("残高が見つかりません");
        }

        // ③ 잔액에서 빼기 (바뀐 줄 수가 0 이면 = 잔액 부족)
        if (amount < 1) {
            throw new IllegalArgumentException("使用ポイントは1以上で入力してください");
        }
        int updated = pointBalanceMapper.subtract(balanceId, amount);
        if (updated == 0) {
            throw new IllegalArgumentException("使用ポイントが残高を超えています");
        }

        // ④ 0 이 됐으면 그 줄 삭제 (남아 있으면 아무 일도 안 일어남)
        pointBalanceMapper.deleteIfEmpty(balanceId);

        // ⑤ 이용 내역 저장
        PointUsageDto usage = new PointUsageDto();
        usage.setAccountId(accountId);
        usage.setPointType(balance.getPointType());   // 쓴 잔액의 종류 그대로
        usage.setPoints(amount);
        pointUsageMapper.insert(usage);

        // ⑥ 최종이용일 = 오늘
        pointAccountMapper.updateLastUsedDate(accountId);
    }
}