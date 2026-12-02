package com.example.login.dto;

/**
 * response แบบง่าย ๆ มีแค่ข้อความ เช่น { "message": "ออกจากระบบแล้ว" }
 * ใช้ทั้งตอนสำเร็จและตอน error
 */
public record MessageResponse(String message) {
}
