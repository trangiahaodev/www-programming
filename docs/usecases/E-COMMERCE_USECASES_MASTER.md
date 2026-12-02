# TÀI LIỆU ĐẶC TẢ USE CASE & SƠ ĐỒ THIẾT KẾ (ĐỒNG BỘ 1-1)
## Hệ thống Quản lý & Bán Mỹ phẩm Trực tuyến PinkyCloud — Phạm vi E-Commerce Cốt lõi

> **Phiên bản đồng bộ:** Nhánh `origin/release/beta-0.1` (đã loại bỏ `Office` và các thành phần ngoài phạm vi E-commerce).  
> **Chỉ số đồng bộ:** **28 Use Case** (`UC-01` → `UC-28`) = **28 Đặc tả** = **28 Activity Diagram** = **28 Sequence Diagram** = **8 Thực thể/Enum (+ 2 Session DTO)** = **7 bảng MariaDB**.

---

## 1. Sơ đồ Use Case Tổng quát & Bảng Tổng hợp 28 Use Case

![System Use Case Diagram](../export/01-system-usecase-diagram.png)

| Mã UC | Phân hệ | Tên Use Case | Tác nhân | Endpoint thực tế |
| :--- | :--- | :--- | :--- | :--- |
| **UC-01** | Phân hệ 1: Xác thực & Tài khoản | Đăng ký tài khoản | Khách vãng lai | `GET/POST /register` |
| **UC-02** | Phân hệ 1: Xác thực & Tài khoản | Đăng nhập hệ thống | Người dùng (Guest / Admin) | `GET/POST /login` |
| **UC-03** | Phân hệ 1: Xác thực & Tài khoản | Đăng xuất | Khách hàng / Quản trị viên | `POST /logout` |
| **UC-04** | Phân hệ 2: Mua sắm & Nội dung Khách hàng | Xem trang chủ & Ưu đãi nổi bật | Khách hàng (Guest / Customer) | `GET /, /trang-chu` |
| **UC-05** | Phân hệ 2: Mua sắm & Nội dung Khách hàng | Xem danh sách, lọc & tìm kiếm sản phẩm | Khách hàng (Guest / Customer) | `GET /san-pham, /products` |
| **UC-06** | Phân hệ 2: Mua sắm & Nội dung Khách hàng | Xem chi tiết sản phẩm & chọn phân loại | Khách hàng (Guest / Customer) | `GET /san-pham/{id}, /products/{id}` |
| **UC-07** | Phân hệ 2: Mua sắm & Nội dung Khách hàng | Xem tin tức & chi tiết bài viết làm đẹp | Khách hàng (Guest / Customer) | `GET /tin-tuc, /tin-tuc/{slug}, POST /tin-tuc/subscribe` |
| **UC-08** | Phân hệ 2: Mua sắm & Nội dung Khách hàng | Xem cẩm nang chăm sóc da & chẩn đoán loại da | Khách hàng (Guest / Customer) | `GET /cam-nang` |
| **UC-09** | Phân hệ 3: Giỏ hàng & Thanh toán | Quản lý giỏ hàng (Thêm, xem, sửa, xóa) | Khách hàng (Guest / Customer) | `GET /cart, POST /cart/add, /cart/update, /cart/remove, /cart/clear` |
| **UC-10** | Phân hệ 3: Giỏ hàng & Thanh toán | Áp dụng mã giảm giá (Voucher) | Khách hàng (Guest / Customer) | `GET /api/vouchers, POST /api/vouchers/apply` |
| **UC-11** | Phân hệ 3: Giỏ hàng & Thanh toán | Đặt hàng & Thanh toán (COD / VietQR) | Khách hàng (Customer) | `GET/POST /checkout, GET /checkout/qr/{orderCode}, GET /checkout/success` |
| **UC-12** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Xem danh sách & tìm kiếm danh mục | Quản trị viên | `GET /admin/categories` |
| **UC-13** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Thêm mới danh mục | Quản trị viên | `GET/POST /admin/categories/create` |
| **UC-14** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Cập nhật danh mục | Quản trị viên | `GET/POST /admin/categories/{id}/edit` |
| **UC-15** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Xóa danh mục | Quản trị viên | `POST /admin/categories/{id}/delete` |
| **UC-16** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Xem danh sách, lọc & tìm kiếm sản phẩm quản trị | Quản trị viên | `GET /admin/products` |
| **UC-17** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Thêm mới sản phẩm | Quản trị viên | `GET/POST /admin/products/create` |
| **UC-18** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Cập nhật thông tin sản phẩm | Quản trị viên | `GET/POST /admin/products/edit/{id}` |
| **UC-19** | Phân hệ 4: Quản trị Danh mục & Sản phẩm | Xóa sản phẩm | Quản trị viên | `POST /admin/products/delete/{id}` |
| **UC-20** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xem danh sách & lọc đơn hàng | Quản trị viên | `GET /admin/orders` |
| **UC-21** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xem chi tiết đơn hàng | Quản trị viên | `GET /admin/orders/{id}` |
| **UC-22** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Cập nhật trạng thái đơn hàng & hoàn kho | Quản trị viên | `POST /admin/orders/{id}/status` |
| **UC-23** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xác nhận thu tiền đơn hàng | Quản trị viên | `POST /admin/orders/{id}/payment/confirm` |
| **UC-24** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xem danh sách & tìm kiếm người dùng | Quản trị viên | `GET /admin/users` |
| **UC-25** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Cập nhật hồ sơ & khóa/mở khóa người dùng | Quản trị viên | `GET/POST /admin/users/{id}/edit` |
| **UC-26** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xóa người dùng | Quản trị viên | `POST /admin/users/{id}/delete` |
| **UC-27** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xem bảng điều khiển tổng quan (Dashboard) | Quản trị viên | `GET /admin` |
| **UC-28** | Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê | Xem thống kê doanh thu & xuất báo cáo Excel | Quản trị viên | `GET /admin/order-statistics, GET /admin/order-statistics/export` |

---

## 2. Đặc tả Chi tiết 28 Use Case (Kèm Activity & Sequence Diagram)

### Phân hệ 1: Xác thực & Tài khoản

#### UC-01: Đăng ký tài khoản

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-01` |
| **Tên Use Case** | Đăng ký tài khoản |
| **Endpoint thực tế** | `GET/POST /register` |
| **Mô tả sơ lược** | Khách vãng lai nhập thông tin cá nhân (Họ tên, Email, Số điện thoại, Địa chỉ, Mật khẩu, Xác nhận mật khẩu) để tạo tài khoản Khách hàng mới. Hệ thống kiểm tra JSR-380, đảm bảo Email duy nhất, mã hóa BCrypt và gửi email chào mừng bất đồng bộ. |
| **Actor chính** | Khách vãng lai |
| **Actor phụ** | Máy chủ thư điện tử (SMTP) |
| **Tiền điều kiện** | - Người dùng chưa đăng nhập vào hệ thống. |
| **Hậu điều kiện** | - Tài khoản mới được tạo với vai trò ROLE_CUSTOMER, trạng thái active = true và mã user_code duy nhất.<br>- Email chào mừng được gửi bất đồng bộ sau khi transaction commit thành công.<br>- Chuyển hướng về trang /login kèm thông báo thành công. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn chức năng "Đăng ký" trên thanh điều hướng. | |
| | 2. Hiển thị biểu mẫu đăng ký tài khoản (guest/register.html). |
| 3. Nhập Họ tên, Email, SĐT, Địa chỉ, Mật khẩu, Xác nhận mật khẩu và nhấn "Đăng ký". | |
| | 4. Kiểm tra tính hợp lệ dữ liệu (JSR-380) và kiểm tra tính duy nhất của Email. |
| | 5. Mã hóa mật khẩu bằng BCrypt, sinh mã userCode, lưu User vào MariaDB và phát sự kiện gửi email chào mừng (@Async). |
| | 6. Chuyển hướng về /login kèm thông báo đăng ký thành công. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn liên kết "Đã có tài khoản? Đăng nhập ngay". | |
| | 3.2. Chuyển hướng sang màn hình /login. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Dữ liệu không hợp lệ (trống, email sai định dạng, mật khẩu < 6 ký tự, xác nhận không khớp). | |
| | 4.1.2. Giữ lại thông tin đã nhập (trừ mật khẩu), hiển thị lỗi từng trường và quay lại bước 3. |
| 4.2.1. Email đăng ký đã tồn tại trong bảng users. | |
| | 4.2.2. Hiển thị lỗi "Email đã tồn tại trong hệ thống" và quay lại bước 3. |
| | 5.1.1. Máy chủ SMTP gặp sự cố khi gửi email chào mừng: ghi log cảnh báo nhưng vẫn giữ nguyên tài khoản đã tạo. |

**Activity Diagram — UC-01:**
![Activity UC-01](../export/activity/uc-01-activity.png)

**Sequence Diagram — UC-01:**
![Sequence UC-01](../export/sequence/uc-01-sequence.png)

---

#### UC-02: Đăng nhập hệ thống

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-02` |
| **Tên Use Case** | Đăng nhập hệ thống |
| **Endpoint thực tế** | `GET/POST /login` |
| **Mô tả sơ lược** | Người dùng nhập Email và Mật khẩu để xác thực tài khoản qua Spring Security. Hệ thống đối chiếu mật khẩu BCrypt, kiểm tra trạng thái active và điều hướng theo vai trò (ROLE_ADMIN → /admin, ROLE_CUSTOMER → /). |
| **Actor chính** | Người dùng (Guest / Admin) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng chưa đăng nhập và truy cập trang /login. |
| **Hậu điều kiện** | - Phiên đăng nhập (SecurityContext) được thiết lập thành công.<br>- Admin được chuyển tới /admin; Customer được chuyển tới /.<br>- ActiveAccountFilter tự động kiểm tra trạng thái tài khoản trên mọi request tiếp theo. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn "Đăng nhập" trên thanh điều hướng. | |
| | 2. Hiển thị biểu mẫu đăng nhập (guest/login.html). |
| 3. Nhập Email, Mật khẩu và nhấn "Đăng nhập". | |
| | 4. Spring Security gọi ShopUserDetailsService tải User theo email, kiểm tra mật khẩu BCrypt và trạng thái active/isDeleted. |
| | 5. Xác thực thành công, cấp quyền theo role và chuyển hướng (/admin cho ADMIN, / cho CUSTOMER). |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn liên kết "Chưa có tài khoản? Đăng ký ngay". | |
| | 3.2. Chuyển sang trang /register (UC-01). |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Email không tồn tại hoặc mật khẩu không khớp. | |
| | 4.1.2. Chuyển hướng /login?error và hiển thị thông báo sai thông tin đăng nhập. |
| 4.2.1. Tài khoản đang bị khóa (active = false) hoặc bị xóa mềm. | |
| | 4.2.2. Từ chối đăng nhập, chuyển hướng /login?error và yêu cầu liên hệ quản trị viên. |

**Activity Diagram — UC-02:**
![Activity UC-02](../export/activity/uc-02-activity.png)

**Sequence Diagram — UC-02:**
![Sequence UC-02](../export/sequence/uc-02-sequence.png)

---

#### UC-03: Đăng xuất

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-03` |
| **Tên Use Case** | Đăng xuất |
| **Endpoint thực tế** | `POST /logout` |
| **Mô tả sơ lược** | Người dùng đã đăng nhập thực hiện kết thúc phiên làm việc hiện tại một cách an toàn qua Spring Security LogoutFilter. |
| **Actor chính** | Khách hàng / Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng đã đăng nhập hợp lệ vào hệ thống (UC-02). |
| **Hậu điều kiện** | - SecurityContext bị xóa và HTTP Session được hủy.<br>- Chuyển hướng về /login?logout kèm thông báo đã đăng xuất. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Đăng xuất" trên thanh menu tài khoản / trang quản trị. | |
| | 2. Gửi yêu cầu POST /logout kèm CSRF token đến Spring Security. |
| | 3. Hủy SecurityContext, vô hiệu hóa HttpSession hiện tại. |
| | 4. Chuyển hướng về /login?logout và hiển thị thông báo đăng xuất thành công. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1. Người dùng không nhấn đăng xuất và tiếp tục thao tác. | |
| | 1.2. Duy trì phiên làm việc hiện tại. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 2.1.1. Phiên làm việc đã hết hạn trước đó hoặc thiếu CSRF token: Spring Security chuyển về /login. |

**Activity Diagram — UC-03:**
![Activity UC-03](../export/activity/uc-03-activity.png)

**Sequence Diagram — UC-03:**
![Sequence UC-03](../export/sequence/uc-03-sequence.png)

---

### Phân hệ 2: Mua sắm & Nội dung Khách hàng

#### UC-04: Xem trang chủ & Ưu đãi nổi bật

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-04` |
| **Tên Use Case** | Xem trang chủ & Ưu đãi nổi bật |
| **Endpoint thực tế** | `GET /, /trang-chu` |
| **Mô tả sơ lược** | Khách hàng truy cập trang chủ PinkyCloud để xem banner chiến dịch, thương hiệu nổi bật, sản phẩm bán chạy/mới nhất, danh mục, voucher khả dụng và tin tức làm đẹp mới nhất. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng truy cập website cửa hàng PinkyCloud. |
| **Hậu điều kiện** | - Giao diện trang chủ (customer/home.html) hiển thị đầy đủ các khối nội dung.<br>- Dữ liệu cơ sở dữ liệu không bị thay đổi. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Truy cập địa chỉ trang chủ / hoặc /trang-chu. | |
| | 2. Truy vấn Top thương hiệu, 4 sản phẩm nổi bật, 6 sản phẩm Hot Deals, 6 sản phẩm mới, danh mục hoạt động, 3 tin tức nổi bật và danh sách voucher khả dụng. |
| | 3. Hiển thị trang chủ (customer/home.html) với đầy đủ banner, danh mục, sản phẩm và ưu đãi. |
| 4. Xem các khối nội dung và chọn sản phẩm / danh mục / bài viết muốn khám phá. | |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1. Nhập từ khóa trực tiếp vào thanh tìm kiếm trên trang chủ. | |
| | 1.2. Chuyển hướng sang /san-pham?keyword=... (UC-05). |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 2.1.1. Danh sách sản phẩm nổi bật thiếu dữ liệu (< 4 SP): hệ thống tự động bổ sung từ danh sách Hot Products. |
| | 2.2.1. Lỗi truy vấn CSDL: hiển thị thông báo lỗi thân thiện. |

**Activity Diagram — UC-04:**
![Activity UC-04](../export/activity/uc-04-activity.png)

**Sequence Diagram — UC-04:**
![Sequence UC-04](../export/sequence/uc-04-sequence.png)

---

#### UC-05: Xem danh sách, lọc & tìm kiếm sản phẩm

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-05` |
| **Tên Use Case** | Xem danh sách, lọc & tìm kiếm sản phẩm |
| **Endpoint thực tế** | `GET /san-pham, /products` |
| **Mô tả sơ lược** | Khách hàng xem danh sách sản phẩm mỹ phẩm đang mở bán dạng lưới có phân trang, hỗ trợ lọc theo danh mục, tìm kiếm theo từ khóa và sắp xếp theo tiêu chí (phổ biến, giá tăng/giảm, mới nhất). |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng truy cập website cửa hàng. |
| **Hậu điều kiện** | - Hiển thị chính xác danh sách sản phẩm đang hoạt động (active = true) theo tiêu chí lọc/tìm kiếm và phân trang.<br>- Không làm thay đổi dữ liệu hệ thống. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Sản phẩm" trên thanh điều hướng. | |
| | 2. Truy vấn danh mục hoạt động và trang đầu tiên sản phẩm đang mở bán (12 SP/trang). |
| | 3. Hiển thị giao diện customer/product-list.html kèm thanh lọc danh mục, ô tìm kiếm, bộ sắp xếp và phân trang. |
| 4. Chọn danh mục, nhập từ khóa hoặc đổi tiêu chí sắp xếp / chuyển trang. | |
| | 5. Truy vấn lại danh sách sản phẩm thỏa điều kiện và cập nhật hiển thị. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Không có sản phẩm nào khớp điều kiện lọc/tìm kiếm: hiển thị trạng thái trống kèm nút xem tất cả sản phẩm. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 2.1.1. Lỗi kết nối CSDL khi tải danh sách: hiển thị thông báo lỗi "Không thể tải danh sách sản phẩm lúc này". |

**Activity Diagram — UC-05:**
![Activity UC-05](../export/activity/uc-05-activity.png)

**Sequence Diagram — UC-05:**
![Sequence UC-05](../export/sequence/uc-05-sequence.png)

---

#### UC-06: Xem chi tiết sản phẩm & chọn phân loại

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-06` |
| **Tên Use Case** | Xem chi tiết sản phẩm & chọn phân loại |
| **Endpoint thực tế** | `GET /san-pham/{id}, /products/{id}` |
| **Mô tả sơ lược** | Khách hàng xem chi tiết mỹ phẩm (ảnh, thương hiệu, giá, giảm giá, tồn kho thực tế, xuất xứ, mô tả, thành phần, hướng dẫn sử dụng), chọn phân loại và số lượng (tối đa min(tồn kho, 10)) trước khi thêm giỏ hoặc mua ngay. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Khách hàng nhấn chọn một sản phẩm từ trang chủ hoặc danh sách sản phẩm. |
| **Hậu điều kiện** | - Hiển thị đầy đủ thông tin chi tiết sản phẩm và 4 sản phẩm liên quan cùng danh mục.<br>- Khóa nút mua nếu sản phẩm hết hàng (stockQuantity <= 0). |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn chọn một sản phẩm bất kỳ. | |
| | 2. Truy vấn thông tin chi tiết sản phẩm (JOIN FETCH category) và 4 sản phẩm liên quan cùng danh mục. |
| | 3. Hiển thị customer/product-detail.html (ảnh, giá, tồn kho, biến thể, mô tả, thành phần, HDSD). |
| 4. Chọn phân loại, điều chỉnh số lượng (1 đến min(stock, 10)) và nhấn "Thêm vào giỏ" hoặc "Mua ngay" (chuyển sang UC-09). | |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 3.1. Sản phẩm hết hàng (stockQuantity = 0): hiển thị "Tạm thời hết hàng", khóa nút "Thêm vào giỏ" và "Mua ngay". |
| 4.1. Nhấn chọn sản phẩm gợi ý liên quan: chuyển sang xem chi tiết sản phẩm đó. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Sản phẩm không tồn tại hoặc đã ngừng kinh doanh (active = false). | |
| | 2.1.2. Chuyển hướng về /san-pham kèm thông báo lỗi "Không tìm thấy sản phẩm". |

**Activity Diagram — UC-06:**
![Activity UC-06](../export/activity/uc-06-activity.png)

**Sequence Diagram — UC-06:**
![Sequence UC-06](../export/sequence/uc-06-sequence.png)

---

#### UC-07: Xem tin tức & chi tiết bài viết làm đẹp

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-07` |
| **Tên Use Case** | Xem tin tức & chi tiết bài viết làm đẹp |
| **Endpoint thực tế** | `GET /tin-tuc, /tin-tuc/{slug}, POST /tin-tuc/subscribe` |
| **Mô tả sơ lược** | Khách hàng xem danh sách bài viết tin tức làm đẹp, bài tiêu điểm, lọc theo chuyên mục/từ khóa, đọc chi tiết bài viết kèm sản phẩm liên quan và đăng ký nhận bản tin. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng truy cập website PinkyCloud. |
| **Hậu điều kiện** | - Danh sách tin tức hoặc nội dung chi tiết bài viết được hiển thị đầy đủ.<br>- Không làm sai lệch dữ liệu đơn hàng hay sản phẩm. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Tin tức" trên thanh điều hướng. | |
| | 2. Truy vấn bài viết tiêu điểm (PageRequest(0,1)), danh sách chuyên mục và bài viết đang hoạt động. |
| | 3. Hiển thị giao diện customer/news-list.html. |
| 4. Chọn một bài viết cụ thể để đọc chi tiết. | |
| | 5. Truy vấn bài viết theo slug, sản phẩm liên quan (linkedProductIds), bài viết cùng chủ đề và hiển thị customer/news-detail.html. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Lọc theo chuyên mục hoặc tìm kiếm bài viết theo từ khóa. | |
| | 3.2. Trả về danh sách bài viết khớp điều kiện. |
| 3.3. Nhập email đăng ký bản tin (POST /tin-tuc/subscribe). | |
| | 3.4. Kiểm tra định dạng email và phản hồi đăng ký thành công. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Slug bài viết không tồn tại hoặc đã bị gỡ. | |
| | 4.1.2. Chuyển hướng về /tin-tuc kèm thông báo "Không tìm thấy bài viết yêu cầu". |

**Activity Diagram — UC-07:**
![Activity UC-07](../export/activity/uc-07-activity.png)

**Sequence Diagram — UC-07:**
![Sequence UC-07](../export/sequence/uc-07-sequence.png)

---

#### UC-08: Xem cẩm nang chăm sóc da & chẩn đoán loại da

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-08` |
| **Tên Use Case** | Xem cẩm nang chăm sóc da & chẩn đoán loại da |
| **Endpoint thực tế** | `GET /cam-nang` |
| **Mô tả sơ lược** | Khách hàng truy cập Cẩm nang chăm sóc da để xem lộ trình skincare chuẩn, bài viết hướng dẫn và thực hiện bài trắc nghiệm chẩn đoán loại da (Da dầu, Da khô, Da hỗn hợp, Da nhạy cảm) để nhận gợi ý sản phẩm phù hợp. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng truy cập website PinkyCloud. |
| **Hậu điều kiện** | - Hiển thị giao diện Cẩm nang (customer/news-list.html với isHandbook = true) cùng công cụ chẩn đoán da.<br>- Không làm thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Cẩm nang" trên thanh menu website. | |
| | 2. NewsController nhận diện đường dẫn /cam-nang (đặt isHandbook = true), truy vấn danh sách bài cẩm nang và bài tiêu điểm. |
| | 3. Hiển thị giao diện Cẩm nang chăm sóc da gồm quy trình skincare, bài viết và bộ câu hỏi chẩn đoán loại da. |
| 4. Xem nội dung hướng dẫn hoặc nhấn chọn bài viết/sản phẩm gợi ý để xem chi tiết. | |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1. Thực hiện trả lời các câu hỏi trong bài trắc nghiệm chẩn đoán loại da. | |
| | 4.2. Phân tích câu trả lời phía client, xác định loại da và gợi ý quy trình/sản phẩm phù hợp. |
| 4.3. Nhấn "Làm lại bài kiểm tra" để đặt lại kết quả chẩn đoán. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 2.1.1. Lỗi truy vấn dữ liệu bài viết cẩm nang: hiển thị thông báo lỗi "Không thể tải nội dung cẩm nang lúc này". |

**Activity Diagram — UC-08:**
![Activity UC-08](../export/activity/uc-08-activity.png)

**Sequence Diagram — UC-08:**
![Sequence UC-08](../export/sequence/uc-08-sequence.png)

---

### Phân hệ 3: Giỏ hàng & Thanh toán

#### UC-09: Quản lý giỏ hàng (Thêm, xem, sửa, xóa)

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-09` |
| **Tên Use Case** | Quản lý giỏ hàng (Thêm, xem, sửa, xóa) |
| **Endpoint thực tế** | `GET /cart, POST /cart/add, /cart/update, /cart/remove, /cart/clear` |
| **Mô tả sơ lược** | Khách hàng thêm sản phẩm vào giỏ hàng tạm thời lưu trong HttpSession (không lưu DB trước khi thanh toán), xem danh sách, cập nhật số lượng, xóa từng món hoặc làm trống toàn bộ giỏ hàng. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Người dùng đang truy cập website PinkyCloud. |
| **Hậu điều kiện** | - CartDTO trong HttpSession được cập nhật chính xác tổng số lượng (totalQuantity) và tổng tiền tạm tính (totalAmount).<br>- Chưa trừ tồn kho vật lý và chưa tạo đơn hàng trong CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn sản phẩm, số lượng (tối đa 10) và nhấn "Thêm vào giỏ" (POST /cart/add). | |
| | 2. Kiểm tra sản phẩm tồn tại, đang active và tổng số lượng không vượt quá tồn kho. |
| | 3. Cập nhật CartDTO trong HttpSession, tính lại tổng tiền tạm tính và hiển thị thông báo thành công. |
| 4. Mở trang giỏ hàng (GET /cart). | |
| | 5. Đồng bộ lại giá/tồn kho từ MariaDB và hiển thị cart/cart-view.html. |
| 6. Thay đổi số lượng món hàng và nhấn cập nhật (POST /cart/update). | |
| | 7. Kiểm tra số lượng > 0 và <= tồn kho, cập nhật CartDTO trong HttpSession và tính lại tổng tiền. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1. Nhấn "Mua ngay" (action=buyNow): hệ thống thêm vào giỏ và chuyển thẳng tới /checkout (UC-11). | |
| | 5.1. Giỏ hàng trống: hiển thị giao diện giỏ hàng trống kèm nút "Tiếp tục mua sắm". |
| 6.1. Nhấn "Xóa" 1 món (POST /cart/remove) hoặc "Xóa toàn bộ" (POST /cart/clear). | |
| | 6.2. Xóa món tương ứng hoặc làm rỗng CartDTO trong HttpSession và cập nhật trang /cart. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Sản phẩm không tồn tại hoặc ngừng bán: báo lỗi và quay lại trang trước. | |
| 2.2.1. Số lượng yêu cầu <= 0 hoặc vượt tồn kho: báo lỗi và giữ nguyên số lượng cũ trong giỏ. | |

**Activity Diagram — UC-09:**
![Activity UC-09](../export/activity/uc-09-activity.png)

**Sequence Diagram — UC-09:**
![Sequence UC-09](../export/sequence/uc-09-sequence.png)

---

#### UC-10: Áp dụng mã giảm giá (Voucher)

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-10` |
| **Tên Use Case** | Áp dụng mã giảm giá (Voucher) |
| **Endpoint thực tế** | `GET /api/vouchers, POST /api/vouchers/apply` |
| **Mô tả sơ lược** | Khách hàng xem danh sách voucher khuyến mãi khả dụng và nhập/chọn mã giảm giá để hệ thống kiểm tra điều kiện áp dụng (hạng khách hàng, khách mới, cuối tuần, giá trị đơn tối thiểu) và tính số tiền giảm tương ứng. |
| **Actor chính** | Khách hàng (Guest / Customer) |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Khách hàng đang ở trang chủ hoặc giỏ hàng có giá trị đơn dự kiến. |
| **Hậu điều kiện** | - Hệ thống trả về kết quả kiểm tra hợp lệ kèm số tiền chiết khấu (discountAmount) và số tiền sau giảm (finalAmount). |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Xem danh sách ưu đãi hoặc nhập mã voucher cần áp dụng. | |
| | 2. Gửi yêu cầu POST /api/vouchers/apply chứa mã code, giá trị đơn và hạng khách hàng. |
| | 3. Truy vấn Voucher đang active từ MariaDB theo code (không phân biệt hoa thường). |
| | 4. Kiểm tra điều kiện đối tượng (VIP_ONLY, NEW_CUSTOMER, WEEKEND_ONLY) và giá trị đơn hàng tối thiểu (minOrderAmount). |
| | 5. Tính mức giảm giá theo phần trăm (discountPercent) hoặc số tiền cố định (discountAmount) và trả về JSON VoucherApplyResponse. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Mã VIPBEAUTY có mức giảm % vượt quá trần 200.000đ: hệ thống tự động giới hạn mức giảm tối đa 200.000đ. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1.1. Mã voucher để trống, không tồn tại hoặc đã ngừng hoạt động: trả về valid = false (NOT_FOUND). | |
| 4.1.1. Không đủ điều kiện VIP, khách mới, cuối tuần hoặc chưa đạt minOrderAmount: trả về valid = false kèm thông báo chi tiết. | |

**Activity Diagram — UC-10:**
![Activity UC-10](../export/activity/uc-10-activity.png)

**Sequence Diagram — UC-10:**
![Sequence UC-10](../export/sequence/uc-10-sequence.png)

---

#### UC-11: Đặt hàng & Thanh toán (COD / VietQR)

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-11` |
| **Tên Use Case** | Đặt hàng & Thanh toán (COD / VietQR) |
| **Endpoint thực tế** | `GET/POST /checkout, GET /checkout/qr/{orderCode}, GET /checkout/success` |
| **Mô tả sơ lược** | Khách hàng đã đăng nhập xác nhận thông tin giao nhận, chọn phương thức thanh toán (COD hoặc Chuyển khoản VietQR) để tạo đơn hàng. Hệ thống kiểm tra & trừ tồn kho trong transaction, lưu Order & OrderItem (đóng băng giá lịch sử), xóa giỏ hàng và gửi email xác nhận bất đồng bộ. |
| **Actor chính** | Khách hàng (Customer) |
| **Actor phụ** | Hệ thống VietQR, Máy chủ thư điện tử |
| **Tiền điều kiện** | - Khách hàng đã đăng nhập với quyền ROLE_CUSTOMER (<<include>> UC-02).<br>- Giỏ hàng trong HttpSession có ít nhất 1 sản phẩm. |
| **Hậu điều kiện** | - Đơn hàng mới (orders) ở trạng thái PENDING, paymentStatus = UNPAID và các dòng chi tiết (order_items) được lưu vào MariaDB.<br>- Tồn kho (stockQuantity) bị trừ và soldCount được cộng tương ứng.<br>- Giỏ hàng trong HttpSession được làm trống hoàn toàn và phát sự kiện gửi email xác nhận. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Tiến hành thanh toán" từ trang giỏ hàng (GET /checkout). | |
| | 2. Spring Security kiểm tra ROLE_CUSTOMER; CheckoutController kiểm tra giỏ khác rỗng, tự động điền sẵn họ tên/SĐT/địa chỉ của User và hiển thị checkout/checkout-form.html. |
| 3. Kiểm tra/nhập thông tin người nhận, ghi chú, chọn phương thức thanh toán (COD hoặc BANKING) và nhấn "Xác nhận đặt hàng". | |
| | 4. Kiểm tra hợp lệ CheckoutRequestDTO (JSR-380). |
| | 5. Trong @Transactional(rollbackFor=Exception.class): kiểm tra từng sản phẩm còn active & đủ tồn kho, trừ stockQuantity, tăng soldCount, sinh orderCode duy nhất (ORD...), lưu Order & OrderItem, xóa giỏ hàng và phát OrderPlacedEvent. |
| | 6. Nếu COD: chuyển hướng /checkout/success hiển thị mã đơn hàng và thông tin xác nhận. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Quay lại giỏ hàng" để chỉnh sửa món hàng (chuyển về /cart). | |
| | 6.1. Nếu chọn phương thức BANKING: chuyển hướng /checkout/qr/{orderCode} hiển thị mã VietQR (ngân hàng, số tài khoản, số tiền, nội dung mã đơn) chờ xác nhận thanh toán. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Chưa đăng nhập: Spring Security chuyển hướng về /login. | |
| 2.2.1. Giỏ hàng trống: chuyển hướng /cart kèm thông báo giỏ hàng đang trống. | |
| 4.1.1. Thông tin giao nhận không hợp lệ: giữ lại dữ liệu form và báo lỗi từng trường. | |
| | 5.1.1. Sản phẩm hết hàng hoặc không đủ tồn kho tại thời điểm đặt: rollback toàn bộ transaction, giữ nguyên giỏ hàng và báo lỗi. |

**Activity Diagram — UC-11:**
![Activity UC-11](../export/activity/uc-11-activity.png)

**Sequence Diagram — UC-11:**
![Sequence UC-11](../export/sequence/uc-11-sequence.png)

---

### Phân hệ 4: Quản trị Danh mục & Sản phẩm

#### UC-12: Xem danh sách & tìm kiếm danh mục

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-12` |
| **Tên Use Case** | Xem danh sách & tìm kiếm danh mục |
| **Endpoint thực tế** | `GET /admin/categories` |
| **Mô tả sơ lược** | Quản trị viên xem toàn bộ danh sách danh mục mỹ phẩm dưới dạng bảng phân trang (Mã danh mục, Tên, Mô tả, Số sản phẩm, Trạng thái), hỗ trợ tìm kiếm theo từ khóa. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Hiển thị danh sách danh mục chính xác theo từ khóa và phân trang.<br>- Không làm thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Quản lý danh mục" trên thanh menu quản trị. | |
| | 2. Truy vấn danh sách danh mục có phân trang (page, size mặc định 10). |
| | 3. Hiển thị giao diện admin/category-list.html kèm ô tìm kiếm, bảng dữ liệu và phân trang. |
| 4. Nhập từ khóa tìm kiếm hoặc chuyển trang. | |
| | 5. Lọc danh sách theo từ khóa (mã hoặc tên danh mục) và cập nhật bảng hiển thị. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Không có danh mục khớp từ khóa: hiển thị thông báo trống trên bảng dữ liệu. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1.1. Không có quyền ROLE_ADMIN hoặc hết phiên: Spring Security từ chối và yêu cầu đăng nhập lại. | |

**Activity Diagram — UC-12:**
![Activity UC-12](../export/activity/uc-12-activity.png)

**Sequence Diagram — UC-12:**
![Sequence UC-12](../export/sequence/uc-12-sequence.png)

---

#### UC-13: Thêm mới danh mục

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-13` |
| **Tên Use Case** | Thêm mới danh mục |
| **Endpoint thực tế** | `GET/POST /admin/categories/create` |
| **Mô tả sơ lược** | Quản trị viên tạo một danh mục mỹ phẩm mới gồm Mã danh mục, Tên danh mục, Mô tả và Trạng thái hoạt động. Hệ thống kiểm tra hợp lệ và đảm bảo không trùng Mã lẫn Tên danh mục. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Danh mục mới được lưu vào bảng categories với UUID tự sinh.<br>- Chuyển hướng (PRG) về /admin/categories kèm thông báo thành công. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Thêm mới danh mục" trên trang danh sách. | |
| | 2. Hiển thị biểu mẫu admin/category-create.html với trạng thái mặc định active = true. |
| 3. Nhập Mã danh mục, Tên danh mục, Mô tả, Trạng thái và nhấn "Lưu danh mục". | |
| | 4. Kiểm tra hợp lệ CategoryCreateDTO (JSR-380) và kiểm tra duy nhất Mã danh mục & Tên danh mục. |
| | 5. Lưu thực thể Category vào MariaDB. |
| | 6. Chuyển hướng /admin/categories kèm thông báo "Thêm mới danh mục mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ": không lưu dữ liệu và quay về /admin/categories. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Dữ liệu không hợp lệ (Mã/Tên trống hoặc vượt độ dài): giữ form và báo lỗi từng trường. | |
| 4.2.1. Mã danh mục hoặc Tên danh mục đã tồn tại: giữ form và báo lỗi trùng lặp. | |

**Activity Diagram — UC-13:**
![Activity UC-13](../export/activity/uc-13-activity.png)

**Sequence Diagram — UC-13:**
![Sequence UC-13](../export/sequence/uc-13-sequence.png)

---

#### UC-14: Cập nhật danh mục

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-14` |
| **Tên Use Case** | Cập nhật danh mục |
| **Endpoint thực tế** | `GET/POST /admin/categories/{id}/edit` |
| **Mô tả sơ lược** | Quản trị viên chỉnh sửa Tên, Mô tả và Trạng thái hoạt động của một danh mục hiện có (Mã danh mục chỉ đọc). Hệ thống kiểm tra hợp lệ và tránh trùng tên với danh mục khác. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Danh mục cần cập nhật đang tồn tại trong CSDL. |
| **Hậu điều kiện** | - Thông tin danh mục được cập nhật trong bảng categories.<br>- Chuyển hướng (PRG) về /admin/categories kèm thông báo thành công. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Chỉnh sửa" tại một danh mục trên bảng danh sách. | |
| | 2. Tải thông tin danh mục theo ID và hiển thị admin/category-update.html (Mã danh mục chỉ đọc). |
| 3. Chỉnh sửa Tên, Mô tả hoặc Trạng thái và nhấn "Cập nhật danh mục". | |
| | 4. Kiểm tra hợp lệ CategoryUpdateDTO và kiểm tra trùng tên với các danh mục khác. |
| | 5. Lưu thay đổi vào MariaDB. |
| | 6. Chuyển hướng /admin/categories kèm thông báo "Cập nhật danh mục mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ": không lưu thay đổi và quay về /admin/categories. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Danh mục không tồn tại: chuyển hướng /admin/categories kèm thông báo lỗi. | |
| 4.1.1. Dữ liệu sai định dạng hoặc trùng tên danh mục khác: giữ form và báo lỗi. | |

**Activity Diagram — UC-14:**
![Activity UC-14](../export/activity/uc-14-activity.png)

**Sequence Diagram — UC-14:**
![Sequence UC-14](../export/sequence/uc-14-sequence.png)

---

#### UC-15: Xóa danh mục

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-15` |
| **Tên Use Case** | Xóa danh mục |
| **Endpoint thực tế** | `POST /admin/categories/{id}/delete` |
| **Mô tả sơ lược** | Quản trị viên xóa một danh mục không còn sử dụng. Hệ thống thực thi ràng buộc toàn vẹn ở tầng Service (Java): chỉ cho phép xóa nếu danh mục không chứa bất kỳ sản phẩm nào. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Danh mục cần xóa đang tồn tại trong hệ thống. |
| **Hậu điều kiện** | - Danh mục rỗng bị xóa khỏi bảng categories.<br>- Chuyển hướng (PRG) về /admin/categories kèm thông báo kết quả. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Xóa" tại danh mục trên trang quản lý. | |
| | 2. Hiển thị hộp thoại xác nhận thao tác xóa. |
| 3. Nhấn "Xác nhận xóa" (POST /admin/categories/{id}/delete). | |
| | 4. Kiểm tra danh mục tồn tại và kiểm tra số lượng sản phẩm trực thuộc qua ProductRepository. |
| | 5. Xác nhận danh mục rỗng (0 sản phẩm), tiến hành xóa danh mục khỏi MariaDB. |
| | 6. Chuyển hướng /admin/categories kèm thông báo "Xóa danh mục mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ" trên hộp thoại xác nhận: đóng hộp thoại, không gửi request. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Danh mục không tồn tại: chuyển hướng kèm thông báo "Không tìm thấy danh mục". | |
| 4.2.1. Danh mục đang chứa sản phẩm liên kết: từ chối xóa, giữ nguyên dữ liệu và thông báo lỗi ràng buộc. | |

**Activity Diagram — UC-15:**
![Activity UC-15](../export/activity/uc-15-activity.png)

**Sequence Diagram — UC-15:**
![Sequence UC-15](../export/sequence/uc-15-sequence.png)

---

#### UC-16: Xem danh sách, lọc & tìm kiếm sản phẩm quản trị

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-16` |
| **Tên Use Case** | Xem danh sách, lọc & tìm kiếm sản phẩm quản trị |
| **Endpoint thực tế** | `GET /admin/products` |
| **Mô tả sơ lược** | Quản trị viên xem toàn bộ danh sách sản phẩm trong kho dưới dạng bảng phân trang (Ảnh, Mã SP, Tên, Thương hiệu, Danh mục, Giá bán, Tồn kho, Trạng thái), hỗ trợ tìm kiếm theo từ khóa và lọc theo danh mục. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Hiển thị danh sách sản phẩm chính xác theo tiêu chí tìm kiếm, danh mục và phân trang (10/20/50 dòng).<br>- Không làm thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Quản lý sản phẩm" trên thanh menu quản trị. | |
| | 2. Truy vấn danh sách sản phẩm sắp xếp theo ngày tạo mới nhất (JOIN FETCH category) và danh sách danh mục đang hoạt động. |
| | 3. Hiển thị giao diện admin/product-list.html kèm ô tìm kiếm, bộ lọc danh mục và thanh phân trang. |
| 4. Nhập từ khóa (tên/mã/thương hiệu), chọn danh mục lọc hoặc chuyển trang. | |
| | 5. Truy vấn lại getProducts(keyword, categoryId, pageable) và cập nhật bảng sản phẩm. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Không có sản phẩm khớp tiêu chí lọc: hiển thị thông báo trống trên bảng dữ liệu. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1.1. Không có quyền ROLE_ADMIN hoặc hết phiên: Spring Security từ chối và chuyển về /login. | |

**Activity Diagram — UC-16:**
![Activity UC-16](../export/activity/uc-16-activity.png)

**Sequence Diagram — UC-16:**
![Sequence UC-16](../export/sequence/uc-16-sequence.png)

---

#### UC-17: Thêm mới sản phẩm

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-17` |
| **Tên Use Case** | Thêm mới sản phẩm |
| **Endpoint thực tế** | `GET/POST /admin/products/create` |
| **Mô tả sơ lược** | Quản trị viên thêm mới một sản phẩm mỹ phẩm vào kho (Mã SP, Tên, Thương hiệu, Danh mục, Giá bán > 0, Giảm giá, Tồn kho >= 0, Xuất xứ, Hình ảnh, Mô tả, Thành phần, HDSD, Trạng thái). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Hệ thống có ít nhất 1 danh mục đang hoạt động. |
| **Hậu điều kiện** | - Sản phẩm mới được lưu vào bảng products với UUID tự sinh.<br>- Chuyển hướng (PRG) về /admin/products kèm thông báo thành công. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Thêm mới sản phẩm" trên trang quản lý sản phẩm. | |
| | 2. Tải danh sách danh mục hoạt động và hiển thị admin/product-create.html. |
| 3. Nhập đầy đủ thông tin sản phẩm và nhấn "Lưu sản phẩm". | |
| | 4. Kiểm tra hợp lệ ProductCreateDTO (JSR-380), kiểm tra danh mục hợp lệ và đảm bảo Mã SP & Tên SP không trùng. |
| | 5. Lưu Product vào MariaDB. |
| | 6. Chuyển hướng /admin/products kèm thông báo "Thêm mới sản phẩm mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ": không lưu và quay về /admin/products. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Dữ liệu sai định dạng (Giá <= 0, Tồn kho < 0, Tên/Mã trống): nạp lại danh mục, giữ form và báo lỗi từng trường. | |
| 4.2.1. Trùng Mã SP, trùng Tên SP hoặc danh mục không hợp lệ: giữ form và báo lỗi nghiệp vụ. | |

**Activity Diagram — UC-17:**
![Activity UC-17](../export/activity/uc-17-activity.png)

**Sequence Diagram — UC-17:**
![Sequence UC-17](../export/sequence/uc-17-sequence.png)

---

#### UC-18: Cập nhật thông tin sản phẩm

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-18` |
| **Tên Use Case** | Cập nhật thông tin sản phẩm |
| **Endpoint thực tế** | `GET/POST /admin/products/edit/{id}` |
| **Mô tả sơ lược** | Quản trị viên cập nhật thông tin sản phẩm mỹ phẩm (Tên, Thương hiệu, Danh mục, Giá bán, Giảm giá, Tồn kho, Hình ảnh, Mô tả, Trạng thái; Mã sản phẩm cố định). Không làm thay đổi đơn giá đã lưu trong các đơn hàng lịch sử. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Sản phẩm cần sửa đang tồn tại trong hệ thống. |
| **Hậu điều kiện** | - Bản ghi Product được cập nhật trong bảng products.<br>- Đơn giá lịch sử trong order_items vẫn giữ nguyên. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Chỉnh sửa" tại một sản phẩm trên trang danh sách. | |
| | 2. Tải chi tiết sản phẩm theo ID, nạp danh mục hoạt động và hiển thị admin/product-edit.html (Mã SP chỉ đọc). |
| 3. Chỉnh sửa thông tin cần cập nhật và nhấn "Lưu thay đổi". | |
| | 4. Kiểm tra hợp lệ ProductUpdateDTO, danh mục hợp lệ và không trùng tên sản phẩm khác. |
| | 5. Lưu cập nhật vào MariaDB. |
| | 6. Chuyển hướng /admin/products kèm thông báo "Cập nhật sản phẩm mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ": không lưu thay đổi và quay về /admin/products. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Sản phẩm không tồn tại: redirect /admin/products kèm thông báo lỗi. | |
| 4.1.1. Dữ liệu không hợp lệ hoặc trùng tên SP khác: giữ form và báo lỗi. | |

**Activity Diagram — UC-18:**
![Activity UC-18](../export/activity/uc-18-activity.png)

**Sequence Diagram — UC-18:**
![Sequence UC-18](../export/sequence/uc-18-sequence.png)

---

#### UC-19: Xóa sản phẩm

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-19` |
| **Tên Use Case** | Xóa sản phẩm |
| **Endpoint thực tế** | `POST /admin/products/delete/{id}` |
| **Mô tả sơ lược** | Quản trị viên xóa một sản phẩm khỏi hệ thống. Hệ thống kiểm tra ràng buộc toàn vẹn tầng Service: nếu sản phẩm đã từng nằm trong bất kỳ đơn hàng nào (order_items) thì từ chối xóa để bảo toàn lịch sử giao dịch. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Sản phẩm cần xóa đang tồn tại. |
| **Hậu điều kiện** | - Sản phẩm chưa phát sinh đơn hàng bị xóa khỏi bảng products.<br>- Chuyển hướng (PRG) về /admin/products kèm thông báo kết quả. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Xóa" tại sản phẩm trên bảng quản lý. | |
| | 2. Hiển thị hộp thoại cảnh báo yêu cầu xác nhận xóa. |
| 3. Nhấn "Xác nhận xóa" (POST /admin/products/delete/{id}). | |
| | 4. Kiểm tra sản phẩm tồn tại và kiểm tra liên kết đơn hàng trong OrderItemRepository. |
| | 5. Xác nhận không có đơn hàng liên quan, thực hiện xóa sản phẩm khỏi MariaDB. |
| | 6. Chuyển hướng /admin/products kèm thông báo "Xóa sản phẩm mỹ phẩm thành công!". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ" trên hộp thoại: đóng hộp thoại, không xóa. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Sản phẩm không tồn tại: redirect kèm thông báo lỗi. | |
| 4.2.1. Sản phẩm đã nằm trong đơn hàng: từ chối xóa, giữ nguyên dữ liệu và khuyến nghị chuyển sang trạng thái ngừng bán. | |

**Activity Diagram — UC-19:**
![Activity UC-19](../export/activity/uc-19-activity.png)

**Sequence Diagram — UC-19:**
![Sequence UC-19](../export/sequence/uc-19-sequence.png)

---

### Phân hệ 5: Quản trị Đơn hàng, Người dùng & Thống kê

#### UC-20: Xem danh sách & lọc đơn hàng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-20` |
| **Tên Use Case** | Xem danh sách & lọc đơn hàng |
| **Endpoint thực tế** | `GET /admin/orders` |
| **Mô tả sơ lược** | Quản trị viên xem danh sách toàn bộ đơn hàng sắp xếp theo thời gian mới nhất, hỗ trợ tìm kiếm theo mã đơn/tên/SĐT, lọc theo trạng thái đơn hàng, khoảng ngày (fromDate–toDate) và phân trang (10/20/50). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Danh sách đơn hàng được hiển thị chính xác theo điều kiện lọc và phân trang.<br>- Không thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Quản lý đơn hàng" trên menu quản trị. | |
| | 2. Kiểm tra hợp lệ OrderFilterDTO (từ khóa, trạng thái, fromDate <= toDate) và truy vấn phân trang. |
| | 3. Hiển thị giao diện admin/order-list.html (Mã đơn, Khách hàng, SĐT, Ngày đặt, Tổng tiền, Thanh toán, Trạng thái). |
| 4. Nhập từ khóa, chọn trạng thái hoặc khoảng ngày và nhấn "Lọc" / chuyển trang. | |
| | 5. Truy vấn getOrders(filterDTO, pageable) và cập nhật bảng đơn hàng. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Không có đơn hàng khớp điều kiện: hiển thị bảng trống kèm thông báo không tìm thấy. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Khoảng ngày không hợp lệ (fromDate > toDate): hiển thị lỗi validation và trả danh sách rỗng. | |

**Activity Diagram — UC-20:**
![Activity UC-20](../export/activity/uc-20-activity.png)

**Sequence Diagram — UC-20:**
![Sequence UC-20](../export/sequence/uc-20-sequence.png)

---

#### UC-21: Xem chi tiết đơn hàng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-21` |
| **Tên Use Case** | Xem chi tiết đơn hàng |
| **Endpoint thực tế** | `GET /admin/orders/{id}` |
| **Mô tả sơ lược** | Quản trị viên xem chi tiết đầy đủ của một đơn hàng theo UUID: thông tin người nhận, phương thức & trạng thái thanh toán, trạng thái xử lý, danh sách các trạng thái kế tiếp hợp lệ và bảng chi tiết các mặt hàng (OrderItem). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Đơn hàng tồn tại trong CSDL. |
| **Hậu điều kiện** | - Hiển thị chính xác thông tin đơn hàng và danh sách OrderItem trên admin/order-detail.html.<br>- Không thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Xem chi tiết" tại một đơn hàng trên trang danh sách. | |
| | 2. Kiểm tra định dạng UUID của id và truy vấn chi tiết đơn hàng kèm items (JOIN FETCH items). |
| | 3. Lấy danh sách trạng thái cho phép chuyển tiếp (OrderStatus.getAllowedTransitions()) và hiển thị admin/order-detail.html. |
| 4. Kiểm tra thông tin người nhận, mặt hàng, tổng tiền để xử lý đơn. | |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1. Nhấn "Quay lại danh sách": chuyển về /admin/orders. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. ID trống, sai định dạng UUID hoặc đơn hàng không tồn tại: redirect /admin/orders kèm Flash thông báo lỗi. | |

**Activity Diagram — UC-21:**
![Activity UC-21](../export/activity/uc-21-activity.png)

**Sequence Diagram — UC-21:**
![Sequence UC-21](../export/sequence/uc-21-sequence.png)

---

#### UC-22: Cập nhật trạng thái đơn hàng & hoàn kho

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-22` |
| **Tên Use Case** | Cập nhật trạng thái đơn hàng & hoàn kho |
| **Endpoint thực tế** | `POST /admin/orders/{id}/status` |
| **Mô tả sơ lược** | Quản trị viên chuyển đổi trạng thái xử lý đơn hàng theo máy trạng thái hợp lệ (PENDING → PROCESSING → SHIPPED → DELIVERED, hoặc → CANCELLED). Nếu chuyển sang CANCELLED, hệ thống tự động hoàn trả tồn kho (stockQuantity) cho các sản phẩm trong đơn. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Đơn hàng chưa ở trạng thái kết thúc (DELIVERED / CANCELLED). |
| **Hậu điều kiện** | - Trạng thái đơn hàng được cập nhật vào MariaDB.<br>- Nếu chuyển sang CANCELLED: tồn kho các sản phẩm trong đơn được cộng hoàn lại chính xác trong transaction. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Trên trang chi tiết đơn hàng, chọn trạng thái kế tiếp hợp lệ và nhấn "Cập nhật trạng thái". | |
| | 2. Gửi POST /admin/orders/{id}/status với tham số status (OrderStatus). |
| | 3. Kiểm tra UUID hợp lệ, tải đơn hàng và đối chiếu quy tắc chuyển trạng thái (OrderStatus.getAllowedTransitions()). |
| | 4. Trong @Transactional: cập nhật status mới; nếu là DELIVERED với COD có thể chốt giao, nếu là CANCELLED tự động hoàn tồn kho cho từng OrderItem. |
| | 5. Chuyển hướng /admin/orders/{id} kèm thông báo "Trạng thái đơn hàng đã được cập nhật.". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 4.1. Chuyển sang trạng thái CANCELLED: hệ thống cộng lại item.quantity vào product.stockQuantity và giảm soldCount tương ứng. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1.1. Đơn hàng không tồn tại hoặc UUID sai: redirect /admin/orders kèm lỗi. | |
| 3.2.1. Bước chuyển trạng thái không hợp lệ (ví dụ: từ DELIVERED hoặc CANCELLED sang trạng thái khác): báo InvalidOrderStatusException. | |

**Activity Diagram — UC-22:**
![Activity UC-22](../export/activity/uc-22-activity.png)

**Sequence Diagram — UC-22:**
![Sequence UC-22](../export/sequence/uc-22-sequence.png)

---

#### UC-23: Xác nhận thu tiền đơn hàng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-23` |
| **Tên Use Case** | Xác nhận thu tiền đơn hàng |
| **Endpoint thực tế** | `POST /admin/orders/{id}/payment/confirm` |
| **Mô tả sơ lược** | Quản trị viên xác nhận đã nhận tiền thanh toán cho đơn hàng (tiền mặt COD hoặc đối soát chuyển khoản ngân hàng), chuyển trạng thái paymentStatus sang PAID. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Đơn hàng tồn tại, chưa bị hủy (CANCELLED) và chưa hoàn tiền (REFUNDED). |
| **Hậu điều kiện** | - Cột payment_status của đơn hàng được cập nhật thành PAID.<br>- Chuyển hướng /admin/orders/{id} kèm thông báo xác nhận thành công. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Xác nhận đã thu tiền" trên màn hình chi tiết đơn hàng. | |
| | 2. Gửi POST /admin/orders/{id}/payment/confirm. |
| | 3. Kiểm tra UUID, tải đơn hàng và xác minh đơn không ở trạng thái CANCELLED hoặc REFUNDED. |
| | 4. Cập nhật paymentStatus = "PAID" và lưu vào MariaDB. |
| | 5. Chuyển hướng /admin/orders/{id} kèm thông báo "Đã xác nhận thu tiền cho đơn hàng.". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 4.1. Đơn hàng đã ở trạng thái PAID trước đó: giữ nguyên trạng thái PAID (idempotent) và phản hồi thành công. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1.1. Đơn hàng không tồn tại: redirect /admin/orders kèm thông báo lỗi. | |
| 3.2.1. Đơn đã bị hủy hoặc đã hoàn tiền (REFUNDED): từ chối xác nhận và báo InvalidOrderStatusException. | |

**Activity Diagram — UC-23:**
![Activity UC-23](../export/activity/uc-23-activity.png)

**Sequence Diagram — UC-23:**
![Sequence UC-23](../export/sequence/uc-23-sequence.png)

---

#### UC-24: Xem danh sách & tìm kiếm người dùng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-24` |
| **Tên Use Case** | Xem danh sách & tìm kiếm người dùng |
| **Endpoint thực tế** | `GET /admin/users` |
| **Mô tả sơ lược** | Quản trị viên xem danh sách tài khoản người dùng (Mã người dùng, Họ tên, Email, SĐT, Địa chỉ, Vai trò, Trạng thái), hỗ trợ tìm kiếm theo từ khóa và phân trang (ẩn mật khẩu qua UserResponseDTO). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Hiển thị danh sách người dùng chính xác theo bộ lọc và phân trang (không lộ trường password).<br>- Không làm thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Quản lý người dùng" trên thanh menu quản trị. | |
| | 2. Kiểm tra hợp lệ UserSearchDTO (từ khóa <= 100 ký tự, size 1–100) và truy vấn phân trang. |
| | 3. Ánh xạ sang UserResponseDTO (không chứa mật khẩu) và hiển thị admin/user-list.html. |
| 4. Nhập từ khóa (mã, họ tên hoặc email) hoặc chuyển trang. | |
| | 5. Truy vấn lại danh sách khớp điều kiện và cập nhật bảng người dùng. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| | 5.1. Không có người dùng phù hợp: hiển thị thông báo trống trên bảng dữ liệu. |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Bộ lọc vượt giới hạn (keyword > 100 ký tự hoặc size ngoài 1–100): báo lỗi và nạp lại danh sách mặc định. | |

**Activity Diagram — UC-24:**
![Activity UC-24](../export/activity/uc-24-activity.png)

**Sequence Diagram — UC-24:**
![Sequence UC-24](../export/sequence/uc-24-sequence.png)

---

#### UC-25: Cập nhật hồ sơ & khóa/mở khóa người dùng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-25` |
| **Tên Use Case** | Cập nhật hồ sơ & khóa/mở khóa người dùng |
| **Endpoint thực tế** | `GET/POST /admin/users/{id}/edit` |
| **Mô tả sơ lược** | Quản trị viên chỉnh sửa hồ sơ người dùng (Họ tên, SĐT, Địa chỉ) hoặc khóa/mở khóa trạng thái hoạt động (active). Hệ thống áp dụng khóa bi quan (Pessimistic Lock) để chặn tự khóa chính mình và chặn khóa Admin hoạt động cuối cùng. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Tài khoản cần cập nhật đang tồn tại. |
| **Hậu điều kiện** | - Hồ sơ và trạng thái hoạt động của tài khoản được cập nhật (giữ nguyên role và password).<br>- Nếu tài khoản bị khóa, ActiveAccountFilter sẽ lập tức vô hiệu hóa phiên của tài khoản đó ở request kế tiếp. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Chỉnh sửa" tại một tài khoản trên trang danh sách người dùng. | |
| | 2. Tải thông tin UserUpdateDTO và hiển thị admin/user-edit.html. |
| 3. Chỉnh sửa Họ tên, SĐT, Địa chỉ hoặc trạng thái Hoạt động/Khóa và nhấn "Lưu lại". | |
| | 4. Kiểm tra hợp lệ UserUpdateDTO (JSR-380), khóa dòng các Admin đang hoạt động (lockActiveAdmins) và kiểm tra quy tắc an toàn (chặn tự khóa, chặn khóa Admin cuối cùng, chặn trùng email). |
| | 5. Cập nhật thông tin User xuống MariaDB. |
| | 6. Chuyển hướng /admin/users kèm thông báo "Đã cập nhật người dùng.". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ": không lưu thay đổi và quay lại /admin/users. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 2.1.1. Người dùng không tồn tại: redirect /admin/users kèm thông báo lỗi. | |
| 4.1.1. Dữ liệu sai định dạng: giữ form và báo lỗi từng trường. | |
| 4.2.1. Admin tự khóa chính mình hoặc khóa Admin hoạt động cuối cùng: từ chối cập nhật và hiển thị cảnh báo. | |

**Activity Diagram — UC-25:**
![Activity UC-25](../export/activity/uc-25-activity.png)

**Sequence Diagram — UC-25:**
![Sequence UC-25](../export/sequence/uc-25-sequence.png)

---

#### UC-26: Xóa người dùng

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-26` |
| **Tên Use Case** | Xóa người dùng |
| **Endpoint thực tế** | `POST /admin/users/{id}/delete` |
| **Mô tả sơ lược** | Quản trị viên xóa một tài khoản người dùng khỏi hệ thống. Hệ thống bảo vệ toàn vẹn ở tầng Service (Java): cấm tự xóa chính mình, cấm xóa Admin cuối cùng và cấm xóa người dùng đã phát sinh đơn hàng (orders). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02).<br>- Tài khoản cần xóa đang tồn tại. |
| **Hậu điều kiện** | - Tài khoản chưa có đơn hàng và hợp lệ bị xóa khỏi bảng users.<br>- Chuyển hướng /admin/users (giữ bộ lọc keyword/page/size) kèm thông báo kết quả. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Nhấn nút "Xóa" tại một tài khoản trên danh sách người dùng. | |
| | 2. Hiển thị Modal cảnh báo xác nhận xóa tài khoản. |
| 3. Nhấn "Xác nhận xóa" (POST /admin/users/{id}/delete). | |
| | 4. Kiểm tra UserDeleteDTO, khóa bi quan Admin, xác minh không tự xóa, không xóa Admin cuối và kiểm tra OrderRepository.existsByUserId(id). |
| | 5. Xác nhận chưa có đơn hàng liên quan, xóa User khỏi MariaDB. |
| | 6. Chuyển hướng /admin/users (giữ nguyên bộ lọc) kèm thông báo "Đã xóa người dùng.". |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 3.1. Nhấn "Hủy bỏ" hoặc đóng Modal: không gửi yêu cầu xóa. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Không tồn tại / Tự xóa chính mình / Xóa Admin cuối cùng: từ chối và báo lỗi. | |
| 4.2.1. Người dùng đã có lịch sử đơn hàng: từ chối xóa, giữ nguyên dữ liệu và khuyến nghị Khóa tài khoản. | |

**Activity Diagram — UC-26:**
![Activity UC-26](../export/activity/uc-26-activity.png)

**Sequence Diagram — UC-26:**
![Sequence UC-26](../export/sequence/uc-26-sequence.png)

---

#### UC-27: Xem bảng điều khiển tổng quan (Dashboard)

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-27` |
| **Tên Use Case** | Xem bảng điều khiển tổng quan (Dashboard) |
| **Endpoint thực tế** | `GET /admin` |
| **Mô tả sơ lược** | Quản trị viên truy cập trang tổng quan quản trị để nắm bắt nhanh các chỉ số vận hành theo thời gian thực: doanh thu, số lượng đơn hàng theo trạng thái, danh sách sản phẩm bán chạy, đơn hàng gần đây và cảnh báo sản phẩm sắp hết hàng (low-stock). |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Hiển thị đầy đủ số liệu KPI, biểu đồ và cảnh báo tồn kho trên admin/dashboard.html.<br>- Không làm thay đổi dữ liệu CSDL. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Đăng nhập thành công với quyền ADMIN hoặc chọn mục "Tổng quan (Dashboard)" trên sidebar. | |
| | 2. AdminDashboardController gọi AdminDashboardServiceImpl.getDashboardSummary(). |
| | 3. Tổng hợp số liệu doanh thu, đếm đơn theo trạng thái, sản phẩm bán chạy và sản phẩm tồn kho thấp từ OrderRepository, OrderItemRepository, ProductRepository. |
| | 4. Đóng gói AdminDashboardDTO và hiển thị giao diện admin/dashboard.html. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1. Nhấn vào thẻ KPI hoặc nút điều hướng nhanh để chuyển tới trang Quản lý đơn hàng / Sản phẩm / Thống kê. | |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1.1.1. Chưa đăng nhập hoặc không phải ROLE_ADMIN: Spring Security chặn và chuyển về /login. | |
| | 3.1.1. Chưa có đơn hàng phát sinh trong kỳ: hiển thị các chỉ số bằng 0 và trạng thái trống thân thiện. |

**Activity Diagram — UC-27:**
![Activity UC-27](../export/activity/uc-27-activity.png)

**Sequence Diagram — UC-27:**
![Sequence UC-27](../export/sequence/uc-27-sequence.png)

---

#### UC-28: Xem thống kê doanh thu & xuất báo cáo Excel

| Thành phần | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-28` |
| **Tên Use Case** | Xem thống kê doanh thu & xuất báo cáo Excel |
| **Endpoint thực tế** | `GET /admin/order-statistics, GET /admin/order-statistics/export` |
| **Mô tả sơ lược** | Quản trị viên xem báo cáo thống kê sản phẩm & doanh thu theo khoảng thời gian (Hôm nay, Tuần này, Tháng này, hoặc Khoảng ngày tùy chỉnh fromDate–toDate), chọn giới hạn Top sản phẩm (1–100) và xuất file báo cáo Excel (.xlsx) bằng Apache POI. |
| **Actor chính** | Quản trị viên |
| **Actor phụ** | Không |
| **Tiền điều kiện** | - Quản trị viên đã đăng nhập với quyền ROLE_ADMIN (<<include>> UC-02). |
| **Hậu điều kiện** | - Hiển thị bảng thống kê sản phẩm bán chạy, số đơn, doanh thu và % xu hướng trên admin/order-statistics.html.<br>- Nếu xuất báo cáo: trình duyệt tải về file thong-ke-don-hang.xlsx hợp lệ. |

**Luồng sự kiện chính (Main Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 1. Chọn mục "Thống kê đơn hàng" trên thanh menu quản trị. | |
| | 2. Xác định khoảng ngày mặc định (period = month, limit = 5) và gọi orderService.getOrderAnalytics(from, to, limit). |
| | 3. Hiển thị giao diện admin/order-statistics.html với bảng sản phẩm, số lượng đặt, số đơn, doanh thu và % xu hướng. |
| 4. Chọn bộ lọc thời gian (today/week/month/custom + fromDate/toDate) hoặc giới hạn Top (limit) và nhấn "Lọc". | |
| | 5. Truy vấn lại số liệu thống kê cho khoảng ngày mới và cập nhật giao diện. |

**Luồng sự kiện thay thế (Alternate Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 5.1. Nhấn nút "Xuất Excel" (GET /admin/order-statistics/export). | |
| | 5.2. Dùng Apache POI (XSSFWorkbook) sinh bảng tính 7 cột chuẩn định dạng và trả về file thong-ke-don-hang.xlsx (Content-Disposition: attachment). |

**Luồng sự kiện ngoại lệ (Exception Flow):**

| Actor | Hệ thống |
| :--- | :--- |
| 4.1.1. Chọn period = custom nhưng thiếu ngày hoặc fromDate > toDate: báo lỗi "Khoảng ngày tùy chỉnh không hợp lệ.". | |
| | 5.2.1. Lỗi IO khi ghi luồng xuất Excel: ném IllegalStateException "Không thể tạo báo cáo Excel.". |

**Activity Diagram — UC-28:**
![Activity UC-28](../export/activity/uc-28-activity.png)

**Sequence Diagram — UC-28:**
![Sequence UC-28](../export/sequence/uc-28-sequence.png)

---

## 3. Biểu đồ Lớp Miền (Domain Model Class Diagram)

![Domain Class Diagram](../export/02-domain-class-diagram.png)

Chi tiết xem tại [domain-class-diagram.md](../architecture/domain-class-diagram.md).

## 4. Biểu đồ Thực thể - Kết hợp (Database ERD — MariaDB)

![Database ERD](../export/03-database-erd.png)

Chi tiết xem tại [erd.md](../architecture/erd.md).
