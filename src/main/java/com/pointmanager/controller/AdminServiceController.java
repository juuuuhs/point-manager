package com.pointmanager.controller;

import com.pointmanager.dto.PointServiceDto;
import com.pointmanager.service.PointServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/services") // controller의 모든 주소 앞에 /admin/service 가 붙음
/**
 * 관리자: 포인트 서비스(楽天, PayPay 등) 관리 화면
 * ※ /admin/** 는 SecurityConfig 에서 ADMIN 만 들어올 수 있게 막혀 있음
 */

public class AdminServiceController {
    private final PointServiceService pointServiceService;

    //[행동1: 목록보기 ]
    @GetMapping
    public String list(Model model) {
        List<PointServiceDto> services = pointServiceService.findAll();
        model.addAttribute("services", services);
        return "admin/services/list";
    }

    //[행동 2: 등록화면 열기 get/admin/serivces/new]
    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("service", new PointServiceDto());
        //service -> 빈 그릇을 이름표로 올림
        return "admin/services/form"; //form.html보여주기
    }

    //[행동 3: 등록하기 클릭 ]
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("service")
                         PointServiceDto dto, BindingResult bindingResult) {
        //입력값 검사 실패 ->등록화면 다시 가기
        if (bindingResult.hasErrors()) {
            return "admin/services/form";
        }
        try {
            pointServiceService.create(dto);
        } catch (IllegalArgumentException e) {
            //이름 중복 ->name 칸에 이름 에러표시
            bindingResult.rejectValue("name", "duplicate", e.getMessage());
            return "admin/services/form";
        }
        //성공 -> 목록으로
        return "redirect:/admin/services?created";
    }

    @GetMapping("/{id}/edit") //수정 화면 열기
    public String service(Model model, @PathVariable Long id) {
        model.addAttribute("service", pointServiceService.findById(id));
        return "admin/services/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("service")
    PointServiceDto dto, BindingResult bindingResult) {
        //주소의 번호를 그릇에 넣기
        dto.setId(id);
        if (bindingResult.hasErrors()) {
            return "admin/services/form";
        }
        try {
            pointServiceService.update(dto);
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("name", "duplicate", e.getMessage());
            return "admin/services/form";
        }
        return"redirect:/admin/services?updated";
}

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        try {
            pointServiceService.delete(id);
        }catch (DataIntegrityViolationException e){
            return "redirect:/admin/services?inuse";
        }
        return "redirect:/admin/services?deleted";
    }
}

