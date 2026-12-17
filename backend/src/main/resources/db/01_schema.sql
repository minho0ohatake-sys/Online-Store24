-- =============================================================================
-- DỰ ÁN: ONLINE STORE24
-- FILE  : 01_schema.sql — Tạo database + toàn bộ bảng, khóa ngoại, ràng buộc
-- DBMS  : MySQL 8.0.16+ (InnoDB, utf8mb4)
-- CÁCH DÙNG: import file này trước, sau đó import 02_seed.sql
-- LƯU Ý : file có DROP TABLE — chỉ chạy trên database của dự án.
-- =============================================================================

SET NAMES utf8mb4;
SET time_zone = '+07:00';

CREATE DATABASE IF NOT EXISTS online_store24
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE online_store24;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS order_status_history;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_details;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS tokens;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS product_images;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS product_lines;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS offices;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- 1. TỔ CHỨC / NHÂN SỰ (giữ theo ERD của đề, chưa dùng ở UI)
-- =============================================================================

CREATE TABLE offices (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  city          VARCHAR(50)     NOT NULL,
  phone         VARCHAR(20)     NOT NULL,
  address_line  VARCHAR(255)    NOT NULL,
  state         VARCHAR(50)     NULL,
  country       VARCHAR(50)     NOT NULL DEFAULT 'Việt Nam',
  territory     VARCHAR(50)     NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_offices_city_phone UNIQUE (city, phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employees (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  last_name   VARCHAR(50)     NOT NULL,
  first_name  VARCHAR(50)     NOT NULL,
  extension   VARCHAR(10)     NULL,
  email       VARCHAR(100)    NOT NULL,
  office_id   BIGINT UNSIGNED NOT NULL,
  reports_to  BIGINT UNSIGNED NULL,
  job_title   VARCHAR(50)     NOT NULL DEFAULT 'Nhân viên bán hàng',
  deleted     TINYINT(1)      NOT NULL DEFAULT 0,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_employees_email UNIQUE (email),
  KEY idx_employees_office (office_id),
  KEY idx_employees_manager (reports_to),
  CONSTRAINT fk_employees_office FOREIGN KEY (office_id) REFERENCES offices (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_employees_manager FOREIGN KEY (reports_to) REFERENCES employees (id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. DANH MỤC SẢN PHẨM
-- =============================================================================

CREATE TABLE product_lines (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_line  VARCHAR(50)     NOT NULL,
  description   VARCHAR(2500)   NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_product_lines_name UNIQUE (product_line)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE products (
  id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_code        VARCHAR(50)     NOT NULL,
  product_name        VARCHAR(255)    NOT NULL,
  product_description VARCHAR(2500)   NULL,
  product_line_id     BIGINT UNSIGNED NOT NULL,
  product_scale       VARCHAR(50)     NULL,
  product_vendor      VARCHAR(50)     NOT NULL,
  quantity_in_stock   INT             NOT NULL DEFAULT 0,
  buy_price           DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  price               DECIMAL(12,2)   NOT NULL,
  sale_price          DECIMAL(12,2)   NULL,
  image_url           VARCHAR(500)    NULL,
  rating_avg          DECIMAL(2,1)    NOT NULL DEFAULT 0.0,
  review_count        INT UNSIGNED    NOT NULL DEFAULT 0,
  featured            TINYINT(1)      NOT NULL DEFAULT 0,
  deleted             TINYINT(1)      NOT NULL DEFAULT 0,
  created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_products_code UNIQUE (product_code),
  KEY idx_products_line (product_line_id, deleted),
  KEY idx_products_vendor (product_vendor, deleted),
  KEY idx_products_price (price),
  KEY idx_products_name (product_name),
  KEY idx_products_featured (featured, deleted),
  CONSTRAINT fk_products_line FOREIGN KEY (product_line_id) REFERENCES product_lines (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_products_stock CHECK (quantity_in_stock >= 0),
  CONSTRAINT chk_products_buy_price CHECK (buy_price >= 0),
  CONSTRAINT chk_products_price CHECK (price >= 0),
  CONSTRAINT chk_products_sale_price CHECK (sale_price IS NULL OR (sale_price >= 0 AND sale_price <= price)),
  CONSTRAINT chk_products_rating CHECK (rating_avg >= 0 AND rating_avg <= 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_images (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_id BIGINT UNSIGNED NOT NULL,
  image_url  VARCHAR(500)    NOT NULL,
  alt_text   VARCHAR(255)    NULL,
  sort_order INT             NOT NULL DEFAULT 0,
  is_primary TINYINT(1)      NOT NULL DEFAULT 0,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_product_images_product (product_id, sort_order),
  CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products (id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_product_images_sort CHECK (sort_order >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. TÀI KHOẢN / PHÂN QUYỀN / TOKEN
-- =============================================================================

CREATE TABLE users (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username       VARCHAR(50)     NOT NULL,
  password       VARCHAR(100)    NOT NULL COMMENT 'BCrypt hash (60 ký tự)',
  full_name      VARCHAR(100)    NOT NULL,
  email          VARCHAR(100)    NULL,
  phone          VARCHAR(20)     NULL,
  avatar_url     VARCHAR(500)    NULL,
  enabled        TINYINT(1)      NOT NULL DEFAULT 1,
  last_login_at  DATETIME        NULL,
  deleted        TINYINT(1)      NOT NULL DEFAULT 0,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_users_username UNIQUE (username),
  CONSTRAINT uk_users_email UNIQUE (email),
  KEY idx_users_phone (phone),
  KEY idx_users_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  role_key    VARCHAR(50)     NOT NULL COMMENT 'ADMIN, CUSTOMER — dùng cho Spring Security',
  role_name   VARCHAR(100)    NOT NULL,
  description VARCHAR(255)    NULL,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_roles_key UNIQUE (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE permissions (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  permission_key  VARCHAR(50)     NOT NULL,
  permission_name VARCHAR(100)    NOT NULL,
  description     VARCHAR(255)    NULL,
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_permissions_key UNIQUE (permission_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
  user_id BIGINT UNSIGNED NOT NULL,
  role_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE role_permissions (
  role_id       BIGINT UNSIGNED NOT NULL,
  permission_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles (id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions (id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tokens (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id        BIGINT UNSIGNED NOT NULL,
  token          VARCHAR(1000)   NOT NULL,
  token_exp_date DATETIME        NOT NULL,
  revoked        TINYINT(1)      NOT NULL DEFAULT 0,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_tokens_user (user_id),
  KEY idx_tokens_token (token(191)),
  KEY idx_tokens_exp (token_exp_date, revoked),
  CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. KHÁCH HÀNG
-- =============================================================================

CREATE TABLE customers (
  id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id               BIGINT UNSIGNED NULL COMMENT 'NULL = khách vãng lai',
  last_name             VARCHAR(50)     NOT NULL,
  first_name            VARCHAR(50)     NOT NULL,
  phone_number          VARCHAR(20)     NOT NULL,
  email                 VARCHAR(100)    NULL,
  address               VARCHAR(255)    NOT NULL,
  city                  VARCHAR(50)     NOT NULL COMMENT 'Tỉnh/Thành phố',
  district              VARCHAR(50)     NOT NULL COMMENT 'Quận/Huyện',
  ward                  VARCHAR(50)     NOT NULL COMMENT 'Phường/Xã',
  state                 VARCHAR(50)     NULL,
  postal_code           VARCHAR(20)     NULL,
  country               VARCHAR(50)     NOT NULL DEFAULT 'Việt Nam',
  sales_rep_employee_id BIGINT UNSIGNED NULL,
  credit_limit          DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  deleted               TINYINT(1)      NOT NULL DEFAULT 0,
  created_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at            DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_customers_phone UNIQUE (phone_number),
  CONSTRAINT uk_customers_user UNIQUE (user_id),
  KEY idx_customers_name (last_name, first_name),
  KEY idx_customers_city (city, district),
  KEY idx_customers_deleted (deleted),
  CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users (id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_customers_employee FOREIGN KEY (sales_rep_employee_id) REFERENCES employees (id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_customers_phone CHECK (phone_number REGEXP '^(0[0-9]{9}|[+]84[0-9]{9})$'),
  CONSTRAINT chk_customers_credit CHECK (credit_limit >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. ĐƠN HÀNG
-- =============================================================================

CREATE TABLE orders (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_code       VARCHAR(30)     NOT NULL COMMENT 'Mã hiển thị + vnp_TxnRef',
  customer_id      BIGINT UNSIGNED NOT NULL,
  order_date       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  required_date    DATETIME        NULL,
  shipped_date     DATETIME        NULL,
  status           VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                   COMMENT 'PENDING, CONFIRMED, SHIPPING, COMPLETED, CANCELLED',
  payment_method   VARCHAR(10)     NOT NULL DEFAULT 'COD' COMMENT 'COD, VNPAY',
  payment_status   VARCHAR(20)     NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID, PAID, FAILED, REFUNDED',
  subtotal         DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  shipping_fee     DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  discount_amount  DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  total_amount     DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  comments         VARCHAR(500)    NULL,
  created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_orders_code UNIQUE (order_code),
  KEY idx_orders_customer (customer_id, order_date),
  KEY idx_orders_date (order_date),
  KEY idx_orders_status (status),
  KEY idx_orders_payment (payment_status, payment_method),
  CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_orders_status CHECK (status IN ('PENDING','CONFIRMED','SHIPPING','COMPLETED','CANCELLED')),
  CONSTRAINT chk_orders_payment_method CHECK (payment_method IN ('COD','VNPAY')),
  CONSTRAINT chk_orders_payment_status CHECK (payment_status IN ('UNPAID','PAID','FAILED','REFUNDED')),
  CONSTRAINT chk_orders_subtotal CHECK (subtotal >= 0),
  CONSTRAINT chk_orders_shipping CHECK (shipping_fee >= 0),
  CONSTRAINT chk_orders_discount CHECK (discount_amount >= 0),
  CONSTRAINT chk_orders_total CHECK (total_amount >= 0),
  CONSTRAINT chk_orders_total_formula CHECK (total_amount = subtotal + shipping_fee - discount_amount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE order_details (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_id       BIGINT UNSIGNED NOT NULL,
  product_id     BIGINT UNSIGNED NOT NULL,
  product_name   VARCHAR(255)    NOT NULL COMMENT 'Snapshot tên tại thời điểm mua',
  quantity_order INT             NOT NULL,
  price_each     DECIMAL(12,2)   NOT NULL,
  line_total     DECIMAL(14,2)   GENERATED ALWAYS AS (quantity_order * price_each) STORED,
  PRIMARY KEY (id),
  CONSTRAINT uk_order_details_order_product UNIQUE (order_id, product_id),
  KEY idx_order_details_product (product_id),
  CONSTRAINT fk_order_details_order FOREIGN KEY (order_id) REFERENCES orders (id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_order_details_product FOREIGN KEY (product_id) REFERENCES products (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_order_details_quantity CHECK (quantity_order > 0),
  CONSTRAINT chk_order_details_price CHECK (price_each >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE order_status_history (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_id    BIGINT UNSIGNED NOT NULL,
  from_status VARCHAR(20)     NULL,
  to_status   VARCHAR(20)     NOT NULL,
  note        VARCHAR(255)    NULL,
  changed_by  BIGINT UNSIGNED NULL,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_order_status_history_order (order_id, created_at),
  CONSTRAINT fk_order_status_history_order FOREIGN KEY (order_id) REFERENCES orders (id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_order_status_history_user FOREIGN KEY (changed_by) REFERENCES users (id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_order_status_history_to CHECK (to_status IN ('PENDING','CONFIRMED','SHIPPING','COMPLETED','CANCELLED')),
  CONSTRAINT chk_order_status_history_from CHECK (from_status IS NULL OR from_status IN ('PENDING','CONFIRMED','SHIPPING','COMPLETED','CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 6. THANH TOÁN (COD + VNPAY SANDBOX)
--    Mỗi lần thanh toán là 1 dòng; một order có thể thử nhiều lần.
--    success_order_id + UNIQUE đảm bảo mỗi order tối đa 1 giao dịch SUCCESS.
-- =============================================================================

CREATE TABLE payments (
  id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  order_id           BIGINT UNSIGNED NOT NULL,
  customer_id        BIGINT UNSIGNED NOT NULL,
  provider           VARCHAR(10)     NOT NULL COMMENT 'COD, VNPAY',
  check_number       VARCHAR(100)    NOT NULL COMMENT 'Mã giao dịch nội bộ; VNPAY dùng vnp_TxnRef',
  amount             DECIMAL(12,2)   NOT NULL,
  status             VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                     COMMENT 'PENDING, SUCCESS, FAILED, REFUNDED, CANCELLED',
  payment_date       DATETIME        NULL COMMENT 'Thời điểm thanh toán thành công',
  vnp_transaction_no VARCHAR(50)     NULL COMMENT 'vnp_TransactionNo',
  vnp_bank_code      VARCHAR(20)     NULL COMMENT 'vnp_BankCode',
  vnp_response_code  VARCHAR(10)     NULL COMMENT 'vnp_ResponseCode / vnp_TransactionStatus',
  order_info         VARCHAR(255)    NULL COMMENT 'vnp_OrderInfo',
  raw_response       JSON            NULL COMMENT 'Payload IPN/Return để đối soát',
  success_order_id   BIGINT UNSIGNED GENERATED ALWAYS AS (IF(status = 'SUCCESS', order_id, NULL)) STORED,
  created_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_payments_check_number UNIQUE (check_number),
  CONSTRAINT uk_payments_success_order UNIQUE (success_order_id),
  KEY idx_payments_order (order_id, status),
  KEY idx_payments_status_date (status, created_at),
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders (id)
    ON DELETE RESTRICT,
  CONSTRAINT fk_payments_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_payments_provider CHECK (provider IN ('COD','VNPAY')),
  CONSTRAINT chk_payments_status CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED','CANCELLED')),
  CONSTRAINT chk_payments_amount CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 7. ĐÁNH GIÁ SẢN PHẨM
-- =============================================================================

CREATE TABLE reviews (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  product_id BIGINT UNSIGNED NOT NULL,
  user_id    BIGINT UNSIGNED NOT NULL,
  order_id   BIGINT UNSIGNED NULL COMMENT 'Đơn chứng minh đã mua (nếu có)',
  rating     TINYINT UNSIGNED NOT NULL,
  comment    TEXT            NULL,
  deleted    TINYINT(1)      NOT NULL DEFAULT 0,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_reviews_user_product UNIQUE (user_id, product_id),
  KEY idx_reviews_product (product_id, deleted, created_at),
  KEY idx_reviews_user (user_id),
  CONSTRAINT fk_reviews_product FOREIGN KEY (product_id) REFERENCES products (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_reviews_order FOREIGN KEY (order_id) REFERENCES orders (id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
