package com.automusic.controller;

import com.automusic.entity.Music;
import com.automusic.service.MusicService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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
        try {
            return musicService.list();
        } catch (Exception e) {
            // 数据库连接失败时返回模拟数据
            List<Music> mockMusicList = new ArrayList<>();
            Music music1 = new Music();
            music1.setTitle("本地音乐1");
            music1.setArtist("本地歌手1");
            music1.setAlbum("本地专辑1");
            music1.setFilePath("https://example.com/local1.mp3");
            music1.setType("mp3");
            music1.setSource("local");
            music1.setIsFavorite(false);
            music1.setCreateTime(LocalDateTime.now());
            music1.setUpdateTime(LocalDateTime.now());
            mockMusicList.add(music1);
            
            Music music2 = new Music();
            music2.setTitle("本地音乐2");
            music2.setArtist("本地歌手2");
            music2.setAlbum("本地专辑2");
            music2.setFilePath("https://example.com/local2.mp3");
            music2.setType("mp3");
            music2.setSource("local");
            music2.setIsFavorite(false);
            music2.setCreateTime(LocalDateTime.now());
            music2.setUpdateTime(LocalDateTime.now());
            mockMusicList.add(music2);
            
            return mockMusicList;
        }
    }

    @GetMapping("/search")
    public List<Music> searchMusic(@RequestParam String keyword) {
        try {
            // 搜索本地音乐
            List<Music> localMusicList = musicService.list().stream()
                    .filter(music -> music.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                            music.getArtist().toLowerCase().contains(keyword.toLowerCase()) ||
                            music.getAlbum().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());

            return localMusicList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @GetMapping("/search/network")
    public List<Music> searchNetworkMusic(@RequestParam String keyword) {
        try {
            // 这里应该调用第三方音乐API搜索音乐
            // 由于是示例，我们返回模拟数据
            List<Music> networkMusicList = new ArrayList<>();
            Music music1 = new Music();
            music1.setTitle("网络音乐1");
            music1.setArtist("网络歌手1");
            music1.setAlbum("网络专辑1");
            music1.setFilePath("https://example.com/network1.mp3");
            music1.setType("mp3");
            music1.setSource("network");
            music1.setIsFavorite(false);
            music1.setCreateTime(LocalDateTime.now());
            music1.setUpdateTime(LocalDateTime.now());
            networkMusicList.add(music1);

            Music music2 = new Music();
            music2.setTitle("网络音乐2");
            music2.setArtist("网络歌手2");
            music2.setAlbum("网络专辑2");
            music2.setFilePath("https://example.com/network2.mp3");
            music2.setType("mp3");
            music2.setSource("network");
            music2.setIsFavorite(false);
            music2.setCreateTime(LocalDateTime.now());
            music2.setUpdateTime(LocalDateTime.now());
            networkMusicList.add(music2);

            return networkMusicList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @PostMapping("/generate/ai")
    public ResponseEntity<Map<String, Object>> generateAIMusic(@RequestBody Map<String, Object> params) {
        // 这里应该集成AI音乐生成功能
        // 目前先返回模拟数据
        String prompt = (String) params.get("prompt");
        Integer duration = (Integer) params.get("duration");
        String style = (String) params.get("style");
        
        // 模拟生成进度
        Map<String, Object> response = Map.of(
            "status", "success",
            "message", "AI音乐生成完成",
            "music", Map.of(
                "title", "AI生成音乐 - " + prompt,
                "artist", "AI生成",
                "album", "AI专辑",
                "filePath", "https://example.com/ai-music.mp3",
                "type", "mp3",
                "source", "ai"
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/convert/video")
    public ResponseEntity<Map<String, Object>> convertVideoToMusic(@RequestBody Map<String, Object> params) {
        // 这里应该集成视频转音乐功能
        // 目前先返回模拟数据
        String url = (String) params.get("url");
        String format = (String) params.get("format");
        
        // 模拟转换进度
        Map<String, Object> response = Map.of(
            "status", "success",
            "message", "视频转音乐完成",
            "music", Map.of(
                "title", "从视频提取的音乐",
                "artist", "未知艺术家",
                "album", "视频提取",
                "filePath", "https://example.com/converted-music." + format,
                "type", format,
                "source", "converted"
            )
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/favorite")
    public List<Music> getFavoriteMusic() {
        try {
            // 过滤收藏的音乐
            List<Music> favoriteMusicList = musicService.list().stream()
                    .filter(Music::getIsFavorite)
                    .collect(Collectors.toList());

            return favoriteMusicList;
        } catch (Exception e) {
            // 数据库连接失败时返回空列表
            return new ArrayList<>();
        }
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
        } catch (Exception e) {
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
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PutMapping("/favorite/{id}")
    public ResponseEntity<Boolean> toggleFavorite(@PathVariable Long id) {
        try {
            boolean success = musicService.toggleFavorite(id);
            return ResponseEntity.ok(success);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(false);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMusic(@PathVariable Long id) {
        try {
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
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("音乐删除失败");
        }
    }
}
