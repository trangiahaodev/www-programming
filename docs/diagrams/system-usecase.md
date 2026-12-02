# SƠ ĐỒ TỔNG QUAN USE CASE HỆ THỐNG (SYSTEM USE CASE DIAGRAM)
## Hệ thống Quản lý & Bán Mỹ phẩm Trực tuyến PinkyCloud — Phạm vi E-Commerce (28 Use Case)

> **Hình ảnh xuất độ phân giải cao, đường thẳng chuẩn chỉnh (dán trực tiếp vào Word/PDF):**
> ![System Use Case Diagram](../export/01-system-usecase-diagram.png)

---

## 1. Danh sách Tác nhân (Actors)

| Tác nhân | Ký hiệu | Kế thừa | Phạm vi Quyền hạn thực tế (khớp `SecurityConfig.java`) |
| :--- | :--- | :--- | :--- |
| **Khách vãng lai (Guest)** | `GUEST` | — | Truy cập công khai: xem trang chủ, danh sách/chi tiết sản phẩm, tin tức, cẩm nang, áp dụng kiểm tra voucher, quản lý giỏ hàng trên `HttpSession`, đăng ký và đăng nhập. |
| **Khách hàng (Customer)** | `CUST` | Kế thừa `GUEST` | Có toàn bộ quyền của Khách vãng lai; sau khi đăng nhập (`ROLE_CUSTOMER`) được phép thực hiện **Đặt hàng & Thanh toán** (`/checkout/**`) và **Đăng xuất**. |
| **Quản trị viên (Admin)** | `ADMIN` | — | Đăng nhập với quyền `ROLE_ADMIN`; quản trị toàn bộ phân hệ `/admin/**`: Danh mục, Sản phẩm, Đơn hàng, Người dùng, Dashboard và Thống kê doanh thu/Xuất Excel. |

---

## 2. Bảng Tổng hợp 28 Use Case (Khớp 1-1 với Sơ đồ Tổng quát & Mục 8 Đặc tả)

| Mã UC | Phân hệ | Tên Use Case | Tác nhân | Quan hệ UML |
| :--- | :--- | :--- | :--- | :--- |
| **UC-01** | 1. Xác thực | Đăng ký tài khoản | `GUEST` | — |
| **UC-02** | 1. Xác thực | Đăng nhập hệ thống | `GUEST`, `ADMIN` | Được `<<include>>` bởi `UC-11`, `UC-03`, toàn bộ nhóm Admin |
| **UC-03** | 1. Xác thực | Đăng xuất | `CUST`, `ADMIN` | `<<include>> UC-02` |
| **UC-04** | 2. Storefront | Xem trang chủ & Ưu đãi nổi bật | `GUEST`, `CUST` | — |
| **UC-05** | 2. Storefront | Xem danh sách, lọc & tìm kiếm sản phẩm | `GUEST`, `CUST` | — |
| **UC-06** | 2. Storefront | Xem chi tiết sản phẩm & chọn phân loại | `GUEST`, `CUST` | — |
| **UC-07** | 2. Storefront | Xem tin tức & chi tiết bài viết làm đẹp | `GUEST`, `CUST` | — |
| **UC-08** | 2. Storefront | Xem cẩm nang chăm sóc da & chẩn đoán da | `GUEST`, `CUST` | — |
| **UC-09** | 3. Giỏ hàng & TT | Quản lý giỏ hàng (Thêm, xem, sửa, xóa) | `GUEST`, `CUST` | — |
| **UC-10** | 3. Giỏ hàng & TT | Áp dụng mã giảm giá (Voucher) | `GUEST`, `CUST` | `<<extend>> UC-09` |
| **UC-11** | 3. Giỏ hàng & TT | Đặt hàng & Thanh toán (COD / VietQR) | `CUST` | `<<include>> UC-02` |
| **UC-12** | 4. QL Danh mục | Xem danh sách & tìm kiếm danh mục | `ADMIN` | `<<include>> UC-02` |
| **UC-13** | 4. QL Danh mục | Thêm mới danh mục | `ADMIN` | `<<include>> UC-02` |
| **UC-14** | 4. QL Danh mục | Cập nhật danh mục | `ADMIN` | `<<include>> UC-02` |
| **UC-15** | 4. QL Danh mục | Xóa danh mục | `ADMIN` | `<<include>> UC-02` |
| **UC-16** | 4. QL Sản phẩm | Xem danh sách, lọc & tìm kiếm sản phẩm quản trị | `ADMIN` | `<<include>> UC-02` |
| **UC-17** | 4. QL Sản phẩm | Thêm mới sản phẩm | `ADMIN` | `<<include>> UC-02` |
| **UC-18** | 4. QL Sản phẩm | Cập nhật thông tin sản phẩm | `ADMIN` | `<<include>> UC-02` |
| **UC-19** | 4. QL Sản phẩm | Xóa sản phẩm | `ADMIN` | `<<include>> UC-02` |
| **UC-20** | 5. QL Đơn hàng | Xem danh sách & lọc đơn hàng | `ADMIN` | `<<include>> UC-02` |
| **UC-21** | 5. QL Đơn hàng | Xem chi tiết đơn hàng | `ADMIN` | `<<include>> UC-02` |
| **UC-22** | 5. QL Đơn hàng | Cập nhật trạng thái đơn hàng & hoàn kho | `ADMIN` | `<<include>> UC-02` |
| **UC-23** | 5. QL Đơn hàng | Xác nhận thu tiền đơn hàng | `ADMIN` | `<<include>> UC-02` |
| **UC-24** | 5. QL Người dùng | Xem danh sách & tìm kiếm người dùng | `ADMIN` | `<<include>> UC-02` |
| **UC-25** | 5. QL Người dùng | Cập nhật hồ sơ & khóa/mở khóa người dùng | `ADMIN` | `<<include>> UC-02` |
| **UC-26** | 5. QL Người dùng | Xóa người dùng | `ADMIN` | `<<include>> UC-02` |
| **UC-27** | 5. Thống kê | Xem bảng điều khiển tổng quan (Dashboard) | `ADMIN` | `<<include>> UC-02` |
| **UC-28** | 5. Thống kê | Xem thống kê doanh thu & xuất báo cáo Excel | `ADMIN` | `<<include>> UC-02` |
