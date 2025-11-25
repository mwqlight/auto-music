package com.automusic.service;

import com.automusic.entity.Music;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MusicService {
    private final List<Music> musicList = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public MusicService() {
        // 初始化模拟数据
        Music music1 = new Music();
        music1.setId(idGenerator.getAndIncrement());
        music1.setTitle("本地音乐1");
        music1.setArtist("本地歌手1");
        music1.setAlbum("本地专辑1");
        music1.setFilePath("/api/music/file/sample1.mp3");
        music1.setType("mp3");
        music1.setSource("local");
        music1.setIsFavorite(false);
        music1.setCreateTime(LocalDateTime.now());
        music1.setUpdateTime(LocalDateTime.now());
        musicList.add(music1);

        Music music2 = new Music();
        music2.setId(idGenerator.getAndIncrement());
        music2.setTitle("本地音乐2");
        music2.setArtist("本地歌手2");
        music2.setAlbum("本地专辑2");
        music2.setFilePath("/api/music/file/sample2.mp3");
        music2.setType("mp3");
        music2.setSource("local");
        music2.setIsFavorite(false);
        music2.setCreateTime(LocalDateTime.now());
        music2.setUpdateTime(LocalDateTime.now());
        musicList.add(music2);
    }

    public List<Music> list() {
        return new ArrayList<>(musicList);
    }

    public boolean save(Music music) {
        music.setId(idGenerator.getAndIncrement());
        music.setCreateTime(LocalDateTime.now());
        music.setUpdateTime(LocalDateTime.now());
        return musicList.add(music);
    }

    public Music getById(Long id) {
        return musicList.stream()
                .filter(music -> music.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public boolean updateById(Music music) {
        Optional<Music> existingMusic = musicList.stream()
                .filter(m -> m.getId().equals(music.getId()))
                .findFirst();
        if (existingMusic.isPresent()) {
            Music m = existingMusic.get();
            m.setTitle(music.getTitle());
            m.setArtist(music.getArtist());
            m.setAlbum(music.getAlbum());
            m.setFilePath(music.getFilePath());
            m.setType(music.getType());
            m.setSource(music.getSource());
            m.setIsFavorite(music.getIsFavorite());
            m.setUpdateTime(LocalDateTime.now());
            return true;
        }
        return false;
    }

    public boolean removeById(Long id) {
        return musicList.removeIf(music -> music.getId().equals(id));
    }

    public boolean toggleFavorite(Long id) {
        Music music = getById(id);
        if (music != null) {
            music.setIsFavorite(!music.getIsFavorite());
            updateById(music);
            return true;
        }
        return false;
    }
}
