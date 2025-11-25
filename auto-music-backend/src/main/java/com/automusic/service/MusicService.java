package com.automusic.service;

import com.automusic.entity.Music;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MusicService extends IService<Music> {
    List<Music> searchMusic(String keyword);
    boolean toggleFavorite(Long id);
}
