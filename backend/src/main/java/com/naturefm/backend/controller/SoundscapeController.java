package com.naturefm.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naturefm.backend.model.entity.Soundscape;
import com.naturefm.backend.service.SoundscapeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/soundscape")
public class SoundscapeController {

    @Autowired
    private SoundscapeService soundscapeService;

    // 获取音效列表
    @GetMapping
    public List<Soundscape> list() {
        QueryWrapper<Soundscape> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");
        return soundscapeService.list(queryWrapper);
    }

    // 分页获取音效
    @GetMapping("/page")
    public Page<Soundscape> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                 @RequestParam(required = false) Long categoryId) {
        Page<Soundscape> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Soundscape> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        queryWrapper.orderByDesc("create_time");
        return soundscapeService.page(page, queryWrapper);
    }

    // 获取音效详情
    @GetMapping("/{id}")
    public Soundscape detail(@PathVariable Long id) {
        return soundscapeService.getById(id);
    }

    // 创建音效
    @PostMapping
    public boolean create(@RequestBody Soundscape soundscape) {
        soundscape.setCreateTime(LocalDateTime.now());
        soundscape.setUpdateTime(LocalDateTime.now());
        soundscape.setIsDeleted(0);
        soundscape.setPlays(0);
        return soundscapeService.save(soundscape);
    }

    // 更新音效
    @PutMapping
    public boolean update(@RequestBody Soundscape soundscape) {
        soundscape.setUpdateTime(LocalDateTime.now());
        return soundscapeService.updateById(soundscape);
    }

    // 删除音效
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        Soundscape soundscape = new Soundscape();
        soundscape.setId(id);
        soundscape.setIsDeleted(1);
        soundscape.setUpdateTime(LocalDateTime.now());
        return soundscapeService.updateById(soundscape);
    }

}