package com.oralstar;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 口算星球后端应用主入口
 */
@SpringBootApplication
@MapperScan("com.oralstar.mapper")
public class OralStarApplication {

    public static void main(String[] args) {
        SpringApplication.run(OralStarApplication.class, args);
    }
}
