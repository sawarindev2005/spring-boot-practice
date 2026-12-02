package com.example.login.service;

import com.example.login.dto.LoginRequest;
import com.example.login.dto.RegisterRequest;
import com.example.login.dto.UserResponse;
import com.example.login.entity.User;
import com.example.login.exception.InvalidCredentialsException;
import com.example.login.exception.NotLoggedInException;
import com.example.login.exception.UsernameAlreadyExistsException;
import com.example.login.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [service] = ที่อยู่ของ "business logic" (กฎของระบบ)
 *
 * Controller ไม่ควรรู้ว่ารหัสผ่าน hash ยังไง หรือ query database ยังไง
 * หน้าที่พวกนั้นอยู่ที่ service ทั้งหมด -> controller จะบางและอ่านง่าย
 *
 * ลำดับการเรียก:  Controller  ->  Service  ->  Repository  ->  Database
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection: Spring จะส่ง UserRepository และ PasswordEncoder มาให้เอง
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** สมัครสมาชิก */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // 1) เช็คว่า username ซ้ำไหม
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException(request.username());
        }

        // 2) hash รหัสผ่านก่อนเก็บ (ห้ามเก็บรหัสผ่านจริงลง database เด็ดขาด)
        String hash = passwordEncoder.encode(request.password());

        // 3) บันทึกลง database
        User saved = userRepository.save(new User(request.username(), hash, request.displayName()));

        // 4) แปลงเป็น DTO ก่อนส่งกลับ
        return UserResponse.from(saved);
    }

    /** ตรวจ username + password ถ้าถูกต้องคืนข้อมูลผู้ใช้ */
    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(InvalidCredentialsException::new);

        // เทียบรหัสผ่านที่พิมพ์มา กับ hash ใน database
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return UserResponse.from(user);
    }

    /** ดึงข้อมูลผู้ใช้จาก id (ใช้ตอนเช็คว่าใครกำลัง login อยู่) */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(NotLoggedInException::new);
    }
}
