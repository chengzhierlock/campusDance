package com.dancingclub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 舞蹈社预约系统启动类
 */
@SpringBootApplication
@MapperScan("com.dancingclub.mapper")
public class DancingClubApplication {

    public static void main(String[] args) {
        SpringApplication.run(DancingClubApplication.class, args);
    }
}
