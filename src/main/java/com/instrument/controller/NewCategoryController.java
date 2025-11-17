package com.instrument.controller;

import com.instrument.entity.Category;
import com.instrument.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import java.util.*;

@Controller
@RequestMapping("/admin/new-categories")
public class NewCategoryController {

    private final CategoryService categoryService;

    public NewCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 分类管理首页 - 显示所有类型的分类
    @GetMapping
    public String categoryManagement(Model model) {
        model.addAttribute("productCategories", categoryService.getCategoriesByType(Category.CategoryType.PRODUCT_CATEGORY));
        model.addAttribute("tones", categoryService.getCategoriesByType(Category.CategoryType.TONE));
        model.addAttribute("brands", categoryService.getCategoriesByType(Category.CategoryType.BRAND));
        model.addAttribute("activePage", "new-categories");
        return "admin/new-categories";
    }

    // 添加分类
    @PostMapping("/add")
    public String addCategory(@RequestParam String name, @RequestParam String type, RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.addCategory(name, categoryType);
            redirectAttributes.addFlashAttribute("message", "分类添加成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类添加失败: " + e.getMessage());
        }
        return "redirect:/admin/new-categories";
    }

    // 删除分类
    @PostMapping("/delete")
    public String deleteCategory(@RequestParam String name, @RequestParam String type, RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.deleteCategory(name, categoryType);
            redirectAttributes.addFlashAttribute("message", "分类删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类删除失败: " + e.getMessage());
        }
        return "redirect:/admin/new-categories";
    }

    // 批量删除分类（JSON API）
    @PostMapping("/batch-delete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchDelete(@RequestParam String type, @RequestBody List<String> names) {
        Map<String, Object> result = new HashMap<>();
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            int deleted = categoryService.deleteCategories(names, categoryType);
            result.put("success", true);
            result.put("deletedCount", deleted);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // 更新分类
    @PostMapping("/update")
    public String updateCategory(@RequestParam String oldName, @RequestParam String newName, @RequestParam String type,
                                RedirectAttributes redirectAttributes) {
        try {
            Category.CategoryType categoryType = Category.CategoryType.valueOf(type);
            categoryService.updateCategory(oldName, newName, categoryType);
            redirectAttributes.addFlashAttribute("message", "分类更新成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "分类更新失败: " + e.getMessage());
        }
        return "redirect:/admin/new-categories";
    }
}