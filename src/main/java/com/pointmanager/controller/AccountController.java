package com.pointmanager.controller;

import com.pointmanager.dto.LoginUser;
import com.pointmanager.dto.PointAccountDto;
import com.pointmanager.service.PointAccountService;
import com.pointmanager.service.PointServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * 사용자: 내 포인트 계정 관리 (로그인한 사람이면 누구나)
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {

    private final PointAccountService pointAccountService;   // 내 계정 담당 주방장
    private final PointServiceService pointServiceService;   // 선택 상자용 서비스 목록 (기능 3 재사용)

    // [목록]  GET /accounts
    @GetMapping
    public String list(@AuthenticationPrincipal LoginUser loginUser, Model model) {
        Long userId = loginUser.getUser().getId();
        model.addAttribute("accounts", pointAccountService.findMyAccounts(userId));
        return "accounts/accountList";
    }

    // [등록 화면]  GET /accounts/new
    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("account", new PointAccountDto());             // 빈 그릇
        model.addAttribute("services", pointServiceService.findAll());    // 선택 상자의 선택지
        return "accounts/accountForm";
    }

    // [등록 처리]  POST /accounts/new
    @PostMapping("/new")
    public String create(@AuthenticationPrincipal LoginUser loginUser,
                         @Valid @ModelAttribute("account") PointAccountDto dto,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("services", pointServiceService.findAll());   // 선택지 다시 올리기
            return "accounts/accountForm";
        }
        dto.setUserId(loginUser.getUser().getId());   // 주인 = 로그인한 사람
        pointAccountService.create(dto);
        return "redirect:/accounts/"+dto.getId()+"/balances?accountCreated"; //변경: 방금 만든 계정의 잔액 화면으로
    }

    // TODO ① [수정 화면]  GET /accounts/{id}/edit
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id,@AuthenticationPrincipal LoginUser loginUser,Model model) {
        Long userId = loginUser.getUser().getId();
        model.addAttribute("account",pointAccountService.findMyAccount(id,userId)); //내 계정 그릇
        model.addAttribute("services", pointServiceService.findAll()); // 내 계정을 서비스관리자에서 끄내오기
        return "accounts/accountForm";
    }
    // TODO ② [수정 처리]  POST /accounts/{id}/edit
    @PostMapping("/{id}/edit")
    public  String update(@PathVariable Long id ,@AuthenticationPrincipal LoginUser loginUser,
                          @Valid@ModelAttribute("account") PointAccountDto dto,
                          BindingResult bindingResult, Model model) {
        dto.setId(id); //몇 번 계정인지
        dto.setUserId(loginUser.getUser().getId()); //주인은 나야 나
        if(bindingResult.hasErrors()) {
            model.addAttribute("services", pointServiceService.findAll());
            return "accounts/accountForm";
        }
        pointAccountService.update(dto);
        return "redirect:/accounts?updated";
    }
    // TODO ③ [삭제]      POST /accounts/{id}/delete
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal LoginUser loginUser){
        pointAccountService.delete(id,loginUser.getUser().getId());
        return "redirect:/accounts?deleted";
    }
}