# คู่มืออ่านโค้ด ระบบ Login

เอกสารนี้อธิบายโค้ดทีละส่วน ตั้งแต่ภาพรวมจนถึงรายละเอียดของแต่ละไฟล์
แนะนำให้เปิดไฟล์จริงคู่กันไปตอนอ่าน

**สารบัญ**

1. [ภาพรวม: ระบบนี้ทำงานยังไง](#1-ภาพรวม-ระบบนี้ทำงานยังไง)
2. [ทำไมต้องแยก folder แบบนี้](#2-ทำไมต้องแยก-folder-แบบนี้)
3. [Annotation (@) ที่ต้องรู้จัก](#3-annotation--ที่ต้องรู้จัก)
4. [อ่าน Backend ทีละไฟล์](#4-อ่าน-backend-ทีละไฟล์)
5. [ไล่ดูการทำงานแต่ละ flow](#5-ไล่ดูการทำงานแต่ละ-flow)
6. [อ่าน Frontend (HTML + JS ธรรมดา)](#6-อ่าน-frontend-html--js-ธรรมดา)
7. [ทำไมโค้ด React ถึงดูแปลก](#7-ทำไมโค้ด-react-ถึงดูแปลก)
8. [คำศัพท์](#8-คำศัพท์)

---

## 1. ภาพรวม: ระบบนี้ทำงานยังไง

ระบบนี้มี 2 ฝั่ง แต่รันอยู่ในโปรแกรมเดียวกัน (port 8080)

```
┌──────────────────────┐   HTTP + JSON    ┌────────────────────────────┐
│  Browser (Frontend)   │ ───────────────▶ │  Spring Boot (Backend)     │
│  index.html           │                  │  Controller                │
│  login.js             │ ◀─────────────── │    → Service               │
│                       │   JSON + cookie   │      → Repository          │
└──────────────────────┘                  │        → Database (H2)      │
                                          └────────────────────────────┘
```

- **Frontend** คือไฟล์ใน `resources/static/` Spring จะส่งไฟล์พวกนี้ให้ browser เหมือนเว็บธรรมดา
- **Backend** คือโค้ด Java ที่รอรับ request ที่ขึ้นต้นด้วย `/api/...`
- ทั้งสองฝั่งคุยกันด้วย **JSON** เช่น `{ "username": "somchai", "password": "123456" }`

### Server จำได้ยังไงว่าใคร login อยู่

HTTP "ไม่มีความจำ" คือแต่ละ request ไม่รู้จักกัน เลยต้องใช้ **Session + Cookie** ช่วย

```
1. browser ส่ง username/password ไป         POST /api/auth/login
2. server ตรวจผ่าน -> สร้าง session
   เก็บ USER_ID = 1 ไว้ในหน่วยความจำของ server
   แล้วตอบกลับพร้อม cookie                Set-Cookie: JSESSIONID=ABC123
3. browser เก็บ cookie ไว้เอง
4. request ครั้งต่อไป browser แนบ cookie มาเอง  Cookie: JSESSIONID=ABC123
5. server เอา ABC123 ไปหา session -> เจอ USER_ID = 1 -> รู้ว่าเป็นใคร
```

เปรียบเหมือนบัตรคิว: server เก็บข้อมูลจริงไว้ ส่วน browser ถือแค่เลขบัตร (JSESSIONID)

---

## 2. ทำไมต้องแยก folder แบบนี้

แนวคิดนี้เรียกว่า **Layered Architecture** คือแบ่งโค้ดเป็นชั้น ๆ แต่ละชั้นมีหน้าที่เดียว

| ชั้น | folder | หน้าที่ | เปรียบเทียบกับร้านอาหาร |
|---|---|---|---|
| 1 | `controller/` | รับ request และส่ง response | พนักงานรับออเดอร์ |
| 2 | `service/` | ตัดสินใจตามกฎของระบบ | เชฟ |
| 3 | `repository/` | อ่าน/เขียน database | คนดูแลห้องเก็บของ |
| - | `entity/` | หน้าตาข้อมูลใน database | วัตถุดิบในห้องเก็บของ |
| - | `dto/` | หน้าตาข้อมูลที่รับเข้า/ส่งออก | ใบออเดอร์ / จานที่เสิร์ฟ |
| - | `exception/` | error และการจัดการ error | ขั้นตอนเมื่อของหมด |
| - | `config/` | ตั้งค่าและเตรียมเครื่องมือ | เตรียมอุปกรณ์ครัว |

**กฎสำคัญ:** เรียกได้แค่ "ลงล่าง" เท่านั้น

```
Controller → Service → Repository → Database
```

- Controller **ห้าม** เรียก Repository ตรง ๆ (ข้ามเชฟไปหยิบของเอง)
- Repository **ไม่รู้จัก** Service หรือ Controller

**ได้อะไรจากการแยก?**

- **หาโค้ดง่าย:** bug เรื่อง hash รหัสผ่าน ต้องอยู่ใน service แน่นอน
- **แก้ทีละส่วนได้:** เปลี่ยน database จาก H2 เป็น MySQL ไม่ต้องแตะ controller เลย
- **ทดสอบง่าย:** test service ได้โดยไม่ต้องเปิด server

> **ทางเลือกอื่น:** โปรเจกต์ใหญ่ ๆ บางที่แบ่งตาม "feature" แทน เช่น `auth/`, `product/`, `order/`
> แล้วในแต่ละ feature ค่อยมี controller/service/repository
> แต่สำหรับเริ่มเรียน แบบแบ่งตาม layer (แบบนี้) เข้าใจง่ายกว่า

---

## 3. Annotation (@) ที่ต้องรู้จัก

ใน Spring เราไม่ได้ `new` object เอง แต่ใส่ `@` บอก Spring แล้ว Spring จะสร้างและต่อสายให้

| Annotation | ใส่ที่ | ความหมาย |
|---|---|---|
| `@SpringBootApplication` | class หลัก | เริ่มโปรแกรม + สแกนหา class ทุกตัวใน package |
| `@RestController` | class | class นี้รับ HTTP request และตอบเป็น JSON |
| `@RequestMapping("/api/auth")` | class | ทุก method ในนี้ขึ้นต้น URL ด้วย `/api/auth` |
| `@PostMapping("/login")` | method | รับ `POST /api/auth/login` |
| `@GetMapping("/me")` | method | รับ `GET /api/auth/me` |
| `@RequestBody` | parameter | แปลง JSON ใน body ให้เป็น object Java |
| `@Valid` | parameter | ตรวจเงื่อนไข (`@NotBlank`, `@Size`) ก่อนเข้า method |
| `@Service` | class | class นี้เป็น service ให้ Spring สร้างเก็บไว้ |
| `@Transactional` | method | ทำงานกับ database เป็นชุดเดียว พังกลางทางให้ยกเลิกทั้งหมด |
| `@Entity` | class | class นี้คือตารางใน database |
| `@Id` / `@GeneratedValue` | field | primary key และให้ database รันเลขให้ |
| `@Column` | field | ตั้งค่าคอลัมน์ เช่น ห้ามว่าง ห้ามซ้ำ |
| `@Configuration` + `@Bean` | class / method | สร้าง object ให้ Spring เก็บไว้แจกจ่าย |
| `@RestControllerAdvice` | class | ดักจับ error จากทุก controller |
| `@ExceptionHandler(X.class)` | method | ถ้าเกิด error ชนิด X ให้มาทำ method นี้ |

### Dependency Injection (DI): หัวใจของ Spring

ดูใน `AuthService.java`:

```java
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
}
```

เราไม่เคยเขียน `new AuthService(...)` ที่ไหนเลย สิ่งที่เกิดขึ้นตอนโปรแกรมเริ่มคือ

1. Spring เจอ `@Service` → "ต้องสร้าง AuthService"
2. ดู constructor → "ต้องการ UserRepository กับ PasswordEncoder"
3. หา UserRepository (Spring Data สร้างให้จาก interface) และ PasswordEncoder (จาก `@Bean` ใน `PasswordConfig`)
4. ส่งเข้า constructor ให้เอง

เรียกว่า **Constructor Injection** ข้อดีคือ class ไม่ต้องรู้ว่าของที่ใช้ถูกสร้างยังไง

---

## 4. อ่าน Backend ทีละไฟล์

แนะนำให้อ่านตามลำดับนี้ (จากล่างขึ้นบน คือจาก database ขึ้นไปหา controller)

### 4.1 `entity/User.java`: ตาราง users

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;
    ...
}
```

ตอนโปรแกรมเริ่ม Hibernate จะสร้างตารางให้ (เพราะตั้ง `ddl-auto=create-drop` ไว้) หน้าตาประมาณนี้:

```sql
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);
```

สังเกต: ชื่อ field `passwordHash` (camelCase) ถูกแปลงเป็น `password_hash` (snake_case) ให้อัตโนมัติ

**ทำไม constructor เปล่าเป็น `protected`?**
JPA ต้องใช้ constructor เปล่าตอนอ่านข้อมูลจาก database มาสร้าง object
แต่เราไม่อยากให้คนอื่นสร้าง User ว่าง ๆ เลยตั้งเป็น `protected`

**ทำไมไม่มี setter?**
ระบบนี้ไม่มีการแก้ไข user หลังสร้าง ไม่มี setter ก็ป้องกันการแก้ค่าโดยไม่ตั้งใจ

### 4.2 `repository/UserRepository.java`: คุยกับ database

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
```

ไฟล์นี้เป็นแค่ **interface** ไม่มีโค้ดข้างใน แต่ใช้งานได้จริง เพราะ:

- `JpaRepository<User, Long>` แปลว่า "จัดการ entity `User` ที่มี id เป็น `Long`"
  แล้วได้ method สำเร็จรูปมาเลย เช่น `save()`, `findById()`, `findAll()`, `deleteById()`
- method ที่เราตั้งชื่อเอง Spring จะ **อ่านชื่อแล้วสร้าง SQL ให้**:

| ชื่อ method | SQL ที่ได้ |
|---|---|
| `findByUsername(x)` | `SELECT * FROM users WHERE username = x` |
| `existsByUsername(x)` | เช็คว่ามีแถวที่ `username = x` ไหม |
| `findByDisplayNameContaining(x)` | `... WHERE display_name LIKE '%x%'` |

**`Optional<User>` คืออะไร?**
คือกล่องที่ "อาจมี User หรือว่างเปล่า" ใช้แทนการคืน `null` จะได้ถูกบังคับให้คิดว่าถ้าหาไม่เจอต้องทำอะไร

```java
userRepository.findByUsername("somchai")
        .orElseThrow(InvalidCredentialsException::new);  // ถ้าว่าง -> โยน error
```

### 4.3 `dto/`: รูปแบบข้อมูลเข้า/ออก

```java
public record LoginRequest(
        @NotBlank(message = "กรุณากรอก username") String username,
        @NotBlank(message = "กรุณากรอกรหัสผ่าน") String password
) {}
```

**`record` คืออะไร?**
เป็น class แบบย่อของ Java 16+ สำหรับเก็บข้อมูลอย่างเดียว ถ้าเขียนแบบ class ธรรมดาต้องยาวแบบนี้:

```java
public class LoginRequest {
    private final String username;
    private final String password;
    public LoginRequest(String username, String password) { ... }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    // + equals, hashCode, toString
}
```

record เขียนบรรทัดเดียวได้ครบ ข้อต่างคือ getter ไม่มีคำว่า `get` → เรียก `request.username()` ไม่ใช่ `request.getUsername()`

**ทำไมต้องแยก DTO กับ Entity?**

| | Entity (`User`) | DTO (`UserResponse`) |
|---|---|---|
| มี passwordHash | ✅ | ❌ |
| ใช้กับ | database | frontend |

ถ้าส่ง `User` ออกไปตรง ๆ hash ของรหัสผ่านจะหลุดไปถึง browser
`UserResponse.from(user)` เลยทำหน้าที่ "คัดเฉพาะข้อมูลที่ส่งออกได้"

### 4.4 `config/PasswordConfig.java`: ตัวเข้ารหัสรหัสผ่าน

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

**ทำไมห้ามเก็บรหัสผ่านตรง ๆ?** ถ้า database หลุด คนร้ายจะเห็นรหัสผ่านของทุกคนทันที
(และคนส่วนใหญ่ใช้รหัสเดียวกันหลายเว็บ)

BCrypt ทำงานแบบนี้:

```java
passwordEncoder.encode("123456")
// -> "$2a$10$N9qo8uLOickgx2ZMRZoMye..."  (ได้ไม่เหมือนเดิมทุกครั้ง เพราะมี salt สุ่ม)

passwordEncoder.matches("123456", hashในDatabase)  // -> true
passwordEncoder.matches("abcdef", hashในDatabase)  // -> false
```

- **ถอดกลับไม่ได้:** จาก hash ย้อนไปหา "123456" ไม่ได้
- **มี salt:** คนสองคนตั้งรหัสเหมือนกัน hash ก็ไม่เหมือนกัน
- **ช้าโดยตั้งใจ:** ทำให้การเดารหัสทีละล้านครั้งใช้เวลานานมาก

### 4.5 `exception/`: จัดการ error

แทนที่จะเขียน `try/catch` ในทุก method เราใช้วิธี **"โยนแล้วให้คนกลางรับ"**

```java
// ใน AuthService: เจอปัญหาก็โยนเลย
throw new UsernameAlreadyExistsException(request.username());

// ใน GlobalExceptionHandler: รับแล้วแปลงเป็น HTTP response
@ExceptionHandler(UsernameAlreadyExistsException.class)
public ResponseEntity<MessageResponse> handleUsernameExists(UsernameAlreadyExistsException ex) {
    return ResponseEntity.status(HttpStatus.CONFLICT)     // 409
            .body(new MessageResponse(ex.getMessage()));
}
```

ผลที่ frontend ได้รับ:

```
HTTP 409
{ "message": "username 'somchai' ถูกใช้แล้ว" }
```

ตาราง error ทั้งหมดในระบบ:

| Exception | เกิดเมื่อ | HTTP Status |
|---|---|---|
| `MethodArgumentNotValidException` | `@Valid` ตรวจไม่ผ่าน (Spring โยนให้เอง) | 400 Bad Request |
| `InvalidCredentialsException` | username/password ผิด | 401 Unauthorized |
| `NotLoggedInException` | เรียก `/me` ตอนยังไม่ login | 401 Unauthorized |
| `UsernameAlreadyExistsException` | สมัครด้วย username ที่มีแล้ว | 409 Conflict |

**ทำไม exception เหล่านี้ extends `RuntimeException`?**
เพราะ Java ไม่บังคับให้ต้องเขียน `throws` หรือ `try/catch` กับ RuntimeException โค้ดเลยสะอาดกว่า

### 4.6 `service/AuthService.java`: business logic

```java
@Transactional
public UserResponse register(RegisterRequest request) {
    if (userRepository.existsByUsername(request.username())) {      // 1. เช็คซ้ำ
        throw new UsernameAlreadyExistsException(request.username());
    }
    String hash = passwordEncoder.encode(request.password());       // 2. hash
    User saved = userRepository.save(new User(request.username(), hash, request.displayName())); // 3. บันทึก
    return UserResponse.from(saved);                                // 4. แปลงเป็น DTO
}
```

อ่านแล้วเหมือนอ่านขั้นตอนภาษาคน นี่คือเป้าหมายของ service: **เล่าว่าระบบทำอะไร** โดยไม่ต้องสนใจรายละเอียดของ HTTP หรือ SQL

```java
@Transactional(readOnly = true)
public UserResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.username())
            .orElseThrow(InvalidCredentialsException::new);
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
        throw new InvalidCredentialsException();
    }
    return UserResponse.from(user);
}
```

สังเกตว่า "ไม่เจอ username" กับ "รหัสผิด" โยน error **ตัวเดียวกัน** ข้อความเดียวกัน
ถ้าแยกข้อความ คนร้ายจะรู้ว่า username ไหนมีอยู่จริงในระบบ

`InvalidCredentialsException::new` คือ **method reference** ความหมายเท่ากับ `() -> new InvalidCredentialsException()`

### 4.7 `controller/AuthController.java`: ประตูหน้าบ้าน

```java
@PostMapping("/login")
public UserResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
    UserResponse user = authService.login(request);           // ให้ service ตรวจ

    HttpSession oldSession = httpRequest.getSession(false);   // มี session เก่าไหม
    if (oldSession != null) {
        oldSession.invalidate();                              // มีก็ทิ้ง
    }
    HttpSession session = httpRequest.getSession(true);       // สร้างใหม่
    session.setAttribute(SESSION_USER_ID, user.id());         // จด userId ไว้

    return user;                                              // Spring แปลงเป็น JSON ให้
}
```

**`getSession(false)` กับ `getSession(true)` ต่างกันยังไง?**

- `getSession(false)` → มี session อยู่แล้วก็คืนให้ ไม่มีก็คืน `null` (ไม่สร้างใหม่)
- `getSession(true)` → ไม่มีก็สร้างใหม่ให้

**ทำไมต้องทิ้ง session เก่าก่อน?** เพื่อป้องกันการโจมตีที่เรียกว่า *Session Fixation*:
คนร้ายแอบฝัง JSESSIONID ที่ตัวเองรู้ไว้ใน browser เหยื่อ ถ้าเหยื่อ login แล้วใช้ session เดิม
คนร้ายก็ใช้ JSESSIONID นั้นเข้าบัญชีเหยื่อได้ การสร้าง session ใหม่ทุกครั้งที่ login เลยตัดปัญหานี้

**return แบบไหนได้ status อะไร?**

```java
return user;                                                // 200 OK (ค่าเริ่มต้น)
return ResponseEntity.status(HttpStatus.CREATED).body(user); // 201 Created (กำหนดเอง)
```

---

## 5. ไล่ดูการทำงานแต่ละ flow

### 5.1 สมัครสมาชิก

```
[register.html] กรอกฟอร์ม กดปุ่ม
      │
[register.js]   POST /api/auth/register
      │         { "username":"somchai", "password":"123456", "displayName":"สมชาย" }
      ▼
[AuthController.register]
      │  @Valid ตรวจ RegisterRequest ─── ไม่ผ่าน ──▶ 400 "รหัสผ่านต้องยาวอย่างน้อย 6 ตัวอักษร"
      ▼
[AuthService.register]
      │  existsByUsername("somchai") ─── ซ้ำ ──▶ 409 "username 'somchai' ถูกใช้แล้ว"
      │  encode("123456") → "$2a$10$..."
      │  save(new User(...))
      ▼
201 Created  { "id":1, "username":"somchai", "displayName":"สมชาย", "createdAt":"..." }
      │
[register.js]   แสดง "สมัครสำเร็จ" แล้วพาไปหน้า login
```

### 5.2 Login

```
[login.js]  POST /api/auth/login  { "username":"somchai", "password":"123456" }
      ▼
[AuthController.login] → [AuthService.login]
      │  findByUsername ─── ไม่เจอ ──▶ 401
      │  matches(...)   ─── ไม่ตรง ──▶ 401
      ▼
[AuthController] สร้าง session ใหม่ + เก็บ USER_ID = 1
      ▼
200 OK + Set-Cookie: JSESSIONID=ABC123
      │
[login.js]  ไปหน้า /home.html
```

### 5.3 เปิดหน้า Home

```
[home.js]   GET /api/auth/me          (browser แนบ Cookie: JSESSIONID=ABC123 มาเอง)
      ▼
[AuthController.me]
      │  หา session จาก cookie ─── ไม่มี ──▶ 401 → home.js พากลับหน้า login
      │  อ่าน USER_ID = 1
      ▼
[AuthService.getUserById(1)] → findById(1)
      ▼
200 OK { "id":1, "username":"somchai", ... }  → home.js เอาไปแสดงบนหน้า
```

### 5.4 Logout

```
[home.js]  POST /api/auth/logout
      ▼
[AuthController.logout]  session.invalidate()  ← ลบ session ฝั่ง server
      ▼
200 OK { "message": "ออกจากระบบแล้ว" }
```

หลังจากนี้ cookie JSESSIONID=ABC123 ยังอยู่ใน browser แต่ใช้ไม่ได้แล้ว
เพราะ server ลบ session ที่มันชี้ไปทิ้งแล้ว

---

## 6. อ่าน Frontend (HTML + JS ธรรมดา)

### 6.1 แต่ละไฟล์ทำอะไร

| ไฟล์ | หน้าที่ |
|---|---|
| `index.html` / `register.html` / `home.html` | โครงหน้าเว็บ (มีอะไรอยู่บนหน้า) |
| `css/style.css` | หน้าตา (สี ขนาด ตำแหน่ง) |
| `js/api.js` | ฟังก์ชันที่ทุกหน้าใช้ร่วมกัน: `callApi()`, `showMessage()` |
| `js/login.js` ฯลฯ | การทำงานของแต่ละหน้า |

ใน HTML โหลด `api.js` ก่อนเสมอ เพราะไฟล์หลังต้องใช้ฟังก์ชันในนั้น:

```html
<script src="/js/api.js"></script>    <!-- 1. ประกาศ callApi -->
<script src="/js/login.js"></script>  <!-- 2. ใช้ callApi -->
```

### 6.2 `api.js`: ฟังก์ชันกลาง

```js
async function callApi(method, url, body) {
    const options = { method, headers: { "Content-Type": "application/json" } };
    if (body) options.body = JSON.stringify(body);   // object JS → ข้อความ JSON

    const response = await fetch(url, options);       // ยิง request แล้วรอผล
    const data = await response.json().catch(() => null); // ข้อความ JSON → object JS

    if (!response.ok) {                               // status ไม่ใช่ 2xx
        throw new Error(data?.message ?? "เกิดข้อผิดพลาด");
    }
    return data;
}
```

- **`async` / `await`:** การยิง request ต้องรอ server ตอบ `await` แปลว่า "รอตรงนี้จนกว่าจะได้ผล"
  และ function ที่ใช้ `await` ได้ต้องประกาศเป็น `async`
- **`response.ok`:** เป็น `true` ถ้า status 200-299
- ถ้า error ก็ `throw` ออกไป ให้ไฟล์ที่เรียกใช้ `try/catch` เอง (คล้าย Java เลย)

### 6.3 `login.js`: ทีละบรรทัด

```js
const loginForm = document.getElementById("login-form");   // 1. หา <form id="login-form">

loginForm.addEventListener("submit", async (event) => {     // 2. เมื่อกด submit...
    event.preventDefault();                                 // 3. ห้าม browser reload หน้า

    const button = loginForm.querySelector("button");
    button.disabled = true;                                 // 4. กันกดซ้ำ

    try {
        await callApi("POST", "/api/auth/login", {          // 5. ส่งข้อมูลไป
            username: document.getElementById("username").value.trim(),
            password: document.getElementById("password").value,
        });
        window.location.href = "/home.html";                // 6. สำเร็จ → เปลี่ยนหน้า
    } catch (error) {
        showMessage(error.message, "error");                // 7. ไม่สำเร็จ → โชว์ข้อความ
        button.disabled = false;
    }
});
```

**ทำไมต้อง `preventDefault()`?** ปกติ `<form>` กด submit แล้ว browser จะส่งข้อมูลและโหลดหน้าใหม่เอง
เราอยากส่งเองด้วย `fetch` เป็น JSON เลยต้องห้ามพฤติกรรมเดิม

**รูปแบบของ JS ธรรมดา:** หาของบนหน้า (`getElementById`) → ดักเหตุการณ์ (`addEventListener`) → แก้หน้าเอง (`.textContent = ...`)
เรียกว่าการเขียนแบบ **imperative** คือสั่งทีละขั้นว่าต้องทำอะไร

---

## 7. ทำไมโค้ด React ถึงดูแปลก

ถ้าเคยเห็นโค้ด React แล้วรู้สึกว่า "ทำไม HTML ไปอยู่ใน JS?" "ทำไมเขียน `className` แทน `class`?"
ส่วนนี้จะอธิบายโดยเอา **หน้า login เดียวกัน** มาเทียบกันให้ดู

### 7.1 แนวคิดต่างกันตั้งแต่ต้น

| | JS ธรรมดา (โปรเจกต์นี้) | React |
|---|---|---|
| HTML กับ JS | แยกไฟล์ (`.html` + `.js`) | รวมไฟล์เดียว (`.jsx`) |
| การแก้หน้าเว็บ | สั่งเองทีละจุด: "หา element นี้ แล้วเปลี่ยนข้อความ" | บอกแค่ "ถ้าข้อมูลเป็นแบบนี้ หน้าตาควรเป็นแบบนี้" React แก้หน้าให้เอง |
| การแบ่งส่วน | แบ่งตามหน้า (หนึ่ง html ต่อหนึ่งหน้า) | แบ่งเป็น **component** ชิ้นเล็ก ๆ ประกอบกัน |
| รันยังไง | browser อ่านได้เลย | ต้อง **build** ก่อน (เช่นด้วย Vite) เพราะ browser อ่าน JSX ไม่ได้ |

### 7.2 หน้า login: แบบเดิม vs React

**แบบเดิม** (2 ไฟล์ `index.html` + `login.js`):

```html
<form id="login-form">
    <input id="username">
    <input id="password" type="password">
    <p id="message" class="message"></p>
    <button type="submit">เข้าสู่ระบบ</button>
</form>
```

```js
document.getElementById("login-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        await callApi("POST", "/api/auth/login", {
            username: document.getElementById("username").value,
            password: document.getElementById("password").value,
        });
        window.location.href = "/home.html";
    } catch (error) {
        document.getElementById("message").textContent = error.message;
    }
});
```

**แบบ React** (ไฟล์เดียว `LoginPage.jsx`):

```jsx
import { useState } from "react";
import { callApi } from "./api";

export default function LoginPage() {
    // ① state: ข้อมูลที่เปลี่ยนได้ และเมื่อเปลี่ยน React จะวาดหน้าใหม่ให้เอง
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");

    async function handleSubmit(event) {
        event.preventDefault();
        try {
            await callApi("POST", "/api/auth/login", { username, password });
            window.location.href = "/home";
        } catch (error) {
            setMessage(error.message);   // ② แค่เปลี่ยน state ไม่ต้องหา element เอง
        }
    }

    // ③ return หน้าตาออกมาเป็น "HTML" (จริง ๆ คือ JSX)
    return (
        <form onSubmit={handleSubmit}>
            <input value={username} onChange={(e) => setUsername(e.target.value)} />
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
            <p className="message">{message}</p>
            <button type="submit">เข้าสู่ระบบ</button>
        </form>
    );
}
```

### 7.3 จุดที่ "ดูแปลก" แต่ละจุด

**① ทำไม HTML ไปอยู่ใน `return` ของ function?**
นั่นไม่ใช่ HTML จริง แต่เป็น **JSX** หน้าตาเหมือน HTML แต่สุดท้ายถูกแปลงเป็น JavaScript

```jsx
<p className="message">{message}</p>
// ถูกแปลงเป็นประมาณ:
React.createElement("p", { className: "message" }, message)
```

component หนึ่งตัวก็คือ **function ที่คืนค่าหน้าตา** ออกมา

**② ทำไม `className` ไม่ใช่ `class`? `htmlFor` ไม่ใช่ `for`?**
เพราะ JSX คือ JavaScript และ `class` กับ `for` เป็นคำสงวนของ JS (`class Foo {}`, `for (...)`)
React เลยต้องใช้ชื่ออื่น

**③ ปีกกา `{ }` คืออะไร?**
แปลว่า "ตรงนี้เป็นโค้ด JavaScript" เช่น `{message}` คือเอาค่าตัวแปร `message` มาแสดง

**④ `useState` คืออะไร? ทำไมได้ของออกมา 2 อย่าง?**

```jsx
const [message, setMessage] = useState("");
//     ค่าปัจจุบัน   ฟังก์ชันเปลี่ยนค่า      ค่าเริ่มต้น
```

ถ้าเปลี่ยนตัวแปรธรรมดา (`message = "x"`) React ไม่รู้ตัว หน้าเว็บก็ไม่เปลี่ยน
ต้องเรียก `setMessage("x")` React ถึงรู้ว่า "ข้อมูลเปลี่ยนแล้ว ต้องวาดใหม่" ฟังก์ชันที่ขึ้นต้นด้วย `use` เรียกว่า **Hook**

**⑤ ทำไม input ต้องมี `value` และ `onChange`?**
React อยากให้ **state เป็นตัวจริง** ส่วนช่อง input เป็นแค่ภาพสะท้อนของ state
(เรียกว่า *controlled component*) ทุกครั้งที่พิมพ์ → `onChange` → `setUsername` → React วาดช่องใหม่ด้วยค่าล่าสุด
เลยไม่ต้อง `getElementById("username").value` อีก

**⑥ `onSubmit={handleSubmit}` แทน `addEventListener`**
React ผูก event ไว้ในตัว JSX เลย ส่ง function เข้าไปตรง ๆ (ห้ามใส่ `()` ไม่งั้นมันจะถูกเรียกทันที)

**⑦ `import` / `export` ข้างบน-ล่าง**
React แบ่งโค้ดเป็นไฟล์เล็ก ๆ (module) แต่ละไฟล์ `export` ของที่ให้คนอื่นใช้ แล้วอีกไฟล์ `import` มาใช้
ต่างจากโปรเจกต์นี้ที่ใช้ `<script>` หลายตัวแล้วอาศัยว่าทุกฟังก์ชันเป็น global

### 7.4 หน้า Home: เห็นความต่างชัดขึ้น

**แบบเดิม:** ได้ข้อมูลแล้วต้องไปใส่ทีละช่อง

```js
const user = await callApi("GET", "/api/auth/me");
document.getElementById("display-name").textContent = user.displayName;
document.getElementById("username").textContent = user.username;
document.getElementById("user-id").textContent = user.id;
```

**แบบ React:** เก็บ user ไว้ใน state ทีเดียว แล้วเขียนว่าหน้าตาควรเป็นยังไง

```jsx
import { useEffect, useState } from "react";

export default function HomePage() {
    const [user, setUser] = useState(null);

    // useEffect: "ทำงานนี้หลังจากวาดหน้าครั้งแรก" ([] = ทำแค่ครั้งเดียว)
    useEffect(() => {
        callApi("GET", "/api/auth/me")
            .then(setUser)
            .catch(() => (window.location.href = "/"));
    }, []);

    if (user === null) return <p>กำลังโหลด...</p>;   // ยังไม่ได้ข้อมูล → แสดงแบบนี้

    return (                                          // ได้ข้อมูลแล้ว → แสดงแบบนี้
        <main className="card">
            <h1>สวัสดี, {user.displayName}</h1>
            <p>Username: {user.username}</p>
            <p>User ID: {user.id}</p>
        </main>
    );
}
```

ยิ่งหน้าเว็บซับซ้อน (ข้อมูลเยอะ เปลี่ยนบ่อย) วิธีของ React ยิ่งได้เปรียบ
เพราะไม่ต้องคอยจำว่าตอนข้อมูลเปลี่ยนต้องไปแก้ element ไหนบ้าง

### 7.5 ฝั่ง Spring Boot ต้องเปลี่ยนไหมถ้าใช้ React?

**ไม่ต้องเปลี่ยน controller/service/repository เลย** นี่คือข้อดีของการทำ backend เป็น REST API
ใครจะมาเรียก (HTML ธรรมดา, React, แอปมือถือ) ก็ใช้ API ชุดเดิมได้หมด

แต่มีเรื่องเดียวที่ต้องระวัง: ตอนพัฒนา React มักรันแยกที่ port อื่น (Vite = `5173`) ส่วน Spring อยู่ `8080`
browser จะมองว่าเป็น **คนละเว็บ** และจะบล็อก request (CORS) รวมถึงไม่ส่ง cookie session ไปให้

วิธีที่ง่ายที่สุดคือให้ Vite ส่งต่อ `/api` ไปหา Spring (proxy) ใน `vite.config.js`:

```js
export default {
    server: {
        proxy: { "/api": "http://localhost:8080" },
    },
};
```

browser จะคิดว่าคุยกับ `5173` ที่เดียว cookie ก็ทำงานได้ปกติ

---

## 8. คำศัพท์

| คำ | ความหมาย |
|---|---|
| **Bean** | object ที่ Spring สร้างและดูแลให้ |
| **Dependency Injection** | Spring ส่งของที่ class ต้องใช้เข้ามาให้ ไม่ต้อง `new` เอง |
| **Entity** | class ที่ผูกกับตารางใน database |
| **DTO** | class สำหรับรับ/ส่งข้อมูลผ่าน API |
| **JPA / Hibernate** | เครื่องมือแปลง object Java ↔ แถวใน database โดยไม่ต้องเขียน SQL เอง |
| **Repository** | ชั้นที่ทำงานกับ database |
| **Session** | ข้อมูลของผู้ใช้แต่ละคนที่ server เก็บไว้ระหว่าง request |
| **Cookie** | ข้อมูลเล็ก ๆ ที่ browser เก็บและส่งกลับไปให้ server ทุกครั้ง |
| **Hash** | การแปลงข้อมูลทางเดียว ถอดกลับไม่ได้ |
| **HTTP Status** | ตัวเลขบอกผลลัพธ์: 2xx สำเร็จ, 4xx ผู้ใช้ผิด, 5xx server พัง |
| **JSON** | รูปแบบข้อความสำหรับส่งข้อมูล เช่น `{ "name": "สมชาย" }` |
| **JSX** | syntax ของ React ที่เขียนหน้าตาคล้าย HTML ไว้ใน JavaScript |
| **State** (React) | ข้อมูลใน component ที่เปลี่ยนแล้ว React วาดหน้าใหม่ให้ |
| **CORS** | กฎของ browser ที่บล็อกการเรียก API ข้ามเว็บ (ข้าม domain/port) |
