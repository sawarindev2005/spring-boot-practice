package com.example.login.exception;

/**
 * [exception] = error ที่เราสร้างเองให้มีความหมายชัดเจน
 * โยนตอนสมัครด้วย username ที่มีคนใช้แล้ว -> GlobalExceptionHandler จะแปลงเป็น HTTP 409
 */
public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String username) {
        super("username '" + username + "' ถูกใช้แล้ว");
    }
}
