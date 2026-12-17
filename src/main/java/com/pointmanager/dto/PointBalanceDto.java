package com.pointmanager.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PointBalanceDto {
    private  Long id;
    private Long accountId;
    // 어느 계정의 잔액인 지 -> controller가 주소에서 넣음

    @NotNull(message = "ポイントを入力してください")
    @Min( value = 1, message = "ポイントは1以上で入力してください")
    private  Integer points;

    private String pointType ="NORMAL";
    //기본값: 통상 포인트

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) //비어있으면 무기한
    private LocalDate expireDate;

    private LocalDateTime updatedAt;
}
