package com.pointmanager.controller;

import com.pointmanager.dto.UserDto;
import com.pointmanager.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@RequiredArgsConstructor
@Controller
public class UserController {

    private final UserService userService;

    /* 회원가입 화면 보여주기 */
    @GetMapping("/signup")
    public String signupForm(Model model) {
        //화면에 빈 userDto 상자 를 user 라는 이름으로 전달
        model.addAttribute("user", new UserDto());
        return "signup";
    }
    /*회원가입 처리 POST /signup으로 */
    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("user") UserDto user,
                         BindingResult bindingResult) {
        if(bindingResult.hasErrors()) {
            return "signup";
        }
        try{
            userService.register(user);
        }catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "signup";
        }
        return "redirect:/login?registered";
    }
    @GetMapping("/login")
    public String loginForm(){
        return "login";
    }

}

