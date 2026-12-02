package com.example.login.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * JSON ที่ frontend ส่งมาตอน login
 *   { "username": "somchai", "password": "123456" }
 */
public record LoginRequest(

        @NotBlank(message = "กรุณากรอก username")
        String username,

        @NotBlank(message = "กรุณากรอกรหัสผ่าน")
        String password
) {
}
