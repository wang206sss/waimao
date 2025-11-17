package com.instrument.controller;

import com.instrument.entity.Product;
import com.instrument.service.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // 获取最新的6个产品展示在首页
        Pageable pageable = PageRequest.of(0, 6);
        List<Product> featuredProducts = productService.getAllProducts(pageable).getContent();
        model.addAttribute("featuredProducts", featuredProducts);
        return "index";
    }

    // 新闻页面由NewsController处理
    // @GetMapping("/news")
    // public String news() {
    //     return "news";
    // }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/anti-counterfeit")
    public String antiCounterfeit() {
        return "anti-counterfeit";
    }

    // 已迁移至ContactController，注释冲突的映射方法
    /*@GetMapping("/contact")
    public String contact() {
        return "contact";
    }*/

    @GetMapping("/articles/{id}")
    public String article(@PathVariable String id) {
        return "article-" + id;
    }

    @GetMapping("/yishujia")
    public String yishujia() {
        return "yishujia";
    }

    @GetMapping("/executive-detail")
    public String executiveDetail() {
        return "executive-detail";
    }

    @GetMapping("/authentication")
    public String authentication() {
        return "authentication";
    }

    @GetMapping("/company-profile")
    public String companyProfile() {
        return "company-profile";
    }

}