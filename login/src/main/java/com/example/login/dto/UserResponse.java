package com.example.login.dto;

import com.example.login.entity.User;

import java.time.LocalDateTime;

/**
 * ข้อมูลผู้ใช้ที่ "ส่งออก" ไปให้ frontend
 * สังเกตว่าไม่มี password -> นี่คือเหตุผลที่เราแยก DTO ออกจาก Entity
 */
public record UserResponse(
        Long id,
        String username,
        String displayName,
        LocalDateTime createdAt
) {
    // ตัวช่วยแปลง Entity -> DTO
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getCreatedAt()
        );
    }
}
