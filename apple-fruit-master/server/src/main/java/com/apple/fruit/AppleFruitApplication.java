package com.apple.fruit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.apple.fruit.mapper")
public class AppleFruitApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppleFruitApplication.class, args);
    }
}
