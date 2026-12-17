package com.pointmanager.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ExpiringPointDto {
    // expir -> 기한 임박 한줄 /@스티커는 필요없음 보여주는 거만이라서

    private String serviceName;
    private String pointType = "NORMAL";
    private Integer points;
    private LocalDate expireDate;
    private Integer daysLeft;
}
