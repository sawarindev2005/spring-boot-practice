package com.example.login.exception;

import com.example.login.dto.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * ตัว "ดักจับ error" กลางของทั้งแอป
 *
 * แทนที่จะเขียน try/catch ในทุก controller
 * เราแค่ throw exception ออกไป แล้วคลาสนี้จะแปลงเป็น HTTP response ที่เหมาะสมให้
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<MessageResponse> handleUsernameExists(UsernameAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT) // 409
                .body(new MessageResponse(ex.getMessage()));
    }

    @ExceptionHandler({InvalidCredentialsException.class, NotLoggedInException.class})
    public ResponseEntity<MessageResponse> handleUnauthorized(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED) // 401
                .body(new MessageResponse(ex.getMessage()));
    }

    // เกิดเมื่อ @Valid ตรวจ DTO แล้วไม่ผ่าน เช่น username สั้นเกินไป
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> handleValidation(MethodArgumentNotValidException ex) {
        // เอาข้อความ error ตัวแรกมาแสดง
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("ข้อมูลไม่ถูกต้อง");
        return ResponseEntity.badRequest() // 400
                .body(new MessageResponse(message));
    }
}
