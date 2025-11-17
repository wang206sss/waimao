package com.instrument.service;

import com.instrument.entity.AntiCounterfeit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public interface AntiCounterfeitService {

    /**
     * 带条件分页查询防伪数据
     */
    Page<AntiCounterfeit> findWithFilters(Map<String, Object> params, Pageable pageable);

    /**
     * 根据ID查询防伪数据
     */
    AntiCounterfeit findById(Long id);

    /**
     * 保存防伪数据（新增或更新）
     */
    AntiCounterfeit save(AntiCounterfeit antiCounterfeit);

    /**
     * 根据ID删除防伪数据
     */
    void deleteById(Long id);

    /**
     * 获取今日查询总量
     */
    long getTodayQueryCount();

    /**
     * 获取异常数据数量
     */
    long getAbnormalItemCount();

    /**
     * 导出数据到Excel
     */
    void exportData(HttpServletResponse response, Map<String, Object> params) throws IOException;

    /**
     * 从Excel导入数据
     */
    int importData(MultipartFile file) throws Exception;
}