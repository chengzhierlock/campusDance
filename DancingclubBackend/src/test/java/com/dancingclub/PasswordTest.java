package com.dancingclub;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码测试类
 */
public class PasswordTest {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 数据库中的密码密文
        String dbPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO";

        // 测试明文密码
        String plainPassword = "123456";

        // 验证密码
        boolean matches = encoder.matches(plainPassword, dbPassword);
        System.out.println("密码验证结果: " + matches);

        // 生成新的密码密文
        String newPassword = encoder.encode(plainPassword);
        System.out.println("新生成的密码密文: " + newPassword);

        // 验证新生成的密码
        boolean newMatches = encoder.matches(plainPassword, newPassword);
        System.out.println("新密码验证结果: " + newMatches);
    }
}
