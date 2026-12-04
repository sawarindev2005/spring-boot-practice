# ระบบ Login ด้วย Spring Boot (ตัวอย่างสำหรับเรียน)

## วิธีรัน

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

แล้วเปิด http://localhost:8080

> ใช้ฐานข้อมูล H2 แบบ in-memory พอปิดโปรแกรม user ที่สมัครไว้จะหายหมด

## โครงสร้าง Folder

```
src/main/java/com/example/login/
├── LoginApplication.java      จุดเริ่มโปรแกรม
│
├── controller/                รับ HTTP request -> เรียก service -> ส่ง response
│   └── AuthController.java
│
├── service/                   business logic (กฎของระบบ)
│   └── AuthService.java
│
├── repository/                คุยกับ database
│   └── UserRepository.java
│
├── entity/                    หน้าตาของตารางใน database
│   └── User.java
│
├── dto/                       รูปแบบ JSON ที่รับเข้า/ส่งออก
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── UserResponse.java
│   └── MessageResponse.java
│
├── exception/                 error ที่เราสร้างเอง + ตัวแปลง error เป็น HTTP response
│   ├── GlobalExceptionHandler.java
│   ├── UsernameAlreadyExistsException.java
│   ├── InvalidCredentialsException.java
│   └── NotLoggedInException.java
│
└── config/                    การตั้งค่า / สร้าง Bean
    └── PasswordConfig.java

src/main/resources/
├── application.properties     ค่าตั้งค่า (port, database, session)
└── static/                    ไฟล์ frontend (Spring เสิร์ฟให้อัตโนมัติ)
    ├── index.html             หน้า login
    ├── register.html          หน้าสมัคร
    ├── home.html              หน้าหลังจาก login
    ├── css/style.css
    └── js/
        ├── api.js             ฟังก์ชันกลางสำหรับเรียก API
        ├── login.js
        ├── register.js
        └── home.js
```

## Request วิ่งผ่านแต่ละชั้นยังไง

ตัวอย่าง: กดปุ่ม "เข้าสู่ระบบ"

```
login.js  --POST /api/auth/login-->  AuthController.login()
                                         │  @Valid ตรวจ LoginRequest
                                         ▼
                                     AuthService.login()
                                         │  หา user + เทียบรหัสผ่านด้วย BCrypt
                                         ▼
                                     UserRepository.findByUsername()
                                         │
                                         ▼
                                     Database (ตาราง users)

ถ้าถูกต้อง -> controller เก็บ userId ลง HttpSession -> browser ได้ cookie JSESSIONID
ถ้าผิด     -> service throw InvalidCredentialsException
              -> GlobalExceptionHandler แปลงเป็น 401 { "message": "..." }
```

**กฎง่าย ๆ:** ชั้นบนเรียกชั้นล่างได้ แต่ชั้นล่างไม่รู้จักชั้นบน
(Repository ไม่รู้จัก Service, Service ไม่รู้จัก Controller)

## API

| Method | URL                  | ทำอะไร                       |
|--------|----------------------|-----------------------------|
| POST   | /api/auth/register   | สมัครสมาชิก                   |
| POST   | /api/auth/login      | เข้าสู่ระบบ (สร้าง session)      |
| POST   | /api/auth/logout     | ออกจากระบบ (ลบ session)        |
| GET    | /api/auth/me         | ดูว่าใคร login อยู่ (401 ถ้ายังไม่ login) |

## ลองทำต่อ (แบบฝึกหัด)

1. เพิ่มฟิลด์ `email` ให้ User (ต้องแก้ entity, dto, service, html)
2. เพิ่ม API เปลี่ยนรหัสผ่าน `POST /api/auth/change-password`
3. เปลี่ยนจาก H2 เป็น MySQL / PostgreSQL (แก้แค่ pom.xml + application.properties)
4. ขั้นต่อไป: ลองใช้ **Spring Security** เต็มรูปแบบ หรือเปลี่ยนจาก session เป็น **JWT**

## Frontend (React + Vite)

อยู่ในโฟลเดอร์ `frontend/` (หน้า HTML เดิมใน `src/main/resources/static/` ยังอยู่ไว้เทียบ)

```powershell
# terminal 1: backend (พอร์ต 8080)
./mvnw spring-boot:run

# terminal 2: frontend (พอร์ต 5173, proxy /api ไป 8080)
cd frontend
npm install
npm run dev
```

เปิด http://localhost:5173
