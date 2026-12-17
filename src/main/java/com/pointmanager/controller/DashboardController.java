package com.pointmanager.controller;

import com.pointmanager.dto.LoginUser;
import com.pointmanager.service.CampaignService;
import com.pointmanager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;
    private final CampaignService campaignService;

    @GetMapping("/dashboard")
    public  String dashboard(@AuthenticationPrincipal LoginUser loginUser,
                             Model model){
        Long userId = loginUser.getUser().getId();
        model.addAttribute("totalPoints",dashboardService.totalPoints(userId));
        model.addAttribute("expiredPoints",dashboardService.expiredPoints(userId));
        model.addAttribute("expiringList",dashboardService.findExpiring(userId));
        model.addAttribute("dormantAccounts",dashboardService.findDormant(userId));
        model.addAttribute("campaigns",campaignService.findActiveForUser(userId));
        return "dashboard";
    }

}
