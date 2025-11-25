package com.automusic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.automusic.mapper")
public class AutoMusicBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoMusicBackendApplication.class, args);
    }

}