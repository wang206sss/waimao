package com.instrument.controller;

import com.instrument.entity.News;
import com.instrument.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class NewsController {

    @Autowired
    private NewsService newsService;

    // 前台新闻列表页面
    @GetMapping("/news")
    public String newsList(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String category,
                          @RequestParam(required = false) String keyword,
                          Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<News> newsPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            newsPage = newsService.searchPublishedNews(keyword, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            newsPage = newsService.getPublishedNewsByCategory(category, pageable);
        } else {
            newsPage = newsService.getPublishedNews(pageable);
        }
        
        model.addAttribute("newsList", newsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", newsPage.getTotalPages());
        model.addAttribute("totalElements", newsPage.getTotalElements());
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", newsService.getAllCategories());
        
        return "news";
    }

    // 前台新闻详情页面
    @GetMapping("/news/{id}")
    public String newsDetail(@PathVariable Long id, Model model) {
        Optional<News> newsOpt = newsService.findPublishedById(id);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            // 增加浏览次数
            newsService.incrementViewCount(id);
            model.addAttribute("news", news);
            return "news-detail";
        }
        return "redirect:/news";
    }

    // 后台新闻管理列表页面
    @GetMapping("/admin/news")
    public String adminNewsList(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) Boolean published,
                               Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<News> newsPage;
        
        if (published != null) {
            newsPage = newsService.getNewsByPublishedStatus(published, pageable);
        } else {
            newsPage = newsService.getAllNews(pageable);
        }
        
        model.addAttribute("newsList", newsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", newsPage.getTotalPages());
        model.addAttribute("totalElements", newsPage.getTotalElements());
        model.addAttribute("published", published);
        model.addAttribute("categories", newsService.getAllCategories());
        model.addAttribute("activePage", "news");
        
        return "admin/news";
    }

    // 后台新闻编辑页面
    @GetMapping("/admin/news/new")
    public String newNewsForm(Model model) {
        model.addAttribute("news", new News());
        model.addAttribute("categories", newsService.getAllCategories());
        model.addAttribute("activePage", "news");
        return "admin/news-form";
    }

    // 后台新闻编辑页面
    @GetMapping("/admin/news/{id}/edit")
    public String editNewsForm(@PathVariable Long id, Model model) {
        Optional<News> newsOpt = newsService.findById(id);
        if (newsOpt.isPresent()) {
            model.addAttribute("news", newsOpt.get());
            model.addAttribute("categories", newsService.getAllCategories());
            model.addAttribute("activePage", "news");
            return "admin/news-form";
        }
        return "redirect:/admin/news";
    }

    // 保存新闻
    @PostMapping("/admin/news")
    public String saveNews(@ModelAttribute News news) {
        newsService.saveNews(news);
        return "redirect:/admin/news";
    }

    // 发布新闻
    @PostMapping("/admin/news/{id}/publish")
    @ResponseBody
    public String publishNews(@PathVariable Long id) {
        try {
            newsService.publishNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 取消发布新闻
    @PostMapping("/admin/news/{id}/unpublish")
    @ResponseBody
    public String unpublishNews(@PathVariable Long id) {
        try {
            newsService.unpublishNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 设置推荐状态
    @PostMapping("/admin/news/{id}/featured")
    @ResponseBody
    public String setFeatured(@PathVariable Long id, @RequestParam boolean featured) {
        try {
            newsService.setFeatured(id, featured);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // 删除新闻
    @PostMapping("/admin/news/{id}/delete")
    @ResponseBody
    public String deleteNews(@PathVariable Long id) {
        try {
            newsService.deleteNews(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    // API接口 - 获取已发布的新闻列表
    @GetMapping("/api/news")
    @ResponseBody
    public Page<News> getPublishedNews(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return newsService.searchPublishedNews(keyword, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            return newsService.getPublishedNewsByCategory(category, pageable);
        } else {
            return newsService.getPublishedNews(pageable);
        }
    }

    // API接口 - 获取新闻详情
    @GetMapping("/api/news/{id}")
    @ResponseBody
    public News getNewsDetail(@PathVariable Long id) {
        Optional<News> newsOpt = newsService.findPublishedById(id);
        if (newsOpt.isPresent()) {
            newsService.incrementViewCount(id);
            return newsOpt.get();
        }
        return null;
    }

    // API接口 - 获取最新新闻
    @GetMapping("/api/news/latest")
    @ResponseBody
    public List<News> getLatestNews(@RequestParam(defaultValue = "6") int limit) {
        return newsService.getLatestNews(limit);
    }

    // API接口 - 获取推荐新闻
    @GetMapping("/api/news/featured")
    @ResponseBody
    public List<News> getFeaturedNews() {
        return newsService.getFeaturedNews();
    }

    // API接口 - 获取热门新闻
    @GetMapping("/api/news/popular")
    @ResponseBody
    public List<News> getPopularNews(@RequestParam(defaultValue = "5") int limit) {
        return newsService.getPopularNews(limit);
    }
} 