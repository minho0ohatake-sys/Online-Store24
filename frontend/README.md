# Frontend — ONLINE STORE24

React 19 (JSX) · Vite 8 · Bootstrap 5 · React Router 7 · Axios

## Chạy local

```bash
cd frontend
npm install
cp .env.example .env   # nếu chưa có file .env
npm run dev
```

- URL: <http://localhost:5173>
- Backend phải chạy tại `http://localhost:8080` (xem `backend/README.md`).

## Biến môi trường

| Biến | Mặc định | Ghi chú |
|---|---|---|
| `VITE_API_URL` | `http://localhost:8080/api` | Khi build Docker dùng `/api` (nginx proxy) |

## Scripts

```bash
npm run dev       # chạy dev server (port 5173, host true)
npm run build     # build production vào dist/
npm run preview   # xem thử bản build
```

## Cấu trúc hiện tại (sau Bước 4)

```text
frontend/
├── .env / .env.example
├── index.html
├── vite.config.js
├── Dockerfile / nginx.conf   (dùng khi build Docker)
├── public/
│   ├── favicon.svg
│   └── images/products/      # 24 ảnh placeholder JPG khớp seed DB
├── scripts/
│   └── generate_product_images.py  # tạo lại ảnh placeholder nếu cần
└── src/
    ├── main.jsx              # entry: Bootstrap + Router + AuthProvider + App
    ├── App.jsx               # khai báo route: /, /login, /register, /account, /admin, /403, 404
    ├── api/
    │   ├── axiosClient.js    # axios + gắn Bearer token + xử lý 401
    │   ├── authApi.js        # loginApi, registerApi, logoutApi, getMeApi
    │   └── productApi.js     # getProducts()
    ├── context/
    │   ├── AuthContext.jsx   # user, token, initializing, login, register, logout
    │   └── CartContext.jsx   # khung tối giản: đọc localStorage, tính số mặt hàng cho badge (Bước 7 mở rộng)
    ├── layouts/StoreLayout.jsx   # Header + <Outlet /> + Footer, cuộn lên đầu khi đổi trang
    ├── components/
    │   ├── ProtectedRoute.jsx    # chặn chưa đăng nhập / sai vai trò
    │   ├── Logo.jsx              # logo dùng chung Header/Footer
    │   ├── Header.jsx            # menu, tài khoản (dropdown), giỏ + badge, menu mobile
    │   ├── Footer.jsx            # 4 cột: Mua sắm / Dịch vụ / Hỗ trợ / thương hiệu + social
    │   ├── ProductCard.jsx       # thẻ sản phẩm: ảnh, tên, sao, giá cũ/mới, badge sale/hết hàng
    │   └── RatingStars.jsx       # hiển thị 1–5 sao (full/half/empty)
    ├── pages/
    │   ├── auth/LoginPage.jsx
    │   ├── auth/RegisterPage.jsx
    │   ├── store/HomePage.jsx        # trang chủ thật: hero carousel + dịch vụ + 8 sản phẩm mới
    │   ├── store/ComingSoonPage.jsx  # trang tạm cho /products, /products/:id, /cart
    │   ├── store/AccountPage.jsx     # trang tạm sau đăng nhập
    │   ├── admin/AdminPlaceholderPage.jsx  # trang tạm kiểm tra quyền ADMIN
    │   ├── ForbiddenPage.jsx (403)
    │   └── NotFoundPage.jsx (404)
    ├── styles/index.css
    ├── utils/
    │   ├── storage.js        # lưu token/user localStorage + event 401
    │   ├── apiError.js       # đọc message + lỗi theo field từ backend
    │   ├── authRedirect.js   # redirect an toàn + trang mặc định theo vai trò
    │   └── format.js         # formatVND / formatNumber
    └── assets/ hooks/ (chờ các bước sau)
```

## Trạng thái các bước

| Bước | Nội dung | Trạng thái |
|---|---|---|
| 1 | Khởi tạo Vite + React + Bootstrap + Router + axios + cấu trúc thư mục | ✅ |
| 2 | AuthContext + ProtectedRoute + Đăng nhập / Đăng ký | ✅ |
| 3 | Store layout: Header, Footer, logo, menu, icon giỏ + badge | ✅ |
| 4 | Trang chủ thật (hero + sản phẩm mới) | ✅ |
| 5 | Danh mục sản phẩm: lọc, tìm kiếm, sắp xếp, phân trang | ⏳ |
| 6 | Chi tiết sản phẩm + review | ⏳ |
| 7 | Giỏ hàng + localStorage | ⏳ |
| 8 | Checkout + địa chỉ 3 cấp + COD/VNPAY | ⏳ |
| 9 | Đơn của tôi + hồ sơ + kết quả thanh toán | ⏳ |
| 10 | Review UI | ⏳ |
| 11 | AdminLTE layout + Dashboard | ⏳ |
| 12 | Admin CRUD | ⏳ |
| 13 | Báo cáo + chart + export Excel | ⏳ |
| 14 | Rà soát responsive, ngôn ngữ, build Docker | ⏳ |
