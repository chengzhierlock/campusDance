package com.dancingclub;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 应用测试类
 */
@SpringBootTest
class DancingClubApplicationTests {

    /**
     * 上下文加载测试
     */
    @Test
    void contextLoads() {
    }

    /**
     * 生成测试用户密码
     */
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成普通用户密码
        String userPassword = encoder.encode("123456");
        System.out.println("普通用户密码(123456): " + userPassword);

        // 生成管理员密码
        String adminPassword = encoder.encode("admin123");
        System.out.println("管理员密码(admin123): " + adminPassword);
    }
}
