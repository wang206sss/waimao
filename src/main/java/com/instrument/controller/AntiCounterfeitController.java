package com.instrument.controller;

import com.instrument.entity.AntiCounterfeit;
import com.instrument.service.AntiCounterfeitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/anti-counterfeit")
public class AntiCounterfeitController {

    private final AntiCounterfeitService antiCounterfeitService;

    @Autowired
    public AntiCounterfeitController(AntiCounterfeitService antiCounterfeitService) {
        this.antiCounterfeitService = antiCounterfeitService;
    }

    /**
     * 显示防伪管理页面
     */
    @GetMapping
    public String index(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer minQueries,
            @RequestParam(required = false) Integer maxQueries,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);
        params.put("productName", productName);
        params.put("brand", brand);
        params.put("minQueries", minQueries);
        params.put("maxQueries", maxQueries);

        Page<AntiCounterfeit> antiCounterfeitPage = antiCounterfeitService.findWithFilters(params, pageable);

        model.addAttribute("antiCounterfeitList", antiCounterfeitPage.getContent());
        model.addAttribute("totalItems", antiCounterfeitPage.getTotalElements());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", antiCounterfeitPage.getTotalPages());
        model.addAttribute("activePage", "anti-counterfeit");
        model.addAttribute("todayQueries", antiCounterfeitService.getTodayQueryCount());
        model.addAttribute("abnormalItems", antiCounterfeitService.getAbnormalItemCount());

        // 保留搜索条件用于回显
        model.addAttribute("searchParams", params);

        return "admin/anti-counterfeit";
    }

    /**
     * 保存防伪数据（新增或更新）
     */
    @PostMapping("/save")
    public String save(@ModelAttribute AntiCounterfeit antiCounterfeit, RedirectAttributes redirectAttributes) {
        try {
            boolean isNew = antiCounterfeit.getId() == null;
            antiCounterfeitService.save(antiCounterfeit);
            redirectAttributes.addFlashAttribute("message", isNew ? "防伪数据添加成功！" : "防伪数据更新成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "操作失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/admin/anti-counterfeit";
    }

    /**
     * 删除防伪数据
     */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            antiCounterfeitService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "防伪数据删除成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "删除失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/admin/anti-counterfeit";
    }

    /**
     * 导出防伪数据
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                      @RequestParam(required = false) String code,
                      @RequestParam(required = false) String productName,
                      @RequestParam(required = false) String brand) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);
        params.put("productName", productName);
        params.put("brand", brand);
        antiCounterfeitService.exportData(response, params);
    }

    /**
     * 导入防伪数据
     */
    @PostMapping("/import")
    public String importData(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "请选择要上传的文件");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/admin/anti-counterfeit";
        }

        try {
            int importedCount = antiCounterfeitService.importData(file);
            redirectAttributes.addFlashAttribute("message", String.format("成功导入 %d 条数据", importedCount));
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "导入失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/admin/anti-counterfeit";
    }

    /**
     * 获取数据详情（用于编辑）
     */
    @GetMapping("/get/{id}")
    @ResponseBody
    public AntiCounterfeit getById(@PathVariable Long id) {
        return antiCounterfeitService.findById(id);
    }
}