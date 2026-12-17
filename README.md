# ONLINE STORE24 — Capstone Project

Website bán thiết bị âm thanh (tai nghe, loa) gồm 2 phần:

- **Store** cho khách hàng: trang chủ, danh mục + bộ lọc, chi tiết sản phẩm, giỏ hàng, đặt hàng, thanh toán COD/VNPay, đơn hàng của tôi, đánh giá sản phẩm.
- **Admin** (AdminLTE): quản lý sản phẩm, khách hàng, đơn hàng, đánh giá; báo cáo doanh thu và khách hàng kèm biểu đồ, xuất Excel.

| Thành phần | Công nghệ |
|---|---|
| Backend | Spring Boot 4.2, Java 17, Spring Security + JWT, Spring Data JPA |
| Database | MySQL 8.0 (InnoDB, utf8mb4) |
| Frontend | React (Vite), Bootstrap 5, AdminLTE, Recharts |
| Thanh toán | COD + VNPay Sandbox |
| Excel | Apache POI |

---

## Trạng thái hiện tại

| Hạng mục | Backend | Frontend |
|---|---|---|
| Setup / Docker | ✅ | 🟡 Bước 4/14 |
| Database (17 bảng + seed) | ✅ | — |
| Đăng ký / đăng nhập / phân quyền | ✅ | ⏳ |
| Sản phẩm + lọc + phân trang | ✅ | ⏳ |
| Giỏ hàng / checkout / đơn hàng | ✅ | ⏳ |
| VNPay Sandbox (URL / Return / IPN) | ✅ | ⏳ |
| Admin CRUD + dashboard | ✅ | ⏳ |
| Báo cáo + Excel + review | ✅ | ⏳ |
| QA / README / slide | 🟡 | ⏳ |

> Backend đã chạy được toàn bộ luồng nghiệp vụ chính. Frontend đang ở **Bước 4/14** (đã xong khởi tạo + đăng nhập/đăng ký/phân quyền + layout store + trang chủ; tiếp theo là danh mục sản phẩm có bộ lọc).

---

## Cấu trúc thư mục

```text
online_store24/
├── docker-compose.yml          # MySQL + phpMyAdmin (+ backend/frontend profile app)
├── .env.example                # biến môi trường (copy thành .env)
├── backend/
│   ├── Dockerfile
│   ├── README.md               # hướng dẫn chạy backend
│   ├── pom.xml
│   └── src/main/
│       ├── java/...            # config, controller, service, entity, repository…
│       └── resources/
│           ├── application.properties
│           └── db/
│               ├── 01_schema.sql
│               └── 02_seed.sql
├── frontend/
│   ├── README.md               # hướng dẫn chạy & trạng thái từng bước
│   ├── package.json
│   ├── vite.config.js
│   ├── Dockerfile              # dùng khi build Docker
│   ├── nginx.conf
│   └── src/                    # main.jsx, App.jsx, api/, pages/, styles/…
├── postman/
│   ├── ONLINE_STORE24.postman_collection.json
│   ├── ONLINE_STORE24.postman_environment.json
│   └── README.md               # hướng dẫn import & test
├── docs/                       # tài liệu nội bộ (không đưa lên Git)
├── PLAN.md                     # kế hoạch tổng thể
└── README.md
```

---

## Chạy database

### Cách 1 — Docker (khuyến nghị)

```bash
cp .env.example .env      # tùy chọn
docker compose up -d
```

| Dịch vụ | Địa chỉ | Tài khoản |
|---|---|---|
| MySQL | `localhost:3310` | `root/root` hoặc `store24/store24` |
| phpMyAdmin | <http://localhost:8081> | `root/root` hoặc `store24/store24` |

Schema + seed tự chạy khi volume còn trống. Reset:

```bash
docker compose down -v && docker compose up -d
```

### Cách 2 — phpMyAdmin

1. Import `backend/src/main/resources/db/01_schema.sql`.
2. Import `backend/src/main/resources/db/02_seed.sql`.
3. Database tên `online_store24`.

### Cách 3 — dòng lệnh

```bash
mysql -u root -p < backend/src/main/resources/db/01_schema.sql
mysql -u root -p < backend/src/main/resources/db/02_seed.sql
```

---

## Chạy backend

```bash
cd backend
mvn spring-boot:run
```

- API: <http://localhost:8080/api>
- Tài liệu API: [`postman/README.md`](postman/README.md) + collection Postman trong `postman/`
- Hướng dẫn chi tiết: [`backend/README.md`](backend/README.md)

Chạy bằng Docker:

```bash
docker compose --profile app up -d --build
```

Test:

```bash
cd backend
mvn test
```

---

## Chạy frontend

```bash
cd frontend
npm install
cp .env.example .env    # nếu chưa có .env
npm run dev
```

- URL: <http://localhost:5173>
- Backend cần chạy tại `http://localhost:8080`.
- Hướng dẫn & trạng thái từng bước: [`frontend/README.md`](frontend/README.md)

---

## Tài khoản demo

| Vai trò | Username | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin` | `Admin@123` |
| Khách hàng | `customer` | `Customer@123` |
| Khách hàng | `customer2` | `Demo@123` |

---

## Tài liệu

- [Kế hoạch tổng thể](PLAN.md)
- [Backend README](backend/README.md)
- [Frontend README](frontend/README.md)
- [Postman collection + hướng dẫn](postman/README.md)

---

## Quy ước commit

```text
feat(scope): mô tả ngắn
fix(scope): mô tả ngắn
docs(scope): mô tả ngắn
test(scope): mô tả ngắn
chore(scope): mô tả ngắn
```

Ví dụ: `feat(auth): thêm API đăng nhập JWT`, `fix(cart): chặn vượt tồn kho`.
