package com.pointmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NonNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 내 포인트 계정 (point_accounts 테이블 1줄)
 */

@Data
public class PointAccountDto {
    // point_accounts 테이블
    private Long id;
    private Long userId; // 누구의 계정인 지 -> 화면에서 안 받고 컨트롤러가 넣어줌

    @NotNull(message = "サービスを選択してください")
    private Long serviceId; //선택상자에서 고른 번호

    @Email(message = "メールアドレスの形式が正しくありません")
    private String registeredEmail;

    private String memo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastUsedDate;

    private LocalDateTime createdAt;
    // 조인으로 point_services 에서 같이 가져오는 값
    private String serviceName;
    private String loginUrl;

}
