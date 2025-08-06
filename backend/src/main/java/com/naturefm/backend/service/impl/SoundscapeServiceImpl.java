package com.naturefm.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naturefm.backend.mapper.SoundscapeMapper;
import com.naturefm.backend.model.entity.Soundscape;
import com.naturefm.backend.service.SoundscapeService;
import org.springframework.stereotype.Service;

@Service
public class SoundscapeServiceImpl extends ServiceImpl<SoundscapeMapper, Soundscape> implements SoundscapeService {

}