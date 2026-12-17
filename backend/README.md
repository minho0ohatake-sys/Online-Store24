# Backend — ONLINE STORE24

Spring Boot 4.2 · Java 17 · Spring Security + JWT · Spring Data JPA · MySQL 8 · VNPay Sandbox · Apache POI

---

## 1. Yêu cầu

- JDK 17+ (đã test Java 21)
- Maven 3.9+
- MySQL 8 (hoặc Docker)
- Database đã import `src/main/resources/db/01_schema.sql` + `02_seed.sql`

---

## 2. Chạy local

```bash
# 1. từ thư mục gốc project
docker compose up -d

# 2. cấu hình (tùy chọn)
cp .env.example .env

# 3. chạy backend
cd backend
mvn spring-boot:run
```

API: <http://localhost:8080/api>

Backend tự đọc `.env` ở thư mục gốc hoặc trong `backend/` nếu có
(`spring.config.import=optional:file:../.env[.properties]`).

### Chạy bằng Docker

```bash
cd ..
docker compose --profile app up -d --build
```

---

## 3. Biến môi trường

| Biến | Mặc định | Ghi chú |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3310/online_store24...` | Khi chạy Docker: `jdbc:mysql://mysql:3306/...` |
| `DB_USERNAME` / `DB_PASSWORD` | `store24` / `store24` | Fallback `MYSQL_USER` / `MYSQL_PASSWORD` |
| `JWT_SECRET` | chuỗi dev | Phải ≥ 32 ký tự khi chạy thật |
| `JWT_EXPIRATION_MS` | `28800000` (8h) | |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:8082` | |
| `UPLOAD_DIR` | `uploads` | Ảnh lưu tại `uploads/images` |
| `VNP_TMN_CODE` / `VNP_HASH_SECRET` | rỗng | Lấy từ merchant sandbox |
| `VNP_RETURN_URL` | `http://localhost:8080/api/payments/vnpay/return` | |
| `VNP_FRONTEND_RESULT_URL` | `http://localhost:5173/payment-result` | |
| `VNP_UPDATE_ON_RETURN` | `true` | Demo local khi IPN không tới được |
| `LOCATION_API_URL` | `https://provinces.open-api.vn/api/v1` | |

---

## 4. Tài khoản demo

| Username | Mật khẩu | Vai trò |
|---|---|---|
| `admin` | `Admin@123` | ADMIN |
| `customer` | `Customer@123` | CUSTOMER |
| `customer2` | `Demo@123` | CUSTOMER |

Nếu database trống, `DataSeeder` tự tạo role ADMIN/CUSTOMER và tài khoản admin.

---

## 5. Test & build

```bash
mvn test
mvn package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

---

## 6. Cấu trúc code

```text
src/main/java/com/devcamp/apionline_store/backend/
├── config/       SecurityConfig, CORS, JPA auditing, static upload, VNPay, DataSeeder
├── controller/   Auth, Product, Order, Review, Payment, File, Location
│   └── admin/    Product, Customer, Order, Review, User, Report, Dashboard
├── dto/          request/response records
├── entity/       map 17 bảng + enum trạng thái
├── repository/   JpaRepository, specification, query báo cáo
├── security/     JwtUtil, JwtAuthFilter, UserPrincipal, UserDetailsService
├── service/      Auth, Product, Order, Payment, Review, Report, Excel, Location…
├── job/          Hủy đơn VNPAY quá hạn
├── exception/    ApiException + GlobalExceptionHandler
└── util/         VNPayUtils, PhoneUtils, OrderCodeGenerator
```

---

## 7. API

Xem [`postman/README.md`](../postman/README.md) và collection Postman trong `postman/` để có danh sách endpoint, payload mẫu và cách test.

---

## 8. Đã hoàn thành

- JWT auth: register / login / logout / me, phân quyền ADMIN–CUSTOMER.
- Sản phẩm: list + filter + phân trang + sort + detail + gallery.
- Địa chỉ 3 cấp (proxy + cache).
- Upload ảnh.
- Giỏ → tạo đơn transaction, khóa tồn kho, upsert khách theo SĐT.
- Đơn của tôi + hồ sơ khách.
- VNPay sandbox: tạo URL, verify HMAC-SHA512, Return, IPN idempotent, retry, hủy đơn quá hạn + hoàn kho.
- Review: chỉ khi đã mua, 1 review/sản phẩm, cập nhật rating.
- Admin CRUD sản phẩm / khách / đơn / review / user.
- Dashboard, báo cáo doanh thu ngày/tuần/tháng, báo cáo khách + hạng, export Excel.
- Error handler, validation, CORS, unit test cơ bản.

## 9. Chưa làm (P1/bonus)

- Swagger/OpenAPI.
- VNPay `querydr` / `refund`.
- Audit log đầy đủ (mới có lịch sử trạng thái đơn).
- Test bao phủ toàn bộ API (mới có unit test utils/tier + context test).
