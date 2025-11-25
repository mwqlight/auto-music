package com.automusic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("music")
public class Music {
    @TableId(type = IdType.AUTO)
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