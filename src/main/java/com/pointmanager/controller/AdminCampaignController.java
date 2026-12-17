package com.pointmanager.controller;

import com.pointmanager.dto.PointCampaignDto;
import com.pointmanager.service.CampaignService;
import com.pointmanager.service.PointServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/campaigns")
public class AdminCampaignController {
    //선택 상자용 서비스 목록
    private final CampaignService campaignService;
    private  final PointServiceService pointServiceService;

    //목록
    @GetMapping
    public String list(Model model){
        model.addAttribute("campaigns", campaignService.findAll());
        return "admin/campaigns/list";
    }
    //등록화면
    @GetMapping("/new")
    public String form(Model model){
        model.addAttribute("campaign",new PointCampaignDto());
        model.addAttribute("services",pointServiceService.findAll());
        return "admin/campaigns/form";
    }
    //등록처리
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("campaign") PointCampaignDto dto
                         , BindingResult bindingResult ,Model model){
        if(bindingResult.hasErrors()){
            model.addAttribute("services", pointServiceService.findAll());
            return "admin/campaigns/form";
        }
        try{
            campaignService.create(dto);
        }catch (IllegalArgumentException e){
            bindingResult.reject("period",e.getMessage());
            //폼 전체 에러
            model.addAttribute("services",pointServiceService.findAll());
            return "admin/campaigns/form";
        }
        return "redirect:/admin/campaigns?created";
    }
    //수정 화면
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model){
        model.addAttribute("campaign",campaignService.findById(id));
        model.addAttribute("services",pointServiceService.findAll());
        return "admin/campaigns/form";
    }
    // 수정 처리
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("campaign") PointCampaignDto dto,
                         BindingResult bindingResult, Model model) {
        dto.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("services", pointServiceService.findAll());
            return "admin/campaigns/form";
        }
        try {
            campaignService.update(dto);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("period", e.getMessage());
            model.addAttribute("services", pointServiceService.findAll());
            return "admin/campaigns/form";
        }
        return "redirect:/admin/campaigns?updated";
    }
    // 삭제
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        campaignService.delete(id);
        return "redirect:/admin/campaigns?deleted";
    }
}
