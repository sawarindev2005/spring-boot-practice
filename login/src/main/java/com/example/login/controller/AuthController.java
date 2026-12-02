package com.example.login.controller;

import com.example.login.dto.LoginRequest;
import com.example.login.dto.MessageResponse;
import com.example.login.dto.RegisterRequest;
import com.example.login.dto.UserResponse;
import com.example.login.exception.NotLoggedInException;
import com.example.login.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * [controller] = "ประตูหน้าบ้าน" รับ HTTP request จาก frontend แล้วส่งต่อให้ service
 *
 * หน้าที่ของ controller มีแค่:
 *   1. รับ request + ตรวจรูปแบบข้อมูล (@Valid)
 *   2. เรียก service
 *   3. ส่ง response กลับ
 * ไม่ควรมี business logic อยู่ในนี้
 *
 * การจำว่าใคร login อยู่ใช้ HttpSession:
 *   - login สำเร็จ -> เก็บ userId ไว้ใน session
 *   - Server จะส่ง cookie ชื่อ JSESSIONID กลับไปให้ browser
 *   - ครั้งต่อไป browser ส่ง cookie นั้นมาเอง -> server รู้ว่าเป็นใคร
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // ชื่อ key ที่ใช้เก็บใน session
    public static final String SESSION_USER_ID = "USER_ID";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /api/auth/register  สมัครสมาชิก */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user); // 201
    }

    /** POST /api/auth/login  เข้าสู่ระบบ */
    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        UserResponse user = authService.login(request);

        // ทิ้ง session เก่า (ถ้ามี) แล้วสร้างใหม่ ป้องกันการโจมตีแบบ "session fixation"
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(SESSION_USER_ID, user.id());

        return user; // ไม่ได้ระบุ status = 200 OK
    }

    /** POST /api/auth/logout  ออกจากระบบ */
    @PostMapping("/logout")
    public MessageResponse logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false); // false = ถ้าไม่มี session ก็ไม่ต้องสร้างใหม่
        if (session != null) {
            session.invalidate();
        }
        return new MessageResponse("ออกจากระบบแล้ว");
    }

    /** GET /api/auth/me  ดูว่าตอนนี้ใคร login อยู่ (หน้า home ใช้เช็ค) */
    @GetMapping("/me")
    public UserResponse me(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null || session.getAttribute(SESSION_USER_ID) == null) {
            throw new NotLoggedInException();
        }
        Long userId = (Long) session.getAttribute(SESSION_USER_ID);
        return authService.getUserById(userId);
    }
}
