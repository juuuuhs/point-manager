package com.pointmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 캠페인 (point_campaigns 테이블 1줄)
 */
@Data
public class PointCampaignDto {

    // ── point_campaigns 테이블의 칸 ──
    private Long id;

    @NotNull(message = "サービスを選択してください")
    private Long serviceId;

    @NotBlank(message = "キャンペーン名を入力してください")
    @Size(max = 200, message = "キャンペーン名は200文字以内で入力してください")
    private String title;

    @Size(max = 500, message = "メモは500文字以内で入力してください")
    private String description;

    @URL(message = "URLの形式が正しくありません")
    @Size(max = 500, message = "URLは500文字以内で入力してください")
    private String url;                         // 비어 있어도 OK (@NotBlank 없음)

    @NotNull(message = "開始日を入力してください")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "終了日を入力してください")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private LocalDateTime createdAt;

    // ── JOIN / 계산으로 꺼내는 값 (화면 표시용) ──
    private String serviceName;     // 서비스 이름 (JOIN)
    private Integer daysLeft;       // 남은 날 (대시보드용, SQL 계산)
}