package com.mcserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.mcserver.mapper")
public class McServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(McServerApplication.class, args);
    }
}
