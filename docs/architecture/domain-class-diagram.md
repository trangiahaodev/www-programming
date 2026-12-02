# Domain Model Class Diagram (Đồng bộ 1-1 với Mã nguồn E-Commerce)

Biểu đồ lớp mức Lĩnh vực (Domain Model Class Diagram) của hệ thống thương mại điện tử **PinkyCloud** trên nhánh `release/beta-0.1`, đối chiếu 1-1 với các lớp `@Entity` / `enum` trong `src/main/java/iuh/wwwprogramming/entity/` (đã loại bỏ `Office` và các thực thể không tồn tại như `Payment`, `Review`, `OrderDetail`).

> **Hình ảnh xuất độ phân giải cao (dán trực tiếp vào Word/PDF):**
> ![Domain Class Diagram](../export/02-domain-class-diagram.png)

---

## 1. Biểu đồ Mermaid Class Diagram

```mermaid
classDiagram
    class User {
        +String id
        +String userCode
        +String email
        +String password
        +String fullName
        +String phone
        +String address
        +String role
        +Boolean active
        +Boolean isDeleted
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class Category {
        +String id
        +String categoryCode
        +String name
        +String description
        +Boolean active
        +Boolean isDeleted
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class Product {
        +String id
        +String productCode
        +String name
        +String brand
        +BigDecimal price
        +Integer discount
        +String image
        +Integer stockQuantity
        +String currency
        +String origin
        +String description
        +String ingredients
        +String usageInstructions
        +String barcode
        +Boolean active
        +Boolean isDeleted
        +Boolean isHot
        +Boolean isNew
        +Double rating
        +Integer reviewCount
        +Integer soldCount
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class Order {
        +String id
        +String orderCode
        +String customerName
        +String customerPhone
        +String shippingAddress
        +String note
        +BigDecimal totalAmount
        +String paymentMethod
        +String paymentStatus
        +OrderStatus status
        +Boolean isDeleted
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class OrderItem {
        +String id
        +String productId
        +String productName
        +String productCode
        +BigDecimal unitPrice
        +Integer quantity
        +BigDecimal subtotal
    }

    class OrderStatus {
        <<enumeration>>
        PENDING
        PROCESSING
        SHIPPED
        DELIVERED
        CANCELLED
        +String displayName
        +getAllowedTransitions() List~OrderStatus~
    }

    class Voucher {
        +Long id
        +String code
        +String title
        +String detail
        +String status
        +String accent
        +Integer discountPercent
        +BigDecimal discountAmount
        +BigDecimal minOrderAmount
        +Integer usageLimit
        +Integer usedCount
        +String targetAudience
        +String badgeText
        +Integer priority
        +Boolean active
        +Boolean isDeleted
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class NewsArticle {
        +Long id
        +String slug
        +String title
        +String excerpt
        +String content
        +String publishedDate
        +String category
        +String author
        +String authorRole
        +String readTime
        +String image
        +String linkedProductIds
        +String tags
        +Long viewsCount
        +Boolean isFeatured
        +Boolean active
        +Boolean isDeleted
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class CartDTO {
        <<Session DTO>>
        +Map~String,CartItemDTO~ items
        +int totalQuantity
        +BigDecimal totalAmount
    }

    class CartItemDTO {
        <<Session DTO>>
        +String productId
        +String productName
        +String imageUrl
        +BigDecimal unitPrice
        +int quantity
        +int maxStock
        +BigDecimal subtotal
    }

    Category "1" o-- "0..*" Product : phân loại
    User "0..1" <-- "0..*" Order : đặt bởi (user_id)
    Voucher "0..1" <-- "0..*" Order : áp dụng mã (voucher_id)
    User "0..1" <-- "0..*" NewsArticle : viết bởi (author_id)
    Order "1" *-- "1..*" OrderItem : gồm chi tiết
    OrderItem "0..*" --> "0..1" Product : lưu snapshot từ
    Order "0..*" --> "1" OrderStatus : có trạng thái
    NewsArticle "0..*" ..> "0..*" Product : gợi ý (linkedProductIds)
    CartDTO "1" *-- "0..*" CartItemDTO : chứa tạm (Session)
    CartItemDTO "0..*" ..> "1" Product : tham chiếu productId
```

---

## 2. Chi tiết 8 Thực thể Miền & 2 Đối tượng Phiên (Session DTO)

1. **`User` (`users`)**: Quản lý tài khoản Khách hàng (`ROLE_CUSTOMER`) và Quản trị viên (`ROLE_ADMIN`). Áp dụng chiến lược khóa kép: Surrogate Key `id` (UUID 36 ký tự) + Business Key `userCode` (`AD26...`, `KH26...`).
2. **`Category` (`categories`)**: Nhóm danh mục mỹ phẩm với mã nghiệp vụ `categoryCode`. Bảo vệ toàn vẹn tầng Service: cấm xóa nếu còn sản phẩm trực thuộc (`0..* Product`).
3. **`Product` (`products`)**: Thông tin sản phẩm mỹ phẩm (giá, chiết khấu %, tồn kho `stockQuantity`, `soldCount`, thành phần, hướng dẫn sử dụng, đánh giá). Quan hệ Aggregation (`1 : 0..*`) với `Category`.
4. **`Order` (`orders`)**: Lưu thông tin đơn hàng, thông tin người nhận độc lập, phương thức thanh toán (`COD` / `BANKING`), trạng thái thanh toán (`UNPAID` / `PAID` / `REFUNDED`) và trạng thái xử lý (`OrderStatus`).
5. **`OrderItem` (`order_items`)**: Quan hệ Composition (`1 : 1..*`) với `Order`. Đóng băng giá lịch sử (`unitPrice`, `productName`, `productCode`, `subtotal`) tại thời điểm đặt hàng để không bị ảnh hưởng khi giá sản phẩm thay đổi về sau.
6. **`OrderStatus` (`<<enumeration>>`)**: Chu trình trạng thái đơn hàng `PENDING → PROCESSING → SHIPPED → DELIVERED` (hoặc `CANCELLED` kèm hoàn tồn kho).
7. **`Voucher` (`vouchers`)**: Mã ưu đãi khuyến mãi hỗ trợ chiết khấu theo % hoặc số tiền cố định, giới hạn đơn tối thiểu (`minOrderAmount`) và đối tượng áp dụng (`ALL`, `NEW_CUSTOMER`, `WEEKEND_ONLY`, `VIP_ONLY`).
8. **`NewsArticle` (`news_articles`)**: Bài viết tin tức làm đẹp & cẩm nang chăm sóc da, hỗ trợ tìm kiếm theo chủ đề/từ khóa và gợi ý sản phẩm qua `linkedProductIds`.
9. **`CartDTO` & `CartItemDTO` (`<<Session DTO>>`)**: Lưu trữ giỏ hàng tạm thời trong `HttpSession` (không ghi xuống CSDL trước khi đặt hàng), tự động tính lại `totalQuantity` và `totalAmount`.
