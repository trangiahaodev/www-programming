package iuh.wwwprogramming.dto;

import iuh.wwwprogramming.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDTO {

    private LocalDate periodFromDate;
    private LocalDate periodToDate;

    // Tầng 1 - Chỉ số điều hành có ngữ cảnh (4 KPI Cards)
    private BigDecimal revenue30Days;
    private BigDecimal previousRevenue30Days;
    private double revenueTrendPercent;
    private boolean revenueTrendUp;
    private boolean hasPreviousRevenue;
    private long nonCancelledOrderCount;
    private long paidOrderCount;
    private double paidRatePercent;

    private long pendingOrderCount;
    private BigDecimal pendingOrderAmount;
    private long unpaidOnlineOrderCount;

    private long outOfStockCount;
    private long lowStockCount;
    private long totalStockAlertCount;

    private long totalOrders30Days;
    private long deliveredOrderCount;
    private long cancelledOrderCount;
    private double deliveredRatePercent;
    private double cancellationRatePercent;
    private boolean highCancellationWarning;

    // Tầng 2 - Hàng đợi hành động ưu tiên
    private List<PriorityOrderItem> priorityOrders;
    private List<LowStockProductItem> lowStockProducts;

    // Tầng 3 - Phân tích hỗ trợ ra quyết định
    private List<PipelineStatusItem> orderPipeline;
    private List<CategoryRevenueItem> topCategoryRevenues;
    private List<DashboardInsightItem> quickInsights;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriorityOrderItem {
        private String id;
        private String orderCode;
        private String customerName;
        private String customerPhone;
        private LocalDateTime createdAt;
        private String waitTimeLabel;
        private OrderStatus status;
        private String statusDisplay;
        private String statusCssClass;
        private String paymentStatusLabel;
        private String paymentBadgeCssClass;
        private BigDecimal totalAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LowStockProductItem {
        private String id;
        private String productCode;
        private String name;
        private int stockQuantity;
        private int soldCount;
        private boolean outOfStock;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PipelineStatusItem {
        private OrderStatus status;
        private String statusCode;
        private String displayName;
        private long count;
        private double percentage;
        private String barCssClass;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryRevenueItem {
        private String categoryName;
        private BigDecimal revenue;
        private double sharePercent;
        private long soldQuantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardInsightItem {
        private String title;
        private String description;
        private String severity; // info, warning, success
    }
}
