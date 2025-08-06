package com.naturefm.backend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("soundscape")
public class Soundscape {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private String audioUrl;

    private String coverUrl;

    private Long categoryId;

    private String location;

    private Double duration;

    private Integer plays;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer isDeleted;

}