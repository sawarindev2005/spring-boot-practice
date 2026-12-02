package com.example.login.exception;

/**
 * โยนเมื่อเรียก API ที่ต้อง login ก่อน แต่ยังไม่ได้ login -> HTTP 401
 */
public class NotLoggedInException extends RuntimeException {

    public NotLoggedInException() {
        super("กรุณาเข้าสู่ระบบก่อน");
    }
}
