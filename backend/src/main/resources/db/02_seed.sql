-- =============================================================================
-- DỰ ÁN: ONLINE STORE24
-- FILE  : 02_seed.sql — Dữ liệu mẫu (chạy SAU 01_schema.sql)
-- TÀI KHOẢN DEMO:
--   admin     / Admin@123     (ADMIN)
--   customer  / Customer@123  (CUSTOMER — Nguyễn Văn A)
--   customer2 / Demo@123      (CUSTOMER — Trần Thị B)
-- =============================================================================

USE online_store24;
SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- ---------------------------------------------------------------------------
-- Văn phòng & nhân viên
-- ---------------------------------------------------------------------------
INSERT INTO offices (id, city, phone, address_line, state, country, territory) VALUES
(1, 'Hà Nội',          '02438251234', '25 Lý Thường Kiệt', 'Hà Nội',        'Việt Nam', 'Miền Bắc'),
(2, 'Đà Nẵng',         '02363825678', '120 Nguyễn Văn Linh', 'Đà Nẵng',     'Việt Nam', 'Miền Trung'),
(3, 'TP. Hồ Chí Minh', '02838229999', '88 Đồng Khởi',      'Hồ Chí Minh',   'Việt Nam', 'Miền Nam');

INSERT INTO employees (id, last_name, first_name, extension, email, office_id, reports_to, job_title) VALUES
(1, 'Nguyễn', 'Văn Minh', '101', 'minh.nguyen@store24.vn', 1, NULL, 'Quản lý bán hàng'),
(2, 'Trần',   'Thị Lan',  '102', 'lan.tran@store24.vn',    2, 1,    'Nhân viên bán hàng'),
(3, 'Lê',     'Hoàng Nam','103', 'nam.le@store24.vn',      3, 1,    'Nhân viên bán hàng');

-- ---------------------------------------------------------------------------
-- Danh mục sản phẩm
-- ---------------------------------------------------------------------------
INSERT INTO product_lines (id, product_line, description) VALUES
(1, 'Tai nghe Over-ear',  'Tai nghe chụp tai, cách âm tốt, phù hợp làm việc và nghe nhạc.'),
(2, 'Tai nghe True Wireless', 'Tai nghe không dây hoàn toàn, gọn nhẹ, kèm hộp sạc.'),
(3, 'Tai nghe In-ear',    'Tai nghe nhét tai có dây, giá tốt, phù hợp thể thao.'),
(4, 'Loa Bluetooth',      'Loa di động kết nối Bluetooth, pin lâu, chống nước.'),
(5, 'Phụ kiện âm thanh',  'Cáp sạc, đệm tai, túi đựng và phụ kiện đi kèm.');

INSERT INTO products
(id, product_code, product_name, product_description, product_line_id, product_scale, product_vendor,
 quantity_in_stock, buy_price, price, sale_price, image_url, rating_avg, review_count, featured)
VALUES
(1,  'JBL-TUNE-750BTNC', 'JBL Tune 750BTNC',
 'Tai nghe chụp tai không dây chống ồn chủ động, pin 30 giờ, âm bass mạnh mẽ.',
 1, 'Tiêu chuẩn', 'JBL', 25, 1500000, 2490000, 1990000, '/images/products/jbl-tune-750btnc.jpg', 5.0, 1, 1),
(2,  'JBL-JR-310BT', 'JBL JR 310BT',
 'Tai nghe chụp tai dành cho trẻ em, thiết kế nhẹ, giới hạn âm lượng an toàn.',
 1, 'Trẻ em', 'JBL', 30, 900000, 1490000, 1290000, '/images/products/jbl-jr-310bt.jpg', 0.0, 0, 0),
(3,  'JBL-E55BT', 'JBL E55BT',
 'Tai nghe chụp tai không dây thời lượng pin 20 giờ, đệm tai êm ái.',
 1, 'Tiêu chuẩn', 'JBL', 18, 1800000, 2990000, 2490000, '/images/products/jbl-e55bt.jpg', 0.0, 0, 0),
(4,  'JBL-QUANTUM-400', 'JBL Quantum 400',
 'Tai nghe gaming có dây, âm thanh vòm 7.1, micro khử ồn.',
 1, 'Gaming', 'JBL', 15, 1900000, 2990000, 2490000, '/images/products/jbl-quantum-400.jpg', 0.0, 0, 1),
(5,  'JBL-QUANTUM-ONE', 'JBL Quantum ONE',
 'Tai nghe gaming cao cấp, âm thanh vòm, theo dõi chuyển động đầu.',
 1, 'Gaming', 'JBL', 10, 3200000, 4990000, 3990000, '/images/products/jbl-quantum-one.jpg', 0.0, 0, 1),
(6,  'JBL-HORIZON', 'JBL Horizon',
 'Loa để bàn Bluetooth tích hợp đèn báo thức và sạc không dây.',
 4, 'Để bàn', 'JBL', 20, 1500000, 2490000, 1990000, '/images/products/jbl-horizon.jpg', 0.0, 0, 0),
(7,  'JBL-TUNE-220TWS', 'JBL Tune 220TWS',
 'Tai nghe true wireless, pin 19 giờ cùng hộp sạc, chống nước IPX4.',
 2, 'Tiêu chuẩn', 'JBL', 40, 700000, 1290000, 990000, '/images/products/jbl-tune-220tws.jpg', 5.0, 1, 1),
(8,  'JBL-ENDURANCE-SPRINT', 'JBL Endurance Sprint',
 'Tai nghe thể thao có dây, chống nước IPX7, móc tai chắc chắn.',
 3, 'Thể thao', 'JBL', 35, 600000, 1190000, 890000, '/images/products/jbl-endurance-sprint.jpg', 0.0, 0, 0),
(9,  'UA-PROJECT-ROCK', 'UA Project Rock',
 'Tai nghe true wireless bền bỉ, hợp tác cùng Under Armour, chống nước IPX7.',
 2, 'Thể thao', 'Under Armour', 14, 2200000, 3490000, 2990000, '/images/products/ua-project-rock.jpg', 0.0, 0, 0),
(10, 'SONY-WH-1000XM5', 'Sony WH-1000XM5',
 'Tai nghe chống ồn hàng đầu, 8 micro, pin 30 giờ, âm thanh Hi-Res.',
 1, 'Cao cấp', 'Sony', 12, 5800000, 7990000, 6990000, '/images/products/sony-wh-1000xm5.jpg', 4.0, 1, 1),
(11, 'SONY-WF-1000XM5', 'Sony WF-1000XM5',
 'Tai nghe true wireless chống ồn cao cấp, driver 8.4mm, pin 24 giờ.',
 2, 'Cao cấp', 'Sony', 16, 4200000, 5990000, 5490000, '/images/products/sony-wf-1000xm5.jpg', 0.0, 0, 0),
(12, 'APPLE-AIRPODS-PRO-2', 'Apple AirPods Pro 2',
 'Tai nghe không dây chống ồn chủ động, chip H2, hộp sạc USB-C.',
 2, 'Cao cấp', 'Apple', 22, 4500000, 6190000, 5690000, '/images/products/apple-airpods-pro-2.jpg', 4.0, 1, 1),
(13, 'APPLE-AIRPODS-MAX', 'Apple AirPods Max',
 'Tai nghe chụp tai cao cấp, âm thanh không gian, chất liệu nhôm.',
 1, 'Cao cấp', 'Apple', 6, 10500000, 12990000, 12490000, '/images/products/apple-airpods-max.jpg', 0.0, 0, 1),
(14, 'SENNHEISER-MOMENTUM-4', 'Sennheiser Momentum 4',
 'Tai nghe chụp tai không dây, pin 60 giờ, chống ồn thích ứng.',
 1, 'Cao cấp', 'Sennheiser', 8, 5900000, 7990000, 7490000, '/images/products/sennheiser-momentum-4.jpg', 0.0, 0, 0),
(15, 'SENNHEISER-CX-PLUS', 'Sennheiser CX Plus',
 'Tai nghe true wireless chống ồn, âm thanh chi tiết, pin 24 giờ.',
 2, 'Tiêu chuẩn', 'Sennheiser', 20, 1900000, 2990000, 2490000, '/images/products/sennheiser-cx-plus.jpg', 0.0, 0, 0),
(16, 'MARSHALL-EMBERTON-II', 'Marshall Emberton II',
 'Loa Bluetooth nhỏ gọn, chống nước IP67, pin 30 giờ, âm thanh Marshall.',
 4, 'Di động', 'Marshall', 10, 2900000, 3990000, 3590000, '/images/products/marshall-emberton-2.jpg', 0.0, 0, 1),
(17, 'MARSHALL-MAJOR-IV', 'Marshall Major IV',
 'Tai nghe chụp tai không dây, pin 80 giờ, thiết kế cổ điển.',
 1, 'Tiêu chuẩn', 'Marshall', 12, 2000000, 2990000, 2690000, '/images/products/marshall-major-4.jpg', 0.0, 0, 0),
(18, 'ANKER-MOTION-PLUS', 'Anker Soundcore Motion+',
 'Loa Bluetooth công suất 30W, âm thanh Hi-Res, chống nước IPX7.',
 4, 'Di động', 'Anker', 25, 1500000, 2190000, 1890000, '/images/products/anker-motion-plus.jpg', 0.0, 0, 0),
(19, 'ANKER-LIBERTY-4', 'Anker Soundcore Liberty 4',
 'Tai nghe true wireless chống ồn, âm thanh không gian, pin 28 giờ.',
 2, 'Tiêu chuẩn', 'Anker', 30, 1700000, 2490000, 2190000, '/images/products/anker-liberty-4.jpg', 0.0, 0, 0),
(20, 'SONY-MDR-EX15AP', 'Sony MDR-EX15AP',
 'Tai nghe nhét tai có dây, micro thoại, giá tốt cho người dùng phổ thông.',
 3, 'Phổ thông', 'Sony', 50, 250000, 490000, 390000, '/images/products/sony-mdr-ex15ap.jpg', 0.0, 0, 0);

INSERT INTO product_images (product_id, image_url, alt_text, sort_order, is_primary) VALUES
(1,  '/images/products/jbl-tune-750btnc.jpg',   'JBL Tune 750BTNC màu đen', 1, 1),
(1,  '/images/products/jbl-tune-750btnc-2.jpg', 'JBL Tune 750BTNC góc nghiêng', 2, 0),
(1,  '/images/products/jbl-tune-750btnc-3.jpg', 'JBL Tune 750BTNC gập gọn', 3, 0),
(10, '/images/products/sony-wh-1000xm5.jpg',    'Sony WH-1000XM5 màu đen', 1, 1),
(10, '/images/products/sony-wh-1000xm5-2.jpg',  'Sony WH-1000XM5 góc nghiêng', 2, 0),
(13, '/images/products/apple-airpods-max.jpg',  'Apple AirPods Max', 1, 1),
(13, '/images/products/apple-airpods-max-2.jpg','Apple AirPods Max màu xanh', 2, 0);

-- ---------------------------------------------------------------------------
-- Tài khoản, vai trò, quyền
-- ---------------------------------------------------------------------------
INSERT INTO roles (id, role_key, role_name, description) VALUES
(1, 'ADMIN',    'Quản trị viên', 'Toàn quyền quản lý cửa hàng'),
(2, 'CUSTOMER', 'Khách hàng',    'Mua hàng, xem đơn của mình, đánh giá sản phẩm');

INSERT INTO permissions (id, permission_key, permission_name) VALUES
(1,  'PRODUCT_READ',    'Xem sản phẩm'),
(2,  'PRODUCT_CREATE',  'Thêm sản phẩm'),
(3,  'PRODUCT_UPDATE',  'Sửa sản phẩm'),
(4,  'PRODUCT_DELETE',  'Xóa sản phẩm'),
(5,  'ORDER_READ',      'Xem đơn hàng'),
(6,  'ORDER_UPDATE',    'Cập nhật đơn hàng'),
(7,  'CUSTOMER_READ',   'Xem khách hàng'),
(8,  'CUSTOMER_UPDATE', 'Sửa khách hàng'),
(9,  'REVIEW_CREATE',   'Viết đánh giá'),
(10, 'REVIEW_DELETE',   'Xóa đánh giá'),
(11, 'REPORT_VIEW',     'Xem báo cáo');

INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11),
(2, 1), (2, 9);

-- Mật khẩu đã băm BCrypt (cost 10)
INSERT INTO users (id, username, password, full_name, email, phone, enabled) VALUES
(1, 'admin',     '$2a$10$tcWCaGyO5RvUZrGgrVkpKe9N/HKZalMN0n2Zm51GcTfqIYAXcjLSG', 'Nguyễn Quản Trị', 'admin@store24.vn',     '0900000001', 1),
(2, 'customer',  '$2a$10$D4F0qAxChh4vZzqvKzobAubMI1tMXQIvhuasOXXbi1flo9pQd.9kO', 'Nguyễn Văn A',    'customer@store24.vn',  '0901234567', 1),
(3, 'customer2', '$2a$10$IPAPMZEe5fCLedHF.s6zB.XmqC9aS1TR608aPMDmlS0LcFinOI7Z2', 'Trần Thị B',      'customer2@store24.vn', '0907654321', 1);

INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 2);

-- ---------------------------------------------------------------------------
-- Khách hàng
-- ---------------------------------------------------------------------------
INSERT INTO customers
(id, user_id, last_name, first_name, phone_number, email, address, city, district, ward, country, sales_rep_employee_id, credit_limit) VALUES
(1, 2,    'Nguyễn', 'Văn A', '0901234567', 'customer@store24.vn',  '12 Nguyễn Huệ',       'TP. Hồ Chí Minh', 'Quận 1',    'Phường Bến Nghé',     'Việt Nam', 3, 5000000),
(2, 3,    'Trần',   'Thị B', '0907654321', 'customer2@store24.vn', '45 Lê Lợi',           'Đà Nẵng',         'Hải Châu',  'Phường Thạch Thang',  'Việt Nam', 2, 3000000),
(3, NULL, 'Lê',     'Văn C', '0912345678', NULL,                    '88 Trần Hưng Đạo',    'Cần Thơ',         'Ninh Kiều', 'Phường Tân An',       'Việt Nam', 3, 0),
(4, NULL, 'Phạm',   'Thị D', '0938111222', NULL,                    '22 Lý Thường Kiệt',   'Hà Nội',          'Hoàn Kiếm', 'Phường Hàng Bài',     'Việt Nam', 1, 0),
(5, NULL, 'Hoàng',  'Văn E', '0977333444', NULL,                    '56 Bạch Đằng',        'Đà Nẵng',         'Hải Châu',  'Phường Hải Châu 1',   'Việt Nam', 2, 0);

-- ---------------------------------------------------------------------------
-- Đơn hàng mẫu (ngày tương đối để dashboard luôn có dữ liệu)
-- ---------------------------------------------------------------------------
INSERT INTO orders
(id, order_code, customer_id, order_date, required_date, shipped_date, status, payment_method, payment_status,
 subtotal, shipping_fee, discount_amount, total_amount, comments) VALUES
(1, 'ORD-DEMO-0001', 1, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 17 DAY), DATE_SUB(NOW(), INTERVAL 19 DAY),
 'COMPLETED', 'VNPAY', 'PAID',    8980000, 0,      0, 8980000,  'Giao giờ hành chính'),
(2, 'ORD-DEMO-0002', 2, DATE_SUB(NOW(), INTERVAL 5 DAY),  DATE_SUB(NOW(), INTERVAL 2 DAY),  DATE_SUB(NOW(), INTERVAL 4 DAY),
 'COMPLETED', 'COD',   'PAID',    1980000, 30000,  0, 2010000,  NULL),
(3, 'ORD-DEMO-0003', 2, DATE_SUB(NOW(), INTERVAL 3 DAY),  NOW(),                            DATE_SUB(NOW(), INTERVAL 2 DAY),
 'COMPLETED', 'VNPAY', 'PAID',    5690000, 0,      0, 5690000,  'Xuất hóa đơn công ty'),
(4, 'ORD-DEMO-0004', 3, DATE_SUB(NOW(), INTERVAL 8 DAY),  DATE_SUB(NOW(), INTERVAL 5 DAY),  DATE_SUB(NOW(), INTERVAL 7 DAY),
 'COMPLETED', 'VNPAY', 'PAID',    13460000, 0,     0, 13460000, 'Gói quà tặng'),
(5, 'ORD-DEMO-0005', 4, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 14 DAY),
 'COMPLETED', 'COD',   'PAID',    27670000, 0,     0, 27670000, NULL),
(6, 'ORD-DEMO-0006', 5, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY),  DATE_SUB(NOW(), INTERVAL 9 DAY),
 'COMPLETED', 'VNPAY', 'PAID',    57450000, 0,     0, 57450000, 'Đơn sỉ'),
(7, 'ORD-DEMO-0007', 1, DATE_SUB(NOW(), INTERVAL 1 DAY),  DATE_ADD(NOW(), INTERVAL 2 DAY),  NULL,
 'CANCELLED', 'COD',   'UNPAID',  5690000, 30000,  0, 5720000,  'Khách đổi ý'),
(8, 'ORD-DEMO-0008', 1, NOW(),                            DATE_ADD(NOW(), INTERVAL 3 DAY),  NULL,
 'SHIPPING',  'COD',   'UNPAID',  7980000, 30000,  0, 8010000,  'Đang giao'),
(9, 'ORD-DEMO-0009', 1, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY),
 'COMPLETED', 'COD',   'PAID',    1290000, 30000,  0, 1320000,  'Đơn mẫu để test review');

INSERT INTO order_details (order_id, product_id, product_name, quantity_order, price_each) VALUES
(1, 1,  'JBL Tune 750BTNC',          1, 1990000),
(1, 10, 'Sony WH-1000XM5',           1, 6990000),
(2, 7,  'JBL Tune 220TWS',           2, 990000),
(3, 12, 'Apple AirPods Pro 2',       1, 5690000),
(4, 10, 'Sony WH-1000XM5',           1, 6990000),
(4, 4,  'JBL Quantum 400',           1, 2490000),
(4, 20, 'Sony MDR-EX15AP',           1, 390000),
(4, 16, 'Marshall Emberton II',      1, 3590000),
(5, 13, 'Apple AirPods Max',         2, 12490000),
(5, 17, 'Marshall Major IV',         1, 2690000),
(6, 13, 'Apple AirPods Max',         4, 12490000),
(6, 14, 'Sennheiser Momentum 4',     1, 7490000),
(7, 12, 'Apple AirPods Pro 2',       1, 5690000),
(8, 11, 'Sony WF-1000XM5',           1, 5490000),
(8, 15, 'Sennheiser CX Plus',        1, 2490000),
(9, 2,  'JBL JR 310BT',               1, 1290000);

INSERT INTO order_status_history (order_id, from_status, to_status, note, changed_by) VALUES
(1, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(1, 'PENDING', 'CONFIRMED', 'Đã xác nhận đơn', 1),
(1, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(1, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(2, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(2, 'PENDING', 'CONFIRMED', 'Đã xác nhận đơn', 1),
(2, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(2, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(3, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(3, 'PENDING', 'CONFIRMED', 'Đã thanh toán VNPAY', 1),
(3, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(3, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(4, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(4, 'PENDING', 'CONFIRMED', 'Đã thanh toán VNPAY', 1),
(4, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(4, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(5, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(5, 'PENDING', 'CONFIRMED', 'Đã xác nhận đơn', 1),
(5, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(5, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(6, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(6, 'PENDING', 'CONFIRMED', 'Đã thanh toán VNPAY', 1),
(6, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(6, 'SHIPPING','COMPLETED', 'Giao thành công', 1),
(7, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(7, 'PENDING', 'CANCELLED', 'Khách đổi ý', 1),
(8, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(8, 'PENDING', 'CONFIRMED', 'Đã xác nhận đơn', 1),
(8, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(9, NULL,      'PENDING',   'Khách đặt hàng', NULL),
(9, 'PENDING', 'CONFIRMED', 'Đã xác nhận đơn', 1),
(9, 'CONFIRMED','SHIPPING', 'Bàn giao vận chuyển', 1),
(9, 'SHIPPING','COMPLETED', 'Giao thành công', 1);

INSERT INTO payments
(id, order_id, customer_id, provider, check_number, amount, status, payment_date,
 vnp_transaction_no, vnp_bank_code, vnp_response_code, order_info, raw_response) VALUES
(1, 1, 1, 'VNPAY', 'PAY-ORD-DEMO-0001', 8980000,  'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 20 DAY), '14000001', 'NCB', '00', 'Thanh toan don hang ORD-DEMO-0001',
 JSON_OBJECT('vnp_ResponseCode', '00', 'vnp_TransactionStatus', '00')),
(2, 2, 2, 'COD',   'PAY-ORD-DEMO-0002', 2010000,  'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 4 DAY),  NULL, NULL, NULL, 'Thu tien khi giao ORD-DEMO-0002', NULL),
(3, 3, 2, 'VNPAY', 'PAY-ORD-DEMO-0003', 5690000,  'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 3 DAY),  '14000002', 'NCB', '00', 'Thanh toan don hang ORD-DEMO-0003',
 JSON_OBJECT('vnp_ResponseCode', '00', 'vnp_TransactionStatus', '00')),
(4, 4, 3, 'VNPAY', 'PAY-ORD-DEMO-0004', 13460000, 'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 8 DAY),  '14000003', 'NCB', '00', 'Thanh toan don hang ORD-DEMO-0004',
 JSON_OBJECT('vnp_ResponseCode', '00', 'vnp_TransactionStatus', '00')),
(5, 5, 4, 'COD',   'PAY-ORD-DEMO-0005', 27670000, 'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 14 DAY), NULL, NULL, NULL, 'Thu tien khi giao ORD-DEMO-0005', NULL),
(6, 6, 5, 'VNPAY', 'PAY-ORD-DEMO-0006', 57450000, 'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 10 DAY), '14000004', 'NCB', '00', 'Thanh toan don hang ORD-DEMO-0006',
 JSON_OBJECT('vnp_ResponseCode', '00', 'vnp_TransactionStatus', '00')),
(7, 7, 1, 'COD',   'PAY-ORD-DEMO-0007', 5720000,  'CANCELLED', NULL, NULL, NULL, NULL, 'Don hang da huy', NULL),
(8, 8, 1, 'COD',   'PAY-ORD-DEMO-0008', 8010000,  'PENDING',   NULL, NULL, NULL, NULL, 'Cho thu tien khi giao', NULL),
(9, 9, 1, 'COD',   'PAY-ORD-DEMO-0009', 1320000,  'SUCCESS',
 DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NULL, NULL, 'Thu tien khi giao ORD-DEMO-0009', NULL);

-- ---------------------------------------------------------------------------
-- Đánh giá mẫu (chỉ từ đơn đã COMPLETED)
-- ---------------------------------------------------------------------------
INSERT INTO reviews (id, product_id, user_id, order_id, rating, comment, created_at) VALUES
(1, 1,  2, 1, 5, 'Chống ồn rất tốt, pin dùng cả tuần mới phải sạc. Đóng gói cẩn thận.', DATE_SUB(NOW(), INTERVAL 19 DAY)),
(2, 10, 2, 1, 4, 'Âm thanh chi tiết, hơi chật tai một chút nhưng tổng thể rất đáng tiền.', DATE_SUB(NOW(), INTERVAL 19 DAY)),
(3, 7,  3, 2, 5, 'Nhỏ gọn, kết nối nhanh, giá tốt trong tầm tiền.', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(4, 12, 3, 3, 4, 'Chống ồn ổn, pin đủ dùng một ngày dài. Giao hàng nhanh.', DATE_SUB(NOW(), INTERVAL 2 DAY));

UPDATE products SET rating_avg = 5.0, review_count = 1 WHERE id = 1;
UPDATE products SET rating_avg = 5.0, review_count = 1 WHERE id = 7;
UPDATE products SET rating_avg = 4.0, review_count = 1 WHERE id = 10;
UPDATE products SET rating_avg = 4.0, review_count = 1 WHERE id = 12;

-- Căn thời gian lịch sử trạng thái theo ngày đặt hàng để dữ liệu demo hợp lý
UPDATE order_status_history h
JOIN orders o ON o.id = h.order_id
SET h.created_at = CASE h.to_status
  WHEN 'PENDING'   THEN o.order_date
  WHEN 'CONFIRMED' THEN LEAST(DATE_ADD(o.order_date, INTERVAL 1 HOUR), NOW())
  WHEN 'SHIPPING'  THEN LEAST(DATE_ADD(o.order_date, INTERVAL 1 DAY), NOW())
  WHEN 'COMPLETED' THEN LEAST(DATE_ADD(o.order_date, INTERVAL 2 DAY), NOW())
  WHEN 'CANCELLED' THEN LEAST(DATE_ADD(o.order_date, INTERVAL 4 HOUR), NOW())
  ELSE h.created_at
END;
