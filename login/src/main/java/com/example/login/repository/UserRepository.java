package com.example.login.repository;

import com.example.login.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * [repository] = ชั้นที่คุยกับฐานข้อมูล
 *
 * แค่ extends JpaRepository<User, Long> ก็ได้ save(), findById(), findAll(), delete() ฟรี
 * ส่วน method ที่เราเขียนเพิ่ม Spring จะ "อ่านชื่อ method" แล้วสร้าง SQL ให้เอง เช่น
 *   findByUsername  -> SELECT * FROM users WHERE username = ?
 *   existsByUsername -> SELECT COUNT(*) > 0 FROM users WHERE username = ?
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
