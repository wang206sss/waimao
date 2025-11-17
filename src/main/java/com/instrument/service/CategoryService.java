package com.instrument.service;

import com.instrument.entity.Category;

import java.util.List;
import java.util.Set;

public interface CategoryService {
    // 添加分类
    void addCategory(String name, Category.CategoryType type);

    // 删除分类
    void deleteCategory(String name, Category.CategoryType type);

    // 批量删除分类
    int deleteCategories(List<String> names, Category.CategoryType type);

    // 更新分类
    void updateCategory(String oldName, String newName, Category.CategoryType type);

    // 获取指定类型的所有分类
    List<String> getCategoriesByType(Category.CategoryType type);

    // 检查分类是否存在
    boolean existsCategory(String name, Category.CategoryType type);
}