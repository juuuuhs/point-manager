package com.pointmanager.controller;

import com.pointmanager.dto.LoginUser;
import com.pointmanager.dto.PointBalanceDto;
import com.pointmanager.service.PointAccountService;
import com.pointmanager.service.PointBalanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * 계정별 포인트 잔액 화면
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/accounts/{accountId}/balances")
public class BalanceController {

    private final PointBalanceService pointBalanceService;
    private final PointAccountService pointAccountService;

    // [잔액 화면]  GET /accounts/{accountId}/balances
    @GetMapping
    public String list(@PathVariable Long accountId,
                       @AuthenticationPrincipal LoginUser loginUser,
                       Model model) {
        Long userId = loginUser.getUser().getId();
        model.addAttribute("balance", new PointBalanceDto());     // 추가 폼용 빈 그릇
        putPageData(accountId, userId, model);                    // 나머지 3개
        return "balances/balanceList";
    }

    // [추가]  POST /accounts/{accountId}/balances
    @PostMapping
    public String add(@PathVariable Long accountId,
                      @AuthenticationPrincipal LoginUser loginUser,
                      @Valid @ModelAttribute("balance") PointBalanceDto dto,
                      BindingResult bindingResult,
                      Model model) {
        Long userId = loginUser.getUser().getId();
        dto.setAccountId(accountId);                              // 어느 계정의 잔액인지
        if (bindingResult.hasErrors()) {
            putPageData(accountId, userId, model);                // 화면을 다시 그리려면 3개 다시
            return "balances/balanceList";
        }
        pointBalanceService.add(dto, userId);
        return "redirect:/accounts/" + accountId + "/balances?added";
    }

    // [삭제]  POST /accounts/{accountId}/balances/{id}/delete
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long accountId,
                         @PathVariable Long id,
                         @AuthenticationPrincipal LoginUser loginUser) {
        pointBalanceService.delete(id, accountId, loginUser.getUser().getId());
        return "redirect:/accounts/" + accountId + "/balances?deleted";
    }
    // [「使う」 클릭]  POST /accounts/{accountId}/balances/{id}/use
    @PostMapping("/{id}/use")
    public String use(@PathVariable Long accountId,
                      @PathVariable Long id,
                      @RequestParam int amount,
                      @AuthenticationPrincipal LoginUser loginUser) {
        try {
            pointBalanceService.use(accountId,id,amount,loginUser.getUser().getId());

        } catch (IllegalArgumentException e) {
            return "redirect:/accounts/" + accountId + "/balances?useError";
        }
        return "redirect:/accounts/" +accountId+ "/balances?used";
    }

    // 화면에 필요한 account, balances, total 을 쟁반에 올리는 도우미
    private void putPageData(Long accountId, Long userId, Model model) {
        model.addAttribute("account", pointAccountService.findMyAccount(accountId, userId));
        model.addAttribute("balances", pointBalanceService.findBalances(accountId, userId));
        model.addAttribute("total", pointBalanceService.total(accountId));
        model.addAttribute("usages",pointBalanceService.findUsages(accountId)); //이용내역
    }
}