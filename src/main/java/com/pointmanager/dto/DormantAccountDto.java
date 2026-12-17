package com.pointmanager.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DormantAccountDto {

    private  String serviceName;
    private String registeredEmail;
    private  LocalDate lastUsedDate; //마지막 이용일
    private String loginUrl;
    private Integer daysUnused; //안 쓴 날

}
