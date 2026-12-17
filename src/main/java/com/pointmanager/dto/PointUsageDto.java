package com.pointmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointUsageDto {
    private Long id;
    private Long accountId;
    private String pointType;
    private Integer points;
    private LocalDateTime usedAt;
}
