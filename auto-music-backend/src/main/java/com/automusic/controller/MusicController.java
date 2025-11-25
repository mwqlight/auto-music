package com.automusic.controller;

import com.automusic.entity.Music;
import com.automusic.service.MusicService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/music")
@CrossOrigin(origins = "*")
public class MusicController {

    private final MusicService musicService;

    @Value("${music.upload.path}")
    private String uploadPath;

    public MusicController(MusicService musicService) {
        this.musicService = musicService;
    }

    @GetMapping
    public List<Music> getAllMusic() {
        return musicService.list();
    }

    @GetMapping("/search")
    public List<Music> searchMusic(@RequestParam String keyword) {
        return musicService.searchMusic(keyword);
    }

    @GetMapping("/favorite")
    public List<Music> getFavoriteMusic() {
        LambdaQueryWrapper<Music> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Music::getIsFavorite, true);
        return musicService.list(queryWrapper);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadMusic(@RequestParam("file") MultipartFile file) {
        try {
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".mp3";
            String filename = UUID.randomUUID() + extension;

            // 保存文件
            File dest = new File(uploadPath + filename);
            file.transferTo(dest);

            // 保存音乐信息到数据库
            Music music = new Music();
            music.setTitle(originalFilename != null ? originalFilename.substring(0, originalFilename.lastIndexOf(".")) : "未知标题");
            music.setArtist("未知歌手");
            music.setAlbum("未知专辑");
            music.setFilePath("/api/music/file/" + filename);
            music.setType(extension.substring(1));
            music.setSource("local");
            music.setIsFavorite(false);
            music.setCreateTime(LocalDateTime.now());
            music.setUpdateTime(LocalDateTime.now());

            musicService.save(music);

            return ResponseEntity.ok("音乐上传成功");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音乐上传失败");
        }
    }

    @GetMapping("/file/{filename}")
    public ResponseEntity<byte[]> getMusicFile(@PathVariable String filename) {
        try {
            File file = new File(uploadPath + filename);
            byte[] bytes = Files.readAllBytes(file.toPath());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PutMapping("/favorite/{id}")
    public ResponseEntity<Boolean> toggleFavorite(@PathVariable Long id) {
        boolean success = musicService.toggleFavorite(id);
        return ResponseEntity.ok(success);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMusic(@PathVariable Long id) {
        Music music = musicService.getById(id);
        if (music != null) {
            // 删除文件
            String filename = music.getFilePath().substring(music.getFilePath().lastIndexOf("/") + 1);
            File file = new File(uploadPath + filename);
            if (file.exists()) {
                file.delete();
            }

            // 删除数据库记录
            musicService.removeById(id);
            return ResponseEntity.ok("音乐删除成功");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("音乐不存在");
    }
}
