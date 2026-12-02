package com.example.login.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * [entity] = หน้าตาของ "ตาราง" ในฐานข้อมูล
 * 1 object ของ class นี้ = 1 แถวในตาราง users
 *
 * ข้อควรจำ: Entity ใช้คุยกับ database เท่านั้น
 * ไม่ควรส่ง Entity ออกไปให้ frontend ตรง ๆ (เพราะมี password อยู่) -> ให้แปลงเป็น DTO ก่อน
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ให้ database รัน id ให้เอง 1, 2, 3, ...
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // เก็บเป็น "hash" ของรหัสผ่าน ไม่ใช่รหัสผ่านจริง
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // JPA ต้องการ constructor เปล่า
    protected User() {
    }

    public User(String username, String passwordHash, String displayName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
