# Biểu đồ Thực thể - Kết hợp (Database ERD — MariaDB)

Biểu đồ ERD cơ sở dữ liệu **MariaDB** (`db_pinkycloud`) đối chiếu 1-1 với [schema.sql](file:///D:/IUH/27_LapTrinh_WWW/01_BaiTapLon/PinkyCloud/src/main/resources/database/schema.sql) cho phạm vi nghiệp vụ E-commerce cốt lõi (7 bảng thực thể).

> **Quy tắc kiến trúc DB:** Áp dụng **Dual-Key Strategy** (Surrogate Key `UUID VARCHAR(36)` + Business Key `UNIQUE`) và **Logical Reference (`ConstraintMode.NO_CONSTRAINT`)** — kiểm tra toàn vẹn tham chiếu hoàn toàn bằng Java ở tầng Service (chặn xóa Category còn Product, chặn xóa Product đã nằm trong OrderItem, chặn xóa User đã có Order).

> **Hình ảnh xuất độ phân giải cao (dán trực tiếp vào Word/PDF):**
> ![Database ERD](../export/03-database-erd.png)

---

## 1. Biểu đồ Mermaid ERD

```mermaid
erDiagram
    users {
        VARCHAR_36 id PK
        VARCHAR_20 user_code UK
        VARCHAR_100 email UK
        VARCHAR_255 password
        VARCHAR_100 full_name
        VARCHAR_20 phone
        VARCHAR_255 address
        VARCHAR_30 role
        BOOLEAN active
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    categories {
        VARCHAR_36 id PK
        VARCHAR_20 category_code UK
        VARCHAR_150 name
        VARCHAR_500 description
        BOOLEAN active
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    products {
        VARCHAR_36 id PK
        VARCHAR_30 product_code UK
        VARCHAR_36 category_id FK
        VARCHAR_255 name
        VARCHAR_100 brand
        DECIMAL_18_2 price
        INT discount
        VARCHAR_255 image_url
        INT stock_quantity
        VARCHAR_10 currency
        VARCHAR_100 origin
        LONGTEXT description
        LONGTEXT ingredients
        LONGTEXT usage_instructions
        VARCHAR_50 barcode
        BOOLEAN is_active
        BOOLEAN is_deleted
        BOOLEAN is_hot
        BOOLEAN is_new
        DOUBLE rating
        INT review_count
        INT sold_count
        DATETIME created_at
        DATETIME updated_at
    }

    orders {
        VARCHAR_36 id PK
        VARCHAR_20 order_code UK
        VARCHAR_36 user_id FK
        BIGINT voucher_id FK
        VARCHAR_150 customer_name
        VARCHAR_20 customer_phone
        VARCHAR_255 shipping_address
        VARCHAR_500 note
        DECIMAL_12_2 total_amount
        VARCHAR_50 payment_method
        VARCHAR_30 payment_status
        VARCHAR_30 status
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    order_items {
        VARCHAR_36 id PK
        VARCHAR_36 order_id FK
        VARCHAR_36 product_id FK
        VARCHAR_150 product_name
        VARCHAR_20 product_code
        DECIMAL_12_2 unit_price
        INT quantity
        DECIMAL_12_2 subtotal
    }

    vouchers {
        BIGINT id PK
        VARCHAR_50 code UK
        VARCHAR_255 title
        VARCHAR_255 detail
        VARCHAR_30 status
        VARCHAR_255 accent
        INT discount_percent
        DECIMAL_18_2 discount_amount
        DECIMAL_18_2 min_order_amount
        INT usage_limit
        INT used_count
        VARCHAR_50 target_audience
        VARCHAR_100 badge_text
        INT priority
        BOOLEAN active
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    news_articles {
        BIGINT id PK
        VARCHAR_150 slug UK
        VARCHAR_255 title
        VARCHAR_1000 excerpt
        LONGTEXT content
        VARCHAR_30 published_date
        VARCHAR_100 category
        VARCHAR_100 author
        VARCHAR_36 author_id FK
        VARCHAR_100 author_role
        VARCHAR_30 read_time
        VARCHAR_255 image_url
        VARCHAR_255 linked_product_ids
        VARCHAR_255 tags
        BIGINT views_count
        BOOLEAN is_featured
        BOOLEAN active
        BOOLEAN is_deleted
        DATETIME created_at
        DATETIME updated_at
    }

    categories ||--o{ products : "category_id (logical)"
    users |o--o{ orders : "user_id (logical)"
    vouchers |o--o{ orders : "voucher_id (logical)"
    users |o--o{ news_articles : "author_id (logical)"
    orders ||--|{ order_items : "order_id (logical)"
    products |o--o{ order_items : "product_id (logical)"
    news_articles }o..o{ products : "linked_product_ids (CSV logical)"
```
