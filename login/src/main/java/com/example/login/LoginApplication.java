package com.example.login;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * จุดเริ่มต้นของโปรแกรม
 * @SpringBootApplication จะสแกนหา class ทุกตัวที่อยู่ใน package นี้และ package ย่อย
 * (controller, service, repository, ...) ดังนั้นทุก folder ต้องอยู่ "ใต้" com.example.login
 */
@SpringBootApplication
public class LoginApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoginApplication.class, args);
	}
}
