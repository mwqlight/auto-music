package com.automusic.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Music {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private String filePath;
    private String coverPath;
    private String lyricPath;
    private Integer duration;
    private String type;
    private String source;
    private Boolean isFavorite;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}