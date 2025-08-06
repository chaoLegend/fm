package com.naturefm.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naturefm.backend.model.entity.Category;
import com.naturefm.backend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // 获取分类列表
    @GetMapping
    public List<Category> list() {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByAsc("sort");
        return categoryService.list(queryWrapper);
    }

    // 分页获取分类
    @GetMapping("/page")
    public Page<Category> page(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByAsc("sort");
        return categoryService.page(page, queryWrapper);
    }

    // 获取分类详情
    @GetMapping("/{id}")
    public Category detail(@PathVariable Long id) {
        return categoryService.getById(id);
    }

    // 创建分类
    @PostMapping
    public boolean create(@RequestBody Category category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setIsDeleted(0);
        return categoryService.save(category);
    }

    // 更新分类
    @PutMapping
    public boolean update(@RequestBody Category category) {
        category.setUpdateTime(LocalDateTime.now());
        return categoryService.updateById(category);
    }

    // 删除分类
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        Category category = new Category();
        category.setId(id);
        category.setIsDeleted(1);
        category.setUpdateTime(LocalDateTime.now());
        return categoryService.updateById(category);
    }

}