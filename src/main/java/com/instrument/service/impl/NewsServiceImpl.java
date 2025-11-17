package com.instrument.service.impl;

import com.instrument.entity.News;
import com.instrument.repository.NewsRepository;
import com.instrument.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsRepository newsRepository;

    @Override
    public News saveNews(News news) {
        if (news.getId() == null) {
            news.setPublishDate(LocalDateTime.now());
        }
        news.setUpdateDate(LocalDateTime.now());
        return newsRepository.save(news);
    }

    @Override
    public Optional<News> findById(Long id) {
        return newsRepository.findById(id);
    }

    @Override
    public Optional<News> findPublishedById(Long id) {
        News news = newsRepository.findByIdAndPublishedTrue(id);
        return Optional.ofNullable(news);
    }

    @Override
    public Page<News> getPublishedNews(Pageable pageable) {
        return newsRepository.findByPublishedTrueOrderByPublishDateDesc(pageable);
    }

    @Override
    public List<News> getAllPublishedNews() {
        return newsRepository.findByPublishedTrueOrderByPublishDateDesc();
    }

    @Override
    public List<News> getFeaturedNews() {
        return newsRepository.findByPublishedTrueAndFeaturedTrueOrderByPublishDateDesc();
    }

    @Override
    public Page<News> getPublishedNewsByCategory(String category, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndCategoryOrderByPublishDateDesc(category, pageable);
    }

    @Override
    public Page<News> searchPublishedNews(String keyword, Pageable pageable) {
        return newsRepository.searchPublishedNews(keyword, pageable);
    }

    @Override
    public Page<News> getPublishedNewsByTag(String tag, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndTagsContaining(tag, pageable);
    }

    @Override
    public Page<News> getPublishedNewsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return newsRepository.findByPublishedTrueAndPublishDateBetweenOrderByPublishDateDesc(startDate, endDate, pageable);
    }

    @Override
    public List<News> getLatestNews(int limit) {
        return newsRepository.findTop6ByPublishedTrueOrderByPublishDateDesc();
    }

    @Override
    public List<News> getPopularNews(int limit) {
        return newsRepository.findTop5ByPublishedTrueOrderByViewCountDesc();
    }

    @Override
    @Transactional
    public void incrementViewCount(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setViewCount(news.getViewCount() + 1);
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void publishNews(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setPublished(true);
            news.setPublishDate(LocalDateTime.now());
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void unpublishNews(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setPublished(false);
            newsRepository.save(news);
        }
    }

    @Override
    @Transactional
    public void setFeatured(Long newsId, boolean featured) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setFeatured(featured);
            newsRepository.save(news);
        }
    }

    @Override
    public void deleteNews(Long newsId) {
        newsRepository.deleteById(newsId);
    }

    @Override
    public Page<News> getAllNews(Pageable pageable) {
        return newsRepository.findAllByOrderByPublishDateDesc(pageable);
    }

    @Override
    public Page<News> getNewsByPublishedStatus(boolean published, Pageable pageable) {
        return newsRepository.findByPublishedOrderByPublishDateDesc(published, pageable);
    }

    @Override
    public long getPublishedNewsCount() {
        return newsRepository.countByPublishedTrue();
    }

    @Override
    public long getPublishedNewsCountByCategory(String category) {
        return newsRepository.countByPublishedTrueAndCategory(category);
    }

    @Override
    public List<String> getAllCategories() {
        // 这里可以根据实际需求从数据库查询所有分类
        // 暂时返回预定义的分类
        return List.of("产品发布", "企业动态", "行业资讯", "技术分享", "活动通知");
    }
} 