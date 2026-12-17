package com.pointmanager.mapper;

import com.pointmanager.dto.PointBalanceDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PointBalanceMapper {

    List<PointBalanceDto> findByAccountId(Long accountId);

    int sum(Long accountId); //합계 숫자 하나

    void insert(PointBalanceDto balance);

    void delete(@Param("id") Long id, @Param("accountId") Long accountId);

    //번호로 잔액 하나 (해당되는 것만)
    PointBalanceDto findByIdAndAccountId(@Param("id")  Long id,
                                         @Param("accountId") Long accountId);
    //잔액에서 빼기 -> 바뀐 줄 수를 돌려줌  (1= 성공, 0= 잔액 부족)
    int subtract(@Param("id") Long id, @Param("amount")  int amount);

    //0이 된 잔액 줄 지우기
    void deleteIfEmpty(Long id);
}
