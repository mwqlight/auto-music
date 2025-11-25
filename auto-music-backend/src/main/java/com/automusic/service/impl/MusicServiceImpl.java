package com.automusic.service.impl;

import com.automusic.entity.Music;
import com.automusic.mapper.MusicMapper;
import com.automusic.service.MusicService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {

    @Override
    public List<Music> searchMusic(String keyword) {
        LambdaQueryWrapper<Music> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Music::getTitle, keyword)
                .or().like(Music::getArtist, keyword)
                .or().like(Music::getAlbum, keyword);
        return list(queryWrapper);
    }

    @Override
    public boolean toggleFavorite(Long id) {
        Music music = getById(id);
        if (music != null) {
            music.setIsFavorite(!music.getIsFavorite());
            return updateById(music);
        }
        return false;
    }
}
