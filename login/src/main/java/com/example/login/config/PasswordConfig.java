package com.example.login.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * [config] = ที่รวมการตั้งค่า / สร้าง object (Bean) ที่ส่วนอื่นจะเอาไปใช้
 *
 * @Bean บอก Spring ว่า "ช่วยสร้าง object นี้เก็บไว้ ใครต้องการก็ inject ไปใช้ได้"
 * เช่น AuthService ขอ PasswordEncoder ผ่าน constructor -> Spring ส่งตัวนี้ให้
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt: hash แบบทางเดียว ถอดกลับไม่ได้ และมี salt ในตัว
        // รหัส "123456" hash 2 ครั้งจะได้ผลไม่เหมือนกัน แต่ matches() ตรวจได้ถูกต้อง
        return new BCryptPasswordEncoder();
    }
}
