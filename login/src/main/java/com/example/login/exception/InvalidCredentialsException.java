package com.example.login.exception;

/**
 * โยนเมื่อ username หรือ password ไม่ถูกต้อง -> HTTP 401
 *
 * ข้อความจงใจไม่บอกว่า "ผิดที่ username หรือ password"
 * เพื่อไม่ให้คนร้ายเดาได้ว่า username ไหนมีอยู่ในระบบ
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("username หรือรหัสผ่านไม่ถูกต้อง");
    }
}
