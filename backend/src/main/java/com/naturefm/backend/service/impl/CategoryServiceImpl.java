package com.naturefm.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naturefm.backend.mapper.CategoryMapper;
import com.naturefm.backend.model.entity.Category;
import com.naturefm.backend.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

}