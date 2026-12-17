package com.pointmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;

    @NotBlank(message = "メールアドレスを入力してください。")
    @Email(message = "メールアドレスの形式が正しくありません。")
    private String email;

    @NotBlank(message = "パスワード入力してください。")
    @Size(min=8, message = "8文字　以上で入力してください。")
    private String password;

    @NotBlank(message = "ニックネームを入力してください。")
    @Size(max=50,message = "５０文字以内で入力してください。")
    private String nickname;

    private String role;
    private boolean enabled;
    private LocalDateTime createdAt;

}
