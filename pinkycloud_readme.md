# PinkyCloud — Hệ Thống Quản Lý & Bán Mỹ Phẩm Trực Tuyến

**PinkyCloud** là ứng dụng thương mại điện tử bán lẻ mỹ phẩm được xây dựng theo kiến trúc **Monolithic Server-Side Rendering (SSR)** trên nền tảng **Spring Boot 4.1.1**, **Thymeleaf** và **MariaDB**. Hệ thống số hóa trọn vẹn quy trình bán hàng trực tuyến, đối soát thanh toán **VietQR tự động qua SePay Webhook**, tư vấn & phân tích xu hướng hành vi khách hàng bằng **Spring AI (Google Gemini)**, và bảng điều khiển quản trị 3 tầng hỗ trợ ra quyết định.

---

## 1. Thành viên nhóm

| STT | Họ và tên | MSSV | Phân hệ phụ trách |
| :---: | :--- | :---: | :--- |
| 1 | Trần Gia Hào | 23659741 | Nhóm trưởng; Quản trị Danh mục, Sản phẩm, Dashboard 3 tầng, chuẩn hóa CSDL MariaDB & tích hợp hệ thống |
| 2 | Nguyễn Văn Dụng | 23657251 | Storefront khách hàng (Trang chủ, Danh sách/Chi tiết sản phẩm, Tin tức, Cẩm nang, Voucher, Tracking UI & Widget Chatbot AI) |
| 3 | Nguyễn Trọng Đạt | 23658241 | Xác thực, Phân quyền, Quản trị Người dùng, tích hợp Spring AI (Gemini) & gửi email bất đồng bộ |
| 4 | Nguyễn Đặng Nhật Duy | 23655571 | Quản trị Đơn hàng, Thống kê doanh thu (Xuất Excel), Phân tích xu hướng AI & Webhook đối soát VietQR (SePay) |
| 5 | Lê Văn Dương | 23660591 | Giỏ hàng (`HttpSession`), Đặt hàng, Thanh toán (COD / VietQR) & Tracking hành vi giỏ hàng |

---

## 2. Tính năng nổi bật

### Phân hệ Khách hàng (Storefront)
* **Mua sắm & Nội dung:** Trang chủ ưu đãi, duyệt/lọc/tìm kiếm **202 sản phẩm** thuộc **6 danh mục** cốt lõi, xem chi tiết thành phần & tồn kho thực tế, đọc Tin tức làm đẹp và Cẩm nang chăm sóc da (kèm trắc nghiệm chẩn đoán loại da).
* **Giỏ hàng & Voucher:** Lưu giỏ hàng theo phiên làm việc (`HttpSession`), kiểm tra tồn kho và giới hạn số lượng mua; kiểm tra & áp dụng mã giảm giá (`PINKYNEW`, `VIPBEAUTY`, `WEEKEND`...) qua REST API.
* **Đặt hàng & Thanh toán Real-time:** Bắt buộc đăng nhập (`ROLE_CUSTOMER`) khi checkout; trừ tồn kho nguyên tử trong `@Transactional`; hỗ trợ **COD** và **Chuyển khoản VietQR** tự động xác nhận thanh toán qua **SePay Webhook** (không cần tải lại trang).
* **Trợ lý AI tư vấn:** Ghi nhận hành vi duyệt sản phẩm (`user_activity_logs`) và tích hợp **Google Gemini** (có cơ chế fallback an toàn) để gợi ý mỹ phẩm phù hợp.

### Phân hệ Quản trị viên (Admin Dashboard)
* **Dashboard 3 tầng (`/admin`):** KPI 30 ngày so sánh kỳ liền trước, hàng đợi đơn hàng & tồn kho ưu tiên xử lý, biểu đồ pipeline trạng thái đơn hàng và doanh thu theo danh mục.
* **Quản trị Danh mục & Sản phẩm:** Đầy đủ CRUD kèm kiểm tra toàn vẹn dữ liệu ở tầng Service (chặn xóa danh mục còn sản phẩm, chặn xóa sản phẩm đã phát sinh đơn).
* **Quản trị Đơn hàng & Thống kê:** Chuyển trạng thái theo máy trạng thái hợp lệ (`PENDING → PROCESSING → SHIPPED → DELIVERED / CANCELLED`), tự động hoàn kho khi hủy đơn, xác nhận thu tiền và **xuất báo cáo Excel (`.xlsx`)** bằng Apache POI.
* **Quản trị Người dùng:** Khóa/mở khóa tài khoản với Pessimistic Lock (chặn tự khóa và chặn khóa Admin cuối cùng), tự động vô hiệu hóa phiên ngay lập tức qua `ActiveAccountFilter`.
* **Phân tích xu hướng AI (`/admin/ai-trends`):** Tổng hợp dữ liệu hành vi khách hàng và sinh nhận định kinh doanh bằng Gemini AI.

---

## 3. Công nghệ sử dụng

* **Backend:** Java 21, Spring Boot `4.1.1`, Spring MVC, Spring Data JPA / Hibernate, Spring Security (Session-based + BCrypt), Spring Validation (JSR-380), Spring Mail (`@Async` + `AFTER_COMMIT`).
* **Frontend:** Thymeleaf (SSR), HTML5, CSS3, Vanilla JavaScript.
* **Cơ sở dữ liệu:** MariaDB (`db_pinkycloud`, `utf8mb4_unicode_ci`) với chiến lược Dual-Key (UUID + Business Key `SP26...`, `ORD26...`) và Soft Delete (`is_deleted`).
* **Tích hợp & Tiện ích:** Spring AI (Google Gemini), SePay Webhook (VietQR), Apache POI (`.xlsx`), Springdoc OpenAPI / Swagger UI (`3.2.1`).

---

## 4. Cấu trúc thư mục chính

```text
├── postman/
│   └── PinkyCloud.postman_collection.json   # Bộ test API Postman (thành công + lỗi)
├── src/main/java/iuh/wwwprogramming/
│   ├── config/          # SecurityConfig, OpenApiConfig, AiChatClientConfig...
│   ├── controller/      # MVC Controllers (Storefront, Admin) & api/ (REST Controllers)
│   ├── dto/             # Request/Response DTOs & Session CartDTO
│   ├── entity/          # JPA Entities (User, Category, Product, Order, Voucher...)
│   ├── repository/      # Spring Data JPA Repositories (JOIN FETCH, Specification)
│   ├── security/        # ActiveAccountFilter
│   └── service/         # Business Logic & @Transactional Services
├── src/main/resources/
│   ├── database/        # schema.sql & data.sql (202 sản phẩm, 6 danh mục, đơn mẫu)
│   ├── static/          # CSS, JS, hình ảnh sản phẩm
│   ├── templates/       # Giao diện Thymeleaf (guest/, customer/, cart/, checkout/, admin/)
│   └── application.properties
└── src/test/            # Unit Tests & Integration Tests (Service, Controller, Security)
```

---

## 5. Hướng dẫn cài đặt và chạy dự án

### Yêu cầu môi trường
* **JDK 21** trở lên
* **MariaDB 10.6+** (hoặc MySQL 8+)
* **Maven** (có thể dùng trực tiếp Maven Wrapper `./mvnw` hoặc `.\mvnw.cmd` có sẵn trong repo)

### Bước 1: Clone repository
```bash
git clone <URL_REPOSITORY_CUA_NHOM>
cd <TEN_THU_MUC_DU_AN>
```

### Bước 2: Khởi tạo cơ sở dữ liệu MariaDB
1. Tạo database `db_pinkycloud` với bảng mã UTF-8:
   ```sql
   CREATE DATABASE IF NOT EXISTS db_pinkycloud
   CHARACTER SET utf8mb4
   COLLATE utf8mb4_unicode_ci;
   ```
2. Import lần lượt 2 file script trong thư mục `src/main/resources/database/`:
   * `schema.sql` (khởi tạo cấu trúc bảng)
   * `data.sql` (nạp dữ liệu mẫu: 6 danh mục, 202 sản phẩm, voucher, tin tức, đơn hàng và tài khoản demo)

### Bước 3: Cấu hình biến môi trường (Tùy chọn cho AI & SePay)
Kiểm tra kết nối CSDL trong `src/main/resources/application.properties` (mặc định: `localhost:3306/db_pinkycloud`, user `root`).

Nếu muốn chạy đầy đủ tính năng **Gemini AI** và **SePay Webhook**, thiết lập các biến môi trường sau (không commit key thật lên Git):

```powershell
# PowerShell (Windows)
$env:SPRING_AI_GOOGLE_GENAI_API_KEY="YOUR_GEMINI_API_KEY"
$env:APP_PAYMENT_WEBHOOK_SECRET="YOUR_SEPAY_WEBHOOK_SECRET"
```

> **Lưu ý:** Nếu không cấu hình API Key Gemini, ứng dụng vẫn khởi động và chạy bình thường nhờ cơ chế **Fallback** được cài đặt sẵn.

### Bước 4: Khởi chạy ứng dụng
```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Ứng dụng mặc định chạy tại: **`http://localhost:8081`**

---

## 6. Tài khoản Demo & Đường dẫn quan trọng

### Tài khoản mặc định (trong `data.sql`)
| Vai trò | Email | Mật khẩu   | Trang đích sau đăng nhập |
| :--- | :--- |:-----------| :--- |
| **Quản trị viên (`ROLE_ADMIN`)** | `admin@pinkycloud.com` | *admin123* | `/admin` |
| **Khách hàng (`ROLE_CUSTOMER`)** | `khachhang@pinkycloud.com` | *123456*   | `/` |

### Các đường dẫn truy cập nhanh
* **Trang chủ Storefront:** `http://localhost:8081/`
* **Trang quản trị Admin:** `http://localhost:8081/admin`
* **Tài liệu API (Swagger UI):** `http://localhost:8081/swagger-ui.html`
* **OpenAPI JSON Spec:** `http://localhost:8081/v3/api-docs`

---

## 7. Kiểm thử (Unit Test & Postman)

### Chạy toàn bộ bộ kiểm thử tự động
```powershell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

### Kiểm thử REST API bằng Postman
1. Mở **Postman** → chọn **Import** → chọn file `postman/PinkyCloud.postman_collection.json`.
2. Vào tab **Variables** của Collection, kiểm tra `baseUrl` (`http://localhost:8081`) và điền `webhookSecret` nếu test webhook SePay.
3. Chạy từng request hoặc dùng **Collection Runner** để kiểm tra cả kịch bản thành công (`200 OK`) lẫn các trường hợp lỗi (`400`, `401`, `404`, `422` và chặn quyền `ROLE_ADMIN`).