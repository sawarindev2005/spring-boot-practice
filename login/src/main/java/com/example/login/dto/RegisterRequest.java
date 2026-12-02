package com.example.login.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * [dto] = Data Transfer Object = "รูปแบบข้อมูล" ที่รับเข้า / ส่งออกผ่าน API
 *
 * นี่คือ JSON ที่ frontend ส่งมาตอนสมัครสมาชิก เช่น
 *   { "username": "somchai", "password": "123456", "displayName": "สมชาย" }
 *
 * ใช้ record (Java 16+) เพราะสั้น ได้ constructor + getter ให้อัตโนมัติ
 * annotation ด้านล่างจะถูกตรวจเมื่อ controller ใส่ @Valid
 */
public record RegisterRequest(

        @NotBlank(message = "กรุณากรอก username")
        @Size(min = 3, max = 50, message = "username ต้องยาว 3-50 ตัวอักษร")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username ใช้ได้เฉพาะ a-z, 0-9 และ _")
        String username,

        @NotBlank(message = "กรุณากรอกรหัสผ่าน")
        @Size(min = 6, max = 100, message = "รหัสผ่านต้องยาวอย่างน้อย 6 ตัวอักษร")
        String password,

        @NotBlank(message = "กรุณากรอกชื่อที่แสดง")
        @Size(max = 100, message = "ชื่อที่แสดงยาวได้ไม่เกิน 100 ตัวอักษร")
        String displayName
) {
}
