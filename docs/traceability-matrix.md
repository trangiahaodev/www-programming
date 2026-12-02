# BẢNG ÁNH XẠ ĐỒNG BỘ 1-1 (MASTER TRACEABILITY MATRIX)
## Hệ thống Quản lý & Bán Mỹ phẩm Trực tuyến PinkyCloud — Phạm vi E-Commerce Cốt lõi (`release/beta-0.1`)

> **Nguyên tắc Single Source of Truth (SSOT):** Toàn bộ số lượng Use Case, tên phân hệ, tác nhân, quy trình nghiệp vụ, lớp miền (Domain Class), bảng cơ sở dữ liệu (MariaDB ERD) và luồng gọi hàm (Sequence) được đối chiếu trực tiếp 1-1 từ mã nguồn thực tế nhánh `origin/release/beta-0.1` (đã loại bỏ các thành phần dư `Office` và tách riêng nhóm tính năng AI/Webhook ngoài phạm vi E-commerce cốt lõi).

---

## 1. Tổng hợp Chỉ số Đồng bộ (Consistency Metrics)

| Thành phần Tài liệu | Số lượng chuẩn | Nguồn đối chiếu Code | Hình ảnh xuất sẵn (`docs/export/`) |
| :--- | :---: | :--- | :--- |
| **System Use Case Diagram** | **28 Use Case** (5 phân hệ) | 12 Controller E-commerce | `docs/export/01-system-usecase-diagram.png` |
| **Bảng tổng hợp Use Case (Mục 7.2)** | **28 dòng** (`UC-01` → `UC-28`) | 100% khớp Sơ đồ UC tổng quát | Trong `E-COMMERCE_USECASES_MASTER.md` |
| **Đặc tả Use Case chi tiết (Mục 8)** | **28 đặc tả** (`UC-01` → `UC-28`) | 100% khớp Controller/Service/DTO | Trong `E-COMMERCE_USECASES_MASTER.md` |
| **Biểu đồ Hoạt động (Activity Diagram)** | **28 sơ đồ** | Đánh số bước 1-1 với Main/Alt/Exc Flow | `docs/export/activity/uc-01-activity.png` → `uc-28-activity.png` |
| **Biểu đồ Tuần tự (Sequence Diagram)** | **28 sơ đồ** | Đúng tên Controller, Service, Repo, **MariaDB** | `docs/export/sequence/uc-01-sequence.png` → `uc-28-sequence.png` |
| **Biểu đồ Lớp (Domain Class Diagram)** | **8 Thực thể/Enum** + **2 Session DTO** | `src/main/java/iuh/wwwprogramming/entity/` | `docs/export/02-domain-class-diagram.png` |
| **Biểu đồ Thực thể - Kết hợp (ERD)** | **7 bảng MariaDB** | `src/main/resources/database/schema.sql` | `docs/export/03-database-erd.png` |

---

## 2. Danh sách 28 Use Case E-Commerce Ánh xạ 1-1 vào Mã nguồn

### Phân hệ 1: Xác thực & Tài khoản (Authentication) — 3 UC
| Mã UC | Tên Use Case | Tác nhân | Endpoint thực tế | Controller → Service → Repository | View / Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-01** | Đăng ký tài khoản | Khách vãng lai (Guest) | `GET/POST /register` | `RegistrationController` → `RegistrationServiceImpl` → `UserRepository` (+ `WelcomeMailListener`) | `guest/register.html` → redirect `/login` |
| **UC-02** | Đăng nhập hệ thống | Khách vãng lai, Admin | `GET/POST /login` | `AuthController` + Spring Security → `ShopUserDetailsService`, `ActiveAccountFilter` → `UserRepository` | `guest/login.html` → `/` hoặc `/admin` |
| **UC-03** | Đăng xuất | Khách hàng, Admin | `POST /logout` | Spring Security `LogoutFilter` | redirect `/login?logout` |

### Phân hệ 2: Mua sắm & Nội dung Khách hàng (Storefront) — 5 UC
| Mã UC | Tên Use Case | Tác nhân | Endpoint thực tế | Controller → Service → Repository | View / Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-04** | Xem trang chủ & Ưu đãi nổi bật | Guest, Customer | `GET /`, `/trang-chu` | `HomeController` → `ProductService`, `CategoryService`, `HomeContentService` | `customer/home.html` |
| **UC-05** | Xem danh sách, lọc & tìm kiếm sản phẩm | Guest, Customer | `GET /san-pham`, `/products` | `ProductController` → `ProductService`, `CategoryService` → `ProductRepository`, `CategoryRepository` | `customer/product-list.html` |
| **UC-06** | Xem chi tiết sản phẩm & chọn phân loại | Guest, Customer | `GET /san-pham/{id}`, `/products/{id}` | `ProductController` → `ProductService` → `ProductRepository` | `customer/product-detail.html` |
| **UC-07** | Xem tin tức & chi tiết bài viết làm đẹp | Guest, Customer | `GET /tin-tuc`, `/tin-tuc/{slug}`, `POST /tin-tuc/subscribe` | `NewsController` → `NewsServiceImpl` → `NewsArticleRepository`, `ProductRepository` | `customer/news-list.html`, `news-detail.html` |
| **UC-08** | Xem cẩm nang chăm sóc da & chẩn đoán da | Guest, Customer | `GET /cam-nang` | `NewsController` → `NewsServiceImpl` → `NewsArticleRepository` | `customer/news-list.html` (`isHandbook=true`) |

### Phân hệ 3: Giỏ hàng & Thanh toán (Cart & Checkout) — 3 UC
| Mã UC | Tên Use Case | Tác nhân | Endpoint thực tế | Controller → Service → Repository | View / Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-09** | Quản lý giỏ hàng (Thêm, xem, sửa, xóa) | Guest, Customer | `GET /cart`, `POST /cart/add`, `/update`, `/remove`, `/clear` | `CartController` → `CartServiceImpl` (`HttpSession`) → `ProductRepository` | `cart/cart-view.html` |
| **UC-10** | Áp dụng mã giảm giá (Voucher) | Guest, Customer | `GET /api/vouchers`, `POST /api/vouchers/apply` | `VoucherApiController` → `HomeContentService`, `VoucherRepository` | JSON `VoucherApplyResponse` |
| **UC-11** | Đặt hàng & Thanh toán (COD / VietQR) | Customer (`<<include>> UC-02`) | `GET/POST /checkout`, `GET /checkout/qr/{code}`, `/checkout/success` | `CheckoutController` → `OrderServiceImpl`, `CartServiceImpl` → `ProductRepository`, `OrderRepository`, `UserRepository` | `checkout/checkout-form.html`, `checkout-qr.html`, `order-success.html` |

### Phân hệ 4: Quản trị Danh mục & Sản phẩm (Admin Catalog) — 8 UC
| Mã UC | Tên Use Case | Tác nhân | Endpoint thực tế | Controller → Service → Repository | View / Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-12** | Xem danh sách & tìm kiếm danh mục | Admin | `GET /admin/categories` | `AdminCategoryController` → `CategoryServiceImpl` → `CategoryRepository` | `admin/category-list.html` |
| **UC-13** | Thêm mới danh mục | Admin | `GET/POST /admin/categories/create` | `AdminCategoryController` → `CategoryServiceImpl` → `CategoryRepository` | `admin/category-create.html` |
| **UC-14** | Cập nhật danh mục | Admin | `GET/POST /admin/categories/{id}/edit` | `AdminCategoryController` → `CategoryServiceImpl` → `CategoryRepository` | `admin/category-update.html` |
| **UC-15** | Xóa danh mục | Admin | `POST /admin/categories/{id}/delete` | `AdminCategoryController` → `CategoryServiceImpl` → `CategoryRepository`, `ProductRepository` | redirect `/admin/categories` |
| **UC-16** | Xem danh sách, lọc & tìm kiếm sản phẩm quản trị | Admin | `GET /admin/products` | `AdminProductController` → `ProductServiceImpl`, `CategoryServiceImpl` → `ProductRepository`, `CategoryRepository` | `admin/product-list.html` |
| **UC-17** | Thêm mới sản phẩm | Admin | `GET/POST /admin/products/create` | `AdminProductController` → `ProductServiceImpl`, `CategoryServiceImpl` → `ProductRepository`, `CategoryRepository` | `admin/product-create.html` |
| **UC-18** | Cập nhật thông tin sản phẩm | Admin | `GET/POST /admin/products/edit/{id}` | `AdminProductController` → `ProductServiceImpl`, `CategoryServiceImpl` → `ProductRepository`, `CategoryRepository` | `admin/product-edit.html` |
| **UC-19** | Xóa sản phẩm | Admin | `POST /admin/products/delete/{id}` | `AdminProductController` → `ProductServiceImpl` → `ProductRepository`, `OrderItemRepository` | redirect `/admin/products` |

### Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê (Admin Operations) — 9 UC
| Mã UC | Tên Use Case | Tác nhân | Endpoint thực tế | Controller → Service → Repository | View / Output |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UC-20** | Xem danh sách & lọc đơn hàng | Admin | `GET /admin/orders` | `AdminOrderController` → `OrderServiceImpl` → `OrderRepository` | `admin/order-list.html` |
| **UC-21** | Xem chi tiết đơn hàng | Admin | `GET /admin/orders/{id}` | `AdminOrderController` → `OrderServiceImpl` → `OrderRepository` | `admin/order-detail.html` |
| **UC-22** | Cập nhật trạng thái đơn hàng & hoàn kho | Admin | `POST /admin/orders/{id}/status` | `AdminOrderController` → `OrderServiceImpl` → `OrderRepository`, `ProductRepository` | redirect `/admin/orders/{id}` |
| **UC-23** | Xác nhận thu tiền đơn hàng | Admin | `POST /admin/orders/{id}/payment/confirm` | `AdminOrderController` → `OrderServiceImpl` → `OrderRepository` | redirect `/admin/orders/{id}` |
| **UC-24** | Xem danh sách & tìm kiếm người dùng | Admin | `GET /admin/users` | `AdminUserController` → `UserServiceImpl` → `UserRepository` | `admin/user-list.html` |
| **UC-25** | Cập nhật hồ sơ & khóa/mở khóa người dùng | Admin | `GET/POST /admin/users/{id}/edit` | `AdminUserController` → `UserServiceImpl` → `UserRepository` | `admin/user-edit.html` |
| **UC-26** | Xóa người dùng | Admin | `POST /admin/users/{id}/delete` | `AdminUserController` → `UserServiceImpl` → `UserRepository`, `OrderRepository` | redirect `/admin/users` |
| **UC-27** | Xem bảng điều khiển tổng quan (Dashboard) | Admin | `GET /admin` | `AdminDashboardController` → `AdminDashboardServiceImpl` → `OrderRepository`, `OrderItemRepository`, `ProductRepository` | `admin/dashboard.html` |
| **UC-28** | Xem thống kê doanh thu & xuất báo cáo Excel | Admin | `GET /admin/order-statistics`, `/order-statistics/export` | `AdminDashboardController` → `OrderServiceImpl` (Apache POI `.xlsx`) → `OrderRepository`, `OrderItemRepository` | `admin/order-statistics.html`, `.xlsx` |

---

## 3. Ánh xạ 1-1 Thực thể Miền (Class Diagram) ↔ Bảng MariaDB (ERD)

| STT | Lớp Java (`entity`) | Bảng MariaDB (`schema.sql`) | Khóa chính (PK) | Khóa nghiệp vụ (UK) | Liên kết Logic (`NO_CONSTRAINT`) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 1 | `User` | `users` | `id` (`VARCHAR(36)` UUID) | `user_code`, `email` | `1 : 0..*` tới `orders`; `1 : 0..*` tới `news_articles` (`author_id`) |
| 2 | `Category` | `categories` | `id` (`VARCHAR(36)` UUID) | `category_code` | `1 : 0..*` tới `products` |
| 3 | `Product` | `products` | `id` (`VARCHAR(36)` UUID) | `product_code` | `0..* : 1` tới `categories`; `0..1 : 0..*` tới `order_items` |
| 4 | `Order` | `orders` | `id` (`VARCHAR(36)` UUID) | `order_code` | `0..* : 0..1` tới `users`; `0..* : 0..1` tới `vouchers` (`voucher_id`); `1 : 1..*` tới `order_items`; dùng Enum `OrderStatus` |
| 5 | `OrderItem` | `order_items` | `id` (`VARCHAR(36)` UUID) | — | `1..* : 1` tới `orders`; `0..* : 0..1` tới `products` |
| 6 | `OrderStatus` (Enum) | *(cột `orders.status`)* | — | — | `PENDING`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED` |
| 7 | `Voucher` | `vouchers` | `id` (`BIGINT AUTO_INCREMENT`) | `code` | `0..1 : 0..*` tới `orders` (`voucher_id`) & kiểm tra điều kiện qua `VoucherApiController` |
| 8 | `NewsArticle` | `news_articles` | `id` (`BIGINT AUTO_INCREMENT`) | `slug` | `0..* : 0..1` tới `users` (`author_id`); tham chiếu sản phẩm liên quan qua `linked_product_ids` |
| *(Tạm)* | `CartDTO` & `CartItemDTO` | *(Không lưu DB — `HttpSession`)* | `sessionId` (Runtime) | — | Chứa danh sách `CartItemDTO` tham chiếu `Product` theo `productId` |

> **Các thành phần đã loại bỏ khỏi tài liệu & code để đảm bảo đồng bộ 100%:** `Office` / `offices` / `office_perks` (đã xóa khỏi mã nguồn và `schema.sql`), `Payment` (không tồn tại Entity riêng, lưu trực tiếp trong `Order`), `Review` (không tồn tại Entity riêng), `OrderDetail` (trùng lặp với `OrderItem`), `User.rewardPoints` (không có trong code).
