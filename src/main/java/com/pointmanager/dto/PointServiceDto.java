package com.pointmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Data
public class PointServiceDto {

    private Long id;

    @NotBlank(message = "サービス名を入力してください")
    @Size(max = 100, message = "サービス名は100文字以内で入力してください")
    private String name;

    @NotBlank(message = "ログインURLを入力してください")
    @Size(max = 500, message = "ログインURLは500文字以内で入力してください" )
    @URL(message = "URLの形式が正しくありません")
    private String loginUrl;

    private LocalDateTime createdAt;

}

