# KẾ HOẠCH DỰ ÁN ONLINE STORE24

> Backend: Spring Boot (JWT + MySQL) · Frontend khách hàng: React (Vite) + Bootstrap · Trang quản trị: AdminLTE · Thanh toán: COD + VNPay Sandbox
> Cách làm: **không giới hạn thời gian — chia theo phase**; lịch 7 ngày ở mục 7 chỉ là baseline tham khảo.
> Trạng thái hiện tại: **Database đã xong** (schema + seed + tài liệu + kiểm thử) và **Backend P0 đã xong** (JWT, sản phẩm, đơn hàng, VNPay, review, admin, báo cáo, Excel). Frontend là bước tiếp theo.

**Tài liệu liên quan**

| Tài liệu | Nội dung |
|---|---|
| `docs/API.md` (nội bộ, không đưa lên Git) | Danh sách endpoint, payload mẫu, mã lỗi |
| [`postman/README.md`](postman/README.md) | Postman collection 49 request + hướng dẫn test VNPay |
| `docs/database.md` (nội bộ) | ERD, từ điển dữ liệu, ràng buộc, trạng thái, seed, cách import |
| `docs/vnpay-sandbox.md` (nội bộ) | Luồng VNPay, chữ ký, Return/IPN, mapping DB, test matrix |
| `docs/TRELLO_TASKS.md` (nội bộ) | Danh sách card Trello theo phase, ước lượng giờ, DoD |
| `docs/TRELLO_3_BOARDS.md` (nội bộ) | 3 board riêng: Database (bảng), Backend (file/API), Frontend (file/trang) |
| [`backend/src/main/resources/db/`](backend/src/main/resources/db/) | `01_schema.sql`, `02_seed.sql` |

---

## 1. Mục tiêu & phạm vi

### 1.1. Yêu cầu bắt buộc (theo đề + bổ sung)

| Nhóm | Chức năng |
|---|---|
| Khách hàng | Xem trang chủ, danh mục sản phẩm (phân trang, lọc theo tên/giá/loại/rating), chi tiết sản phẩm, giỏ hàng (thêm/giảm/xóa), đặt hàng, nhập thông tin người mua, xem đơn hàng của tôi, đánh giá & review sản phẩm đã mua |
| Tài khoản | Đăng ký, đăng nhập, đăng xuất, phân quyền Admin / Khách hàng |
| Thanh toán | COD + **VNPay Sandbox** (payment URL, Return URL, IPN, tra cứu/hoàn tiền nếu còn thời gian) |
| Quản trị (AdminLTE) | CRUD sản phẩm, khách hàng, đơn hàng; báo cáo doanh thu theo ngày/tuần/tháng + biểu đồ + xuất Excel; báo cáo khách hàng (bar chart), lọc theo tổng tiền & số đơn, xếp hạng Bạch kim/Vàng/Bạc/Vip, xuất Excel; xem/xóa review |
| Khác | 2 project GitLab (backend/frontend), commit từng task, README có link slide |

### 1.2. Ngoài phạm vi

- Gửi mail giao dịch, upload ảnh lên cloud (dùng local), đa ngôn ngữ (rubric yêu cầu 1 ngôn ngữ).
- Quản lý nhân viên/phòng ban đầy đủ (chỉ giữ bảng theo ERD, không làm UI).
- Refresh token nâng cao, OAuth2 social login.
- Hoàn tiền tự động qua VNPay: chỉ làm ở mức điểm cộng (`querydr`/`refund`), không xử lý tranh chấp.

### 1.3. Quy ước

- Tiền tệ: `DECIMAL(12,2)`, hiển thị VND (`Intl.NumberFormat('vi-VN')`).
- Ngày giờ: `DATETIME`, backend trả ISO-8601, frontend format `dd/MM/yyyy HH:mm`.
- Ngôn ngữ UI: **tiếng Việt 100%** (kể cả footer, placeholder, label admin, thông báo lỗi); code/comment/biến: tiếng Anh.
- Tên store/logo tự chọn (gợi ý: **Store24 Audio** — bán tai nghe, loa; không dùng tên Devcamp/Bootcamp).

### 1.4. Bổ sung bắt buộc từ file tiêu chí đánh giá (rubric)

Rubric yêu cầu thêm những điểm sau — đưa thẳng vào task, không để cuối tuần mới xử lý:

- **Một ngôn ngữ duy nhất trên UI.** Mockup dùng tiếng Anh chỉ để tham khảo bố cục; sản phẩm nộp phải dịch toàn bộ nhãn sang tiếng Việt (kể cả `ADD TO CART` → `Thêm vào giỏ`, footer, tên cột bảng admin). Không trộn Việt–Anh.
- **Giỏ hàng bền vững:** reload không mất; icon giỏ hiển thị **số lượng mặt hàng khác nhau** (không phải tổng số lượng); validate tồn kho khi thêm.
- **Checkout có địa chỉ dạng search & select 3 cấp** (quốc gia → tỉnh/thành → quận/huyện → phường/xã) lấy từ API location (vd `https://provinces.open-api.vn/api/`), có ô tìm kiếm.
- **Không `console.log`, không `alert()`** trong bản nộp; dùng toast/inline message.
- **Admin CRUD đúng concept:** mỗi trang **1 bảng**, có tìm kiếm/lọc + phân trang **backend**, nút thêm/sửa/xóa rõ ràng, xóa mềm (điểm cộng).
- **API upload ảnh** (lưu local `uploads/` + static resource) và dùng cho form sản phẩm.
- **REST URL đúng chuẩn**, validate trả lỗi rõ ràng; **unit test API** (điểm cộng); **`.env`** cho DB/JWT (điểm cộng).
- **Responsive** đủ PC/laptop, tablet, mobile; demo không phát sinh lỗi.
- Slide phải có: tên dự án, **sơ đồ kiến trúc, công nghệ, sơ đồ chức năng, sơ đồ ERD**.

---

## 2. Kiến trúc & công nghệ

```
┌──────────────────────────┐        ┌──────────────────────────┐
│  React store (Vite)      │        │  Admin (React + AdminLTE)│
│  localhost:5173          │        │  localhost:5173/admin    │
│  Bootstrap 5, axios      │        │  Recharts, Bootstrap 5   │
└────────────┬─────────────┘        └────────────┬─────────────┘
             │  REST JSON / JWT (Bearer)         │
             └───────────────┬───────────────────┘
                             ▼
                 ┌───────────────────────────┐
                 │ Spring Boot 4.x (Java 17) │
                 │ Spring Web / Security     │
                 │ Spring Data JPA           │
                 │ Apache POI (Excel)        │
                 └─────────────┬─────────────┘
                               ▼
                        ┌─────────────┐
                        │   MySQL 8   │
                        └─────────────┘
```

| Thành phần | Lựa chọn | Ghi chú |
|---|---|---|
| Backend | Spring Boot 4.2.0, Java 17 | `pom.xml` hiện **thiếu** `spring-boot-starter-web`, `spring-boot-starter-security`, Lombok, JWT lib → bổ sung ngay Ngày 1. Nếu Maven không resolve được 4.2.0 thì hạ về 4.0.x/3.5.x. |
| Security | Spring Security 6/7 + JWT (jjwt hoặc Nimbus) | Code mẫu trong `springsecurity-jwt-mysql.zip` dùng `javax.*` + `WebSecurityConfigurerAdapter` (đã bị xóa) → **phải viết lại** theo `SecurityFilterChain` + `jakarta.*`. |
| CSDL | MySQL 8 + phpMyAdmin | Tạo schema bằng script SQL, `ddl-auto=validate` (không dùng `update` khi đã có script). |
| Frontend | React 18/19 + Vite, Bootstrap 5, axios, react-router-dom | Store và Admin chung 1 app, tách route `/admin`. |
| Admin UI | AdminLTE 4 (static assets) | AdminLTE 4 không còn phụ thuộc jQuery; import CSS/JS vào layout React. |
| Biểu đồ | Recharts | Bar/Line chart cho doanh thu & khách hàng. |
| Excel | Apache POI (`XSSFWorkbook`) | Xuất tại backend, frontend tải blob. |
| Docker | Docker Compose | MySQL + phpMyAdmin mặc định; backend/frontend qua profile `app`. |

### Cấu trúc thư mục dự kiến

```
online_store24/
├── docker-compose.yml     # MySQL + phpMyAdmin (+ backend/frontend profile app)
├── .env.example
├── backend/
│   ├── Dockerfile
│   └── src/main/java/com/devcamp/apionline_store/backend/
│       ├── config/        # SecurityConfig, CorsConfig, DataSeeder
│       ├── controller/    # Auth, Product, Order, Review, Admin...
│       ├── dto/           # request/response (không trả entity thô)
│       ├── entity/        # User, Role, Token, Product, Customer, Order...
│       ├── repository/
│       ├── security/      # JwtUtil, JwtAuthFilter, UserPrincipal
│       ├── service/ + impl/
│       └── exception/     # GlobalExceptionHandler, ApiException
│   └── src/main/resources/
│       ├── application.properties
│       └── db/
│           ├── 01_schema.sql
│           └── 02_seed.sql
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── src/
│       ├── api/           # axios client + các module gọi API
│       ├── components/    # Header, Footer, ProductCard, CartDrawer, ProtectedRoute
│       ├── context/       # AuthContext, CartContext
│       ├── layouts/       # StoreLayout, AdminLayout
│       ├── pages/
│       │   ├── store/     # Home, ProductList, ProductDetail, Cart, Checkout, MyOrders, OrderSuccess, Profile
│       │   ├── auth/      # Login, Register
│       │   ├── admin/     # Dashboard, Products, Customers, Orders, RevenueReport, CustomerReport, Reviews, Users
│       │   └── NotFoundPage.jsx, ForbiddenPage.jsx
│       └── utils/
├── docs/                  # database.md, vnpay-sandbox.md, TRELLO_TASKS.md, slide.pdf, postman
├── PLAN.md
└── README.md
```

---

## 3. Thiết kế cơ sở dữ liệu

### 3.1. Bảng theo ERD đề bài (giữ tên + quan hệ)

| Bảng | Khóa chính | Cột chính | Quan hệ |
|---|---|---|---|
| `product_lines` | `id` | `product_line`, `description` | 1-n `products` |
| `products` | `id` | `product_code`, `product_name`, `product_description`, `product_line_id`, `product_scale`, `product_vendor`, `quantity_in_stock`, `buy_price`, `image_url` (bổ sung), `created_at` | n-1 `product_lines` |
| `customers` | `id` | `last_name`, `first_name`, `phone_number` (**unique**), `address`, `city`, `district`, `ward`, `state`, `postal_code`, `country`, `sales_rep_employee_number`, `credit_limit`, `user_id` (bổ sung, nullable) | 1-n `orders`; 1-1 `users` (khách) |
| `employees` | `id` | `last_name`, `first_name`, `extension`, `email`, `office_code`, `report_to`, `job_title` | (chỉ seed dữ liệu) |
| `offices` | `id` | `city`, `phone`, `address_line`, `state`, `country`, `territory` | - |
| `orders` | `id` | `order_date`, `required_date`, `shipped_date`, `status`, `comments`, `customer_id`, `total_amount` (bổ sung) | n-1 `customers`; 1-n `order_details`, `payments` |
| `order_details` | `id` | `order_id`, `product_id`, `quantity_order`, `price_each` | n-1 `orders`, `products` |
| `payments` | `id` | `customer_id`, `check_number`, `payment_date`, `amount` | n-1 `customers` |

### 3.2. Bảng bổ sung cho chức năng

| Bảng | Mục đích | Cột chính |
|---|---|---|
| `users` | Tài khoản đăng nhập | `id`, `username` unique, `password` (BCrypt), `full_name`, `email`, `phone`, `enabled`, `created_at` |
| `roles` | Vai trò | `id`, `role_key` (`ADMIN`, `CUSTOMER`), `role_name` |
| `permissions` | (tùy chọn, theo mẫu) | `id`, `permission_key`, `permission_name` |
| `user_roles` | n-n user-role | `user_id`, `role_id` |
| `role_permissions` | n-n role-permission | `role_id`, `permission_id` |
| `tokens` | Lưu JWT để logout/revoke | `id`, `token` (varchar 1000), `token_exp_date`, `created_by` |
| `reviews` | Đánh giá sản phẩm | `id`, `product_id`, `customer_id`, `user_id`, `rating` (1–5), `comment`, `created_at`; unique (`user_id`, `product_id`) |

### 3.3. Quy tắc nghiệp vụ quan trọng

- **Checkout (đề mục 7):** chuẩn hóa SĐT (bỏ khoảng trắng, `+84` → `0`). Nếu SĐT đã tồn tại → cập nhật thông tin khách + gắn order mới; nếu chưa → tạo `customers` mới rồi tạo order.
- **Liên kết tài khoản:** nếu đã đăng nhập, gán `customers.user_id` (nếu chưa có) để "Đơn hàng của tôi" hoạt động; khách vãng lai vẫn đặt được (order có `customer_id`, `user_id=null`).
- **Giỏ hàng:** lưu `localStorage` (key `cart`), không cần API; số lượng không vượt `quantity_in_stock`.
- **Đánh giá:** chỉ khách đã có order `status = 'COMPLETED'` chứa sản phẩm đó mới được review; mỗi user 1 review/sản phẩm; rating 1–5.
- **Thanh toán:** COD ghi nhận khi giao thành công; VNPay xác thực bằng **IPN**, không chốt bằng Return URL; mỗi đơn tối đa 1 payment `SUCCESS` (ràng buộc DB).
- **Xếp hạng khách hàng** (tổng `total_amount` các order không hủy):
  `> 50.000.000` → Bạch kim; `> 20.000.000` → Vàng; `> 10.000.000` → Bạc; `> 5.000.000` → Vip; còn lại → Thường.
- **Doanh thu:** tổng `orders.total_amount` (hoặc `SUM(order_details)`), nhóm theo `DATE(order_date)` / tuần ISO / tháng; loại order `CANCELLED`.
- **Xóa mềm:** dùng cột `deleted` cho sản phẩm/khách/review, tránh mất dữ liệu order.

> Schema + seed đã hoàn thành tại [`backend/src/main/resources/db/`](backend/src/main/resources/db/); chi tiết ràng buộc xem `docs/database.md` (nội bộ); thanh toán xem `docs/vnpay-sandbox.md` (nội bộ).

---

## 4. Thiết kế xác thực & phân quyền (ưu tiên số 1)

### 4.1. Luồng

```
Đăng ký: username/password/fullName/phone → validate → BCrypt → users + ROLE_CUSTOMER → (tạo customers nếu có phone)
Đăng nhập: username/password → so khớp BCrypt → tạo JWT (HS256, hết hạn 8h) → lưu t_token → trả { token, user, roles }
Gọi API:  Authorization: Bearer <jwt> → JwtAuthFilter → verify chữ ký + hạn + token còn trong DB → set SecurityContext
Đăng xuất: xóa token khỏi DB → frontend xóa localStorage → về /login
```

### 4.2. Backend cần làm (khác biệt so với code mẫu)

| Hạng mục | Việc cần làm |
|---|---|
| `pom.xml` | Thêm `spring-boot-starter-web` (Boot 4: `spring-boot-starter-webmvc`), `spring-boot-starter-security`, `jjwt-api/impl/jackson` (hoặc `nimbus-jose-jwt`), `lombok`, `spring-boot-starter-test`, `spring-security-test` |
| `SecurityConfig` | Bean `SecurityFilterChain`; `csrf.disable()`, `sessionCreationPolicy(STATELESS)`, `cors()`, `authorizeHttpRequests`: permitAll cho `/api/auth/**`, `GET /api/products/**`, `GET /api/product-lines/**`, `GET /api/products/*/reviews`, `POST /api/orders`; `hasRole("ADMIN")` cho `/api/admin/**`; còn lại authenticated. Thêm `@EnableMethodSecurity`. |
| `JwtAuthFilter` | `OncePerRequestFilter`, đọc `Bearer`/`Token`, parse bằng `jakarta.servlet.*`; set `UsernamePasswordAuthenticationToken` với authority `ROLE_...` (lưu ý không prefix 2 lần) |
| `JwtUtil` | Secret đọc từ `application.properties`/env (`>= 32 bytes`), exp 8h; hàm `generateToken`, `getUserFromToken`, `isValid` |
| `UserPrincipal` | `implements UserDetails`, chứa `id`, `username`, `password`, `authorities`, `fullName` |
| `AuthController` | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` — **không** trả entity `User` (tránh lộ password) |
| `DataSeeder` | Tạo `ROLE_ADMIN`, `ROLE_CUSTOMER`; tài khoản `admin/Admin@123`; 1–2 khách demo; ~20 sản phẩm mẫu (JBL, Sony, Apple…) |
| Ngoại lệ | `@RestControllerAdvice`: 400 (validate), 401 (sai tài khoản/token), 403, 404, 409 (trùng username/SĐT), 500; body `{ timestamp, status, message, path }` |

### 4.3. API xác thực

| Method | Endpoint | Body | Trả về |
|---|---|---|---|
| POST | `/api/auth/register` | `{ username, password, fullName, phone, email }` | `201 { id, username, fullName, roles }` |
| POST | `/api/auth/login` | `{ username, password }` | `200 { token, tokenType: "Bearer", expiresAt, user: { id, username, fullName, roles } }` |
| POST | `/api/auth/logout` | Header token | `204` |
| GET | `/api/auth/me` | Header token | `200 { id, username, fullName, roles }` |

Quy tắc validate: username 4–50 ký tự chữ/số; password ≥ 6; phone `^(0|\+84)\d{9,10}$`; trùng username → 409; sai mật khẩu → 401 với message "Tài khoản hoặc mật khẩu không chính xác".

### 4.4. Frontend auth

- `AuthContext`: `login()`, `register()`, `logout()`, `user`, `token`; khởi tạo từ `localStorage` khi reload.
- `axiosClient`: `baseURL = import.meta.env.VITE_API_URL || http://localhost:8080/api`; request interceptor gắn `Authorization`; response interceptor: `401` → logout + redirect `/login` (trừ khi đang gọi login).
- `ProtectedRoute` nhận `role="ADMIN" | "CUSTOMER"`: chưa đăng nhập → `/login?redirect=...`; sai role → 403 page.
- Redirect sau login: Admin → `/admin`, Khách → trang trước đó hoặc `/`.
- Trang Login/Register: cùng style mockup (header logo, form card trắng, nút đen, footer 4 cột); hiển thị lỗi theo field; toggle hiện/ẩn mật khẩu.
- Lưu ý bảo mật: localStorage chấp nhận cho đồ án; không render `dangerouslySetInnerHTML` với dữ liệu review.

---

## 5. Danh sách API nghiệp vụ

| Nhóm | Endpoint | Quyền |
|---|---|---|
| Sản phẩm | `GET /api/products?page&size&sort&minPrice&maxPrice&productLineId&vendor&search&rating&inStock` | Public |
| | `GET /api/products/{id}` | Public |
| | `GET /api/product-lines` | Public |
| Địa chỉ | `GET /api/locations/provinces`, `GET /api/locations/provinces/{code}/districts`, `GET /api/locations/districts/{code}/wards` (proxy/cache từ provinces.open-api.vn) | Public |
| Upload | `POST /api/files/images` (multipart) → `{ url }` | ADMIN |
| Review | `GET /api/products/{id}/reviews` | Public |
| | `POST /api/me/reviews` `{ productId, rating, comment }` | CUSTOMER |
| | `PUT /api/me/reviews/{id}`, `DELETE /api/me/reviews/{id}` | CUSTOMER (chủ review) |
| Đặt hàng | `POST /api/orders` `{ customer:{...}, items:[{productId, quantity}], paymentMethod }` | Public |
| | `GET /api/me/orders?page&size` | CUSTOMER |
| | `GET /api/me/orders/{id}` | CUSTOMER |
| | `PUT /api/me/profile` | CUSTOMER |
| VNPay | `GET /api/payments/vnpay/return` | Public (VNPay redirect) |
| | `GET /api/payments/vnpay/ipn` | Public (VNPay server-to-server, xác thực chữ ký) |
| | `POST /api/payments/vnpay/create-url` (tạo lại URL khi thanh toán thất bại) | CUSTOMER |
| | `POST /api/payments/vnpay/query`, `POST /api/payments/vnpay/refund` | ADMIN |
| Admin sản phẩm | `GET/POST /api/admin/products`, `PUT/DELETE /api/admin/products/{id}` | ADMIN |
| Admin khách | `GET /api/admin/customers?search&page`, `POST`, `PUT/{id}`, `DELETE/{id}` | ADMIN |
| Admin order | `GET /api/admin/orders?status&from&to&page`, `PUT /api/admin/orders/{id}` (cập nhật status/shipped_date) | ADMIN |
| Admin review | `GET /api/admin/reviews?productId&page`, `DELETE /api/admin/reviews/{id}` | ADMIN |
| Báo cáo | `GET /api/admin/reports/revenue?from&to&groupBy=day\|week\|month` | ADMIN |
| | `GET /api/admin/reports/revenue/export?from&to&groupBy` → `.xlsx` | ADMIN |
| | `GET /api/admin/reports/customers?sortBy=totalSpent\|orderCount&tier` | ADMIN |
| | `GET /api/admin/reports/customers/export` → `.xlsx` | ADMIN |

Quy ước chung: phân trang trả `{ content, page, size, totalElements, totalPages }`; lỗi validate trả danh sách field lỗi; sort whitelist (`price`, `productName`, `createdAt`).

---

## 6. Thiết kế màn hình

### 6.1. Store (theo 3 ảnh mockup)

| Route | Màn hình | Thành phần chính |
|---|---|---|
| `/` | Trang chủ | Hero carousel (JBL Quantum ONE, nút SHOP NOW), "LATEST PRODUCT" 8 sản phẩm, VIEW ALL, footer 4 cột |
| `/products` | Danh mục | Sidebar: Categories, Price range, checkbox On sale/In stock/Featured, Brands, Colors, Rating; grid 3 cột; phân trang `< 1 2 3 4 5 >` |
| `/products/:id` | Chi tiết | Breadcrumb, gallery + thumbnail, tên, brand, rating sao, mô tả, giá (gạch giá cũ), chọn số lượng, ADD TO CART, Description dài, ảnh banner, Related Products |
| `/cart` | Giỏ hàng | Bảng sản phẩm, +/- số lượng, xóa, tạm tính, nút Thanh toán; lưu localStorage |
| `/checkout` | Thông tin người mua | Form (họ tên, SĐT, địa chỉ 3 cấp search & select, ghi chú), tóm tắt đơn, xác nhận → tạo order → trang cảm ơn |
| `/my-orders` | Đơn của tôi | Danh sách order + trạng thái + chi tiết; nút "Đánh giá" nếu đủ điều kiện |
| `/login`, `/register` | Xác thực | Form card, validate, link chuyển đổi |

Chi tiết UI: header sticky logo + icon chuông/user/giỏ (badge **số mặt hàng** trong giỏ), font sans-serif, nút đen chữ trắng, giá cũ gạch ngang màu xám + giá mới đỏ, footer xám nhạt 4 cột (SẢN PHẨM/DỊCH VỤ/HỖ TRỢ + logo & social). Toàn bộ chữ tiếng Việt.

### 6.2. Admin (AdminLTE)

| Route | Màn hình |
|---|---|
| `/admin` | Dashboard: 4 KPI (doanh thu, đơn, khách, sản phẩm), line/bar chart 7 ngày |
| `/admin/products` | Bảng + tìm kiếm + modal thêm/sửa + xác nhận xóa + phân trang |
| `/admin/customers` | Bảng + CRUD + tìm theo tên/SĐT |
| `/admin/orders` | Bảng + lọc trạng thái/ngày + xem chi tiết + cập nhật trạng thái |
| `/admin/reviews` | Danh sách review, lọc theo sản phẩm, xóa |
| `/admin/reports/revenue` | Chọn khoảng ngày + groupBy, chart cột/đường, bảng tổng hợp, nút Export Excel |
| `/admin/reports/customers` | Bar chart chi tiêu, lọc theo hạng/số đơn, bảng xếp hạng, Export Excel |

Bố cục AdminLTE: sidebar tối, navbar trắng, content header breadcrumb, card/box cho bảng và chart, badge màu theo trạng thái đơn.

---

## 7. Lịch 7 ngày (baseline tham khảo)

> Dự án **không giới hạn thời gian**, nên lịch này chỉ để tham khảo nhịp độ; kế hoạch chính thức chạy theo **phase** trong `docs/TRELLO_TASKS.md` (nội bộ). Phase 1 (DB) đã hoàn thành.
>
> Mỗi ngày ~6–8h. Quy tắc: hết task nào commit task đó (`feat: ...`), cuối ngày cập nhật Trello + Daily Scrum.

### Ngày 1 — Nền tảng, DB, đăng nhập/đăng ký

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 1.1 | Chốt tên store, logo, bảng màu; tạo 2 repo GitLab | 2 repo có README khung, `.gitignore` |
| 1.2 | Vẽ/khởi tạo schema MySQL trên phpMyAdmin | File `online_store24.sql` chạy được từ đầu, có seed 20 sản phẩm + 8 product lines + 2 user |
| 1.3 | Cấu hình backend: web/security/JPA/lombok/jwt, `application.properties` + `.env`, CORS | `mvn spring-boot:run` OK, kết nối MySQL OK, secret JWT lấy từ `.env` |
| 1.4 | Entity + repository: User/Role/Token (+ nền tảng các entity còn lại) | App start không lỗi mapping |
| 1.5 | JwtUtil, JwtAuthFilter, UserPrincipal, SecurityConfig, AuthController, exception handler, DataSeeder | Postman: register → login → `GET /auth/me` OK; sai mật khẩu 401; không token gọi `/me` 403/401 |
| 1.6 | Frontend khởi tạo Vite + Bootstrap + router + layout header/footer + AuthContext + axios | Trang chủ tĩnh chạy, login/register gọi API thật, lưu token, redirect theo role |
| 1.7 | `ProtectedRoute` + trang 403/404 | Khách vào `/admin` bị chặn; admin vào `/admin` OK |

**Checkpoint:** đăng ký/đăng nhập/phân quyền chạy end-to-end.

### Ngày 2 — Trang chủ + danh mục sản phẩm

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 2.1 | API `GET /products` phân trang + filter + sort (Specification) | Postman trả đúng `totalPages`, filter giá/loại/vendor/rating |
| 2.2 | `GET /product-lines`, `GET /products/{id}` | Dữ liệu đúng |
| 2.3 | Trang chủ: hero, latest products, footer | Giống mockup ~90%, responsive |
| 2.4 | Trang danh mục: sidebar filter + grid + phân trang + loading/empty state | Filter kết hợp nhiều điều kiện đúng, reset filter |
| 2.5 | Component `ProductCard` tái sử dụng (giá cũ/mới, sao) | Dùng lại ở trang chủ, danh mục, related |

**Checkpoint:** duyệt sản phẩm mượt, filter/phân trang không reload trang.

### Ngày 3 — Chi tiết, giỏ hàng, đặt hàng

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 3.1 | Trang chi tiết: gallery, rating, số lượng, related products | Giống mockup, breadcrumb đúng |
| 3.2 | CartContext + localStorage + badge giỏ hàng | Thêm cùng sản phẩm → tăng số lượng; giảm/xóa; reload vẫn còn; chặn vượt tồn kho |
| 3.3 | Trang giỏ hàng + tính tiền | Đúng định dạng VND, cập nhật realtime |
| 3.4 | API `POST /orders` (transaction): validate tồn kho, upsert customer theo SĐT, tạo order + details, trừ kho, tính `total_amount` | Postman: SĐT mới → tạo customer; SĐT cũ → cập nhật + gắn order; rollback khi lỗi |
| 3.5 | Trang checkout: form + địa chỉ 3 cấp search & select (API location) + trang cảm ơn | Validate form, chọn được tỉnh/huyện/xã, gọi API, xóa giỏ sau khi thành công |

**Checkpoint:** đặt được đơn từ đầu đến cuối, DB đúng dữ liệu.

### Ngày 4 — Đơn của tôi + hoàn thiện store

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 4.1 | API `GET /me/orders`, `GET /me/orders/{id}`, `PUT /me/profile` | Chỉ thấy đơn của mình |
| 4.2 | Trang "Đơn hàng của tôi" + chi tiết đơn | Hiển thị trạng thái, tổng tiền, sản phẩm |
| 4.3 | Gắn `user_id` cho customer khi đăng nhập đặt hàng; backfill cho đơn theo SĐT trùng | Đơn vãng lai cùng SĐT xuất hiện sau khi đăng nhập |
| 4.4 | Rà soát responsive store + sửa lỗi UI | Không tràn layout ở 375px/768px |
| 4.5 | Viết README backend/frontend (cài đặt, env, tài khoản demo) | Người khác clone chạy được |

**Checkpoint:** luồng khách hàng hoàn chỉnh.

### Ngày 5 — Admin CRUD

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 5.1 | Dựng `AdminLayout` bằng AdminLTE + route bảo vệ | Sidebar/navbar hiển thị, active menu đúng |
| 5.2 | CRUD sản phẩm (API + bảng + modal + upload ảnh + validate + xóa mềm) | Thêm/sửa/xóa phản ánh ngay ra store; ảnh upload hiển thị đúng |
| 5.3 | CRUD khách hàng | Tìm theo tên/SĐT, không cho trùng SĐT; 1 bảng/trang + phân trang backend |
| 5.4 | Quản lý order: danh sách, lọc, xem chi tiết, đổi trạng thái | Đổi status → store "Đơn của tôi" cập nhật |
| 5.5 | Quản lý review: xem, lọc, xóa | Xóa xong rating sản phẩm tính lại |

**Checkpoint:** admin thao tác được toàn bộ dữ liệu.

### Ngày 6 — Báo cáo, biểu đồ, Excel

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 6.1 | API doanh thu theo ngày/tuần/tháng + chart | Số liệu khớp SQL kiểm tra tay |
| 6.2 | Export Excel doanh thu (Apache POI) | File mở được, đúng cột/kỳ |
| 6.3 | API báo cáo khách hàng: tổng tiền, số đơn, hạng | Đúng ngưỡng Bạch kim/Vàng/Bạc/Vip |
| 6.4 | Bar chart + bộ lọc hạng/số đơn + export Excel | Lọc và export khớp dữ liệu đang hiển thị |
| 6.5 | Dashboard KPI + chart 7 ngày | Số liệu realtime từ DB |

**Checkpoint:** đủ 2 báo cáo + 2 nút export.

### Ngày 7 — Review khách hàng, kiểm thử, nộp bài

| # | Task | Output / Tiêu chí done |
|---|---|---|
| 7.1 | API + UI review sản phẩm đã mua (chặn khi chưa mua, 1 review/sản phẩm) | Test đủ 3 case: chưa mua, đã mua, review trùng |
| 7.2 | Test end-to-end toàn bộ luồng + viết unit test API (auth/product/order) + Postman collection + sửa bug | Không còn lỗi blocker; `mvn test` xanh |
| 7.3 | Soát rubric: 1 ngôn ngữ UI, không `console.log`/`alert`, icon giỏ đúng, responsive 3 thiết bị | Checklist rubric pass |
| 7.4 | Kiểm tra bảo mật: API admin không token → 401/403; user thường gọi admin → 403; không lộ password; CORS đúng | Checklist bảo mật pass |
| 7.5 | README tổng (kiến trúc, ảnh, tài khoản demo, link slide, link 2 repo) | Đầy đủ, đúng format đề |
| 7.6 | Làm slide trình bày (10–12 slide): tên dự án, sơ đồ kiến trúc, công nghệ, sơ đồ chức năng, ERD, demo, khó khăn, bài học | Xuất PDF, up drive, dán link README |
| 7.7 | Dọn dẹp: xóa code chết, format, commit cuối, tag `v1.0` | Repo sạch, lịch sử commit theo task |

---

## 8. Mapping với bảng "Chi tiết tiến độ" của đề

| Task đề | Nội dung | Lịch của kế hoạch |
|---|---|---|
| 1 | Quản lý người dùng: Khách hàng, Admin | Ngày 1 (1.4–1.6) + Ngày 5 (5.3) |
| 2 | Đăng nhập, đăng ký | Ngày 1 (1.5–1.7) |
| 3 | Phân quyền hệ thống | Ngày 1 (1.7) + Ngày 5 (5.1) |
| 4 | Xem đơn hàng của tôi | Ngày 4 (4.1–4.3) |
| 5 | Đánh giá sản phẩm đã mua | Ngày 7 (7.1) |
| 6 | Viết review sản phẩm đã mua | Ngày 7 (7.1) |
| 7 | Admin xem/xóa review | Ngày 5 (5.5) |
| 8 | Slide + README | Ngày 7 (7.4–7.5) |

> Lưu ý: đề xếp task review ở cuối tuần, nhưng nên làm **sớm hơn** (gộp vào Ngày 4–5) để có thời gian test; nếu kẹt tiến độ thì review là hạng mục có thể giản lược phần sửa review.

---

## 9. Git, quy trình & nộp bài

- 2 repo: `online_store24-backend`, `online_store24-frontend`; nhánh `main` + `feature/<ten-task>`; merge qua MR (tự review cũng được).
- Commit convention: `feat(auth): login API`, `fix(cart): quantity overflow`, `docs(readme): ...`.
- Mỗi task trong bảng trên = 1 commit tối thiểu; không commit `target/`, `node_modules/`, `.env`.
- Trello: cột `Todo / Doing / Done`, cập nhật mỗi ngày; ghi chú blocker.
- README gốc cần: giới thiệu, ảnh chụp màn hình, công nghệ, sơ đồ DB, hướng dẫn chạy, tài khoản demo, link slide, link 2 repo.
- Slide: 1) Giới thiệu store 2) Kiến trúc + công nghệ 3) Sơ đồ chức năng 4) ERD 5) Demo khách hàng 6) Demo admin 7) Auth/JWT 8) Báo cáo 9) Khó khăn & bài học.

---

## 10. Rủi ro & phương án

| Rủi ro | Ảnh hưởng | Phương án |
|---|---|---|
| `pom.xml` thiếu starter / Boot 4.2.0 không resolve | Không build được | Bổ sung dependency Ngày 1; nếu lỗi version → hạ 4.0.x/3.5.x, đổi tên starter theo tài liệu |
| Code mẫu dùng `javax` + `WebSecurityConfigurerAdapter` | Không compile | Viết lại theo `SecurityFilterChain` + `jakarta.*`; không copy nguyên |
| AdminLTE + React xung đột jQuery/asset | Layout vỡ | Dùng AdminLTE 4, chỉ import CSS/JS cần thiết trong `AdminLayout`; kiểm tra ở Ngày 5 |
| Phân trang/filter chậm do N+1 | Danh mục lag | Dùng `@EntityGraph`/`join fetch`, đo thời gian API trước khi chốt |
| Excel lỗi font tiếng Việt | File không đọc được | Dùng `XSSFWorkbook`, set font Unicode; test mở bằng Excel/LibreOffice |
| Doanh thu lệch do order hủy/hoàn | Số liệu sai | Chuẩn hóa status (`Pending/Processing/Shipped/Completed/Cancelled`), loại `Cancelled` ở mọi query báo cáo |
| Trùng SĐT khác định dạng | Tạo khách trùng | Chuẩn hóa SĐT ở service; unique index `phone_number` |
| Hết thời gian | Thiếu tính năng | Ưu tiên P0: auth, CRUD, order, 2 báo cáo, review; P1: filter nâng cao, dashboard, responsive |

---

## 11. Đối chiếu tiêu chí đánh giá

| Tiêu chí trong rubric | Đáp ứng ở đâu | Trạng thái kế hoạch |
|---|---|---|
| Trang chủ, danh sách + lọc + phân trang, chi tiết, giỏ, checkout, đăng nhập (FE) | Ngày 1–4 | Bắt buộc, P0 |
| Slide có sơ đồ kiến trúc, công nghệ, chức năng, ERD | Ngày 7 (7.6) | Bắt buộc |
| Admin CRUD sản phẩm / đơn hàng / khách hàng | Ngày 5 | Bắt buộc |
| Demo không lỗi | Ngày 7 (7.2–7.3) | Bắt buộc |
| Reload không mất giỏ hàng | `CartContext` + localStorage | Đánh giá chất lượng |
| Icon giỏ + số **mặt hàng** | Header badge (distinct) | Đánh giá chất lượng |
| Chỉ 1 ngôn ngữ | Quy ước 1.3 + soát 7.3 | Đánh giá chất lượng |
| Sản phẩm lấy 100% từ backend, lọc/phân trang gọi API | Ngày 2 (2.1, 2.4) | Đánh giá chất lượng |
| Validate hết hàng khi thêm giỏ | Ngày 3 (3.2) | Đánh giá chất lượng |
| Không `console.log`/`alert` | Ngày 7 (7.3) | Đánh giá chất lượng |
| Tổng giá cập nhật khi thêm/sửa/xóa | Ngày 3 (3.3) | Đánh giá chất lượng |
| Checkout địa chỉ search & select từ API | Ngày 3 (3.5) + API locations | Đánh giá chất lượng |
| Hiển thị phân quyền | Ngày 1 (1.7) + Ngày 5 (5.1) | Đánh giá chất lượng |
| Comment đủ, code có tổ chức, căn lề | Xuyên suốt + 7.7 | Đánh giá chất lượng |
| Responsive PC/tablet/mobile | Ngày 4 (4.4) + 7.3 | Đánh giá chất lượng |
| Admin: 1 bảng/trang, filter, xóa mềm | Ngày 5 | Đánh giá chất lượng (+điểm cộng) |
| Phân trang & lọc backend | Ngày 2 (2.1), Ngày 5 | Đánh giá chất lượng |
| REST URL chuẩn, validate trả lỗi | Ngày 1 (4.2) + Ngày 5 | Đánh giá chất lượng |
| Unit test API | Ngày 7 (7.2) | Điểm cộng |
| `.env` cho DB/JWT | Ngày 1 (1.3) | Điểm cộng |
| API upload/lưu ảnh | Ngày 5 (5.2) | Đánh giá chất lượng |
| JWT authentication/authorization | Ngày 1 (mục 4) | Đánh giá chất lượng |
| Chức năng thêm ngoài đề (1–3) | Gợi ý: mã giảm giá, wishlist, sản phẩm đã xem, so sánh sản phẩm, dashboard KPI | Điểm cộng — chỉ làm sau khi P0 xong |

> Ưu tiên tuyệt đối: 8 tiêu chí **Bắt buộc** + demo không lỗi. Điểm cộng chỉ triển khai khi còn thời gian (Ngày 6–7).

---

## 12. Checklist trước khi nộp

- [ ] Đăng ký/đăng nhập/đăng xuất, phân quyền Admin–Khách chạy đúng
- [ ] Trang chủ, danh mục (phân trang + filter), chi tiết sản phẩm giống mockup
- [ ] Giỏ hàng tăng/giảm/xóa, giữ khi reload, badge đúng số mặt hàng, đặt hàng, upsert khách theo SĐT
- [ ] Checkout có địa chỉ 3 cấp search & select từ API location
- [ ] Xem đơn của tôi, đánh giá + review sản phẩm đã mua
- [ ] Admin CRUD sản phẩm/khách/order, xem–xóa review, upload ảnh, xóa mềm
- [ ] Báo cáo doanh thu (ngày/tuần/tháng) + chart + Excel
- [ ] Báo cáo khách hàng (bar chart, lọc hạng/số đơn) + Excel, đúng ngưỡng xếp hạng
- [ ] UI tiếng Việt 100%, không `console.log`/`alert`, responsive 3 thiết bị
- [ ] API admin chặn khách thường; không lộ password; CORS đúng; unit test xanh
- [ ] README đầy đủ + link slide + link 2 repo; commit theo task
- [ ] Slide PDF đã nộp (kiến trúc, công nghệ, chức năng, ERD)

---

## Phụ lục A — DDL gợi ý (auth + review)

> Chỉ là bản rút gọn để tham khảo nhanh. **Nguồn chính thức** là [`01_schema.sql`](backend/src/main/resources/db/01_schema.sql) và [`02_seed.sql`](backend/src/main/resources/db/02_seed.sql); schema thực tế có thêm `payments`, `product_images`, `order_status_history` và các ràng buộc chi tiết.

```sql
CREATE DATABASE IF NOT EXISTS online_store24
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_store24;

CREATE TABLE roles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_key VARCHAR(50) NOT NULL UNIQUE,
  role_name VARCHAR(100) NOT NULL
);

CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  full_name VARCHAR(100),
  email VARCHAR(100),
  phone VARCHAR(20),
  enabled BIT NOT NULL DEFAULT 1,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  token VARCHAR(1000) NOT NULL,
  token_exp_date DATETIME NOT NULL,
  created_by BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reviews (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  deleted BIT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_review_user_product (user_id, product_id),
  FOREIGN KEY (product_id) REFERENCES products(id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO roles (role_key, role_name) VALUES
  ('ADMIN', 'Quản trị viên'),
  ('CUSTOMER', 'Khách hàng');
```

## Phụ lục B — Cấu hình mẫu

`backend/src/main/resources/application.properties`
```properties
spring.application.name=online-store24
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/online_store24?useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.open-in-view=false

app.jwt.secret=${JWT_SECRET:change-me-to-a-very-long-secret-key-at-least-32-bytes}
app.jwt.expiration-ms=28800000
app.cors.allowed-origins=http://localhost:5173
```

`frontend/.env`
```
VITE_API_URL=http://localhost:8080/api
```

## Phụ lục C — Thứ tự implement auth (chi tiết cho ngày 1)

1. Sửa `pom.xml` → chạy `mvn -q compile`.
2. Tạo `entity/User`, `Role`, `Token`, `UserPrincipal`, repository.
3. `JwtUtil` (HS256, exp, parse) + unit test nhỏ.
4. `SecurityConfig` + `JwtAuthFilter` + CORS.
5. DTO `RegisterRequest`, `LoginRequest`, `AuthResponse` + validation.
6. `AuthService` (`register`, `login`, `logout`, `me`) + `AuthController`.
7. `GlobalExceptionHandler` + mã lỗi thống nhất.
8. `DataSeeder` (roles, admin, customer demo, sản phẩm mẫu).
9. Postman: register → login → me → logout → me (401).
10. Frontend: axios, AuthContext, Login/Register pages, ProtectedRoute, redirect theo role.
