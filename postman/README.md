# Postman — ONLINE STORE24 API

Bộ collection gồm **49 request / 13 folder**, bao phủ toàn bộ API backend.

## 1. File

| File | Mục đích |
|---|---|
| `ONLINE_STORE24.postman_collection.json` | Toàn bộ request |
| `ONLINE_STORE24.postman_environment.json` | Biến `baseUrl` |

## 2. Import

1. Mở Postman → **Import**.
2. Chọn cả 2 file JSON trong thư mục `postman/`.
3. Chọn environment **ONLINE STORE24 — Local** ở góc trên phải.
4. Kiểm tra biến `baseUrl = http://localhost:8080/api`.

## 3. Chạy lần đầu

Thứ tự khuyến nghị:

```text
01 · Auth
  ├── Login Admin        → tự lưu adminToken
  ├── Login Customer     → tự lưu customerToken
  └── Login Customer 2   → tự lưu customer2Token
02 · Products → Danh sách sản phẩm  → tự lưu productId
05 · Orders → Tạo đơn COD           → tự lưu orderId, orderCode
10 · Admin · Orders → Danh sách     → tự lưu orderId
13 · Admin · Reports → Dashboard
```

Sau khi login, các folder admin/customer dùng token tương ứng.

### Biến tự động lưu

| Biến | Được lưu bởi |
|---|---|
| `adminToken`, `customerToken`, `customer2Token`, `token` | Login |
| `productId` | Danh sách sản phẩm |
| `orderId`, `orderCode` | Tạo đơn / danh sách đơn |
| `paymentUrl` | Tạo đơn VNPAY / tạo lại URL |
| `imageUrl` | Upload ảnh |
| `reviewId` | Viết đánh giá |
| `adminProductId` | Danh sách / tạo sản phẩm admin |
| `adminCustomerId` | Danh sách / tạo khách admin |
| `userId` | Mặc định = 2 (customer) |

## 4. Luồng test đơn hàng + review

1. `05 · Orders → Tạo đơn COD` (productId mặc định 1).
2. `10 · Admin · Orders → Cập nhật trạng thái`:
   - sửa body thành `CONFIRMED` → gửi
   - `SHIPPING` → gửi
   - `COMPLETED` → gửi
3. `07 · Reviews → Viết đánh giá` với `productId = 1`.
4. `11 · Admin · Reviews → Danh sách/Xóa`.

> Seed có sẵn đơn `ORD-DEMO-0009` (COMPLETED, sản phẩm 2) nên có thể test review sản phẩm 2 ngay.

## 5. Test VNPay sandbox thật

1. Điền `.env` ở thư mục gốc:

```properties
VNP_TMN_CODE=B0DKB0E3
VNP_HASH_SECRET=<secret trong email VNPay>
VNP_PAY_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
VNP_RETURN_URL=http://localhost:8080/api/payments/vnpay/return
VNP_FRONTEND_RESULT_URL=http://localhost:5173/payment-result
```

2. Restart backend.
3. Postman → `05 · Orders → Tạo đơn VNPAY`.
4. Copy biến `paymentUrl` → mở bằng trình duyệt.
5. Chọn ngân hàng **NCB**, nhập:

```text
Số thẻ     : 9704198526191432198
Tên chủ thẻ: NGUYEN VAN A
Ngày phát hành: 07/15
OTP        : 123456
```

6. Sau khi thanh toán, VNPay redirect về backend → backend cập nhật DB → redirect FE.
7. Kiểm tra `05 · Orders → Đơn của tôi`: đơn phải `CONFIRMED` + `PAID`.

> Frontend chưa làm nên bước redirect cuối sẽ lỗi `localhost:5173` — không ảnh hưởng dữ liệu; xem trạng thái qua API.

### IPN URL

IPN là server-to-server, `localhost` không nhận được. Cần public URL:

```bash
# cách 1
cloudflared tunnel --url http://localhost:8080

# cách 2
ngrok http 8080
```

Sau đó vào **https://sandbox.vnpayment.vn/merchantv2/** cấu hình:

```text
IPN URL: https://<public-domain>/api/payments/vnpay/ipn
```

Hoặc gửi URL này cho VNPay theo hướng dẫn trong email.

## 6. Lưu ý

- Collection dùng biến, không hard-code token.
- Request `Return URL` / `IPN URL` cần params + chữ ký thật; đang để mẫu để tham khảo.
- `Tạo khách hàng` dùng SĐT cố định `0988777666`; nếu chạy lại bị 409, xóa khách đó trước hoặc đổi SĐT.
- Export Excel: bấm **Send** rồi **Save Response** để tải file `.xlsx`.
- Không đưa `VNP_HASH_SECRET` vào Postman/collection hay commit lên Git.
