package iuh.wwwprogramming.service.impl;

import iuh.wwwprogramming.dto.AdminDashboardDTO;
import iuh.wwwprogramming.dto.AdminDashboardDTO.CategoryRevenueItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.DashboardInsightItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.LowStockProductItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.PipelineStatusItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.PriorityOrderItem;
import iuh.wwwprogramming.entity.Order;
import iuh.wwwprogramming.entity.OrderStatus;
import iuh.wwwprogramming.entity.Product;
import iuh.wwwprogramming.repository.OrderItemRepository;
import iuh.wwwprogramming.repository.OrderRepository;
import iuh.wwwprogramming.repository.ProductRepository;
import iuh.wwwprogramming.repository.UserActivityLogRepository;
import iuh.wwwprogramming.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int PERIOD_DAYS = 30;
    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int PRIORITY_LIST_LIMIT = 6;
    private static final int TOP_CATEGORY_LIMIT = 5;
    private static final double HIGH_CANCELLATION_THRESHOLD = 15.0;

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserActivityLogRepository userActivityLogRepository;

    @Override
    public AdminDashboardDTO getDashboardSummary() {
        return getDashboardSummary(LocalDate.now());
    }

    AdminDashboardDTO getDashboardSummary(LocalDate today) {
        LocalDate referenceDate = today != null ? today : LocalDate.now();
        LocalDate fromDate = referenceDate.minusDays(PERIOD_DAYS - 1L);
        LocalDateTime periodStart = fromDate.atStartOfDay();
        LocalDateTime periodEnd = referenceDate.plusDays(1).atStartOfDay();
        LocalDateTime previousPeriodStart = periodStart.minusDays(PERIOD_DAYS);
        LocalDateTime now = LocalDateTime.now();

        // 1. Doanh thu & tỷ lệ thanh toán trong kỳ 30 ngày
        BigDecimal currentRevenue = safeAmount(
                orderRepository.sumRevenueBetween(periodStart, periodEnd, OrderStatus.CANCELLED));
        BigDecimal previousRevenue = safeAmount(
                orderRepository.sumRevenueBetween(previousPeriodStart, periodStart, OrderStatus.CANCELLED));

        boolean hasPreviousRevenue = previousRevenue.compareTo(BigDecimal.ZERO) > 0;
        double revenueTrendPercent = calculateRevenueTrendPercent(currentRevenue, previousRevenue);
        boolean revenueTrendUp = currentRevenue.compareTo(previousRevenue) >= 0;

        long nonCancelledOrderCount = orderRepository.countNonCancelledOrdersBetween(
                periodStart, periodEnd, OrderStatus.CANCELLED);
        long paidOrderCount = orderRepository.countOrdersBetweenByStatusNotAndPaymentStatus(
                periodStart, periodEnd, OrderStatus.CANCELLED, "PAID");
        double paidRatePercent = calculatePercent(paidOrderCount, nonCancelledOrderCount);

        // 2. Đơn hàng cần xử lý ngay (toàn hàng đợi hiện tại)
        Object[] pendingSummary = firstRow(orderRepository.summarizeOrdersByStatus(OrderStatus.PENDING));
        long pendingOrderCount = toLong(pendingSummary != null ? pendingSummary[0] : 0L);
        BigDecimal pendingOrderAmount = toBigDecimal(pendingSummary != null ? pendingSummary[1] : BigDecimal.ZERO);
        long unpaidOnlineOrderCount = orderRepository.countUnpaidOnlineOrders(OrderStatus.CANCELLED);

        // 3. Cảnh báo tồn kho sản phẩm đang kinh doanh
        Object[] stockSummary = firstRow(productRepository.summarizeLowStockCounts(LOW_STOCK_THRESHOLD));
        long outOfStockCount = toLong(stockSummary != null ? stockSummary[0] : 0L);
        long lowStockCount = toLong(stockSummary != null ? stockSummary[1] : 0L);
        long totalStockAlertCount = outOfStockCount + lowStockCount;

        // 4. Phân bổ trạng thái & sức khỏe đơn hàng trong 30 ngày
        Map<OrderStatus, Long> statusCountMap = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            statusCountMap.put(status, 0L);
        }
        List<Object[]> groupedStatusRows = orderRepository.countOrdersGroupedByStatusBetween(periodStart, periodEnd);
        if (groupedStatusRows != null) {
            for (Object[] row : groupedStatusRows) {
                if (row != null && row.length >= 2 && row[0] instanceof OrderStatus status) {
                    statusCountMap.put(status, toLong(row[1]));
                }
            }
        }

        long totalOrders30Days = statusCountMap.values().stream().mapToLong(Long::longValue).sum();
        long deliveredOrderCount = statusCountMap.getOrDefault(OrderStatus.DELIVERED, 0L);
        long cancelledOrderCount = statusCountMap.getOrDefault(OrderStatus.CANCELLED, 0L);
        double deliveredRatePercent = calculatePercent(deliveredOrderCount, totalOrders30Days);
        double cancellationRatePercent = calculatePercent(cancelledOrderCount, totalOrders30Days);
        boolean highCancellationWarning = totalOrders30Days > 0
                && cancellationRatePercent >= HIGH_CANCELLATION_THRESHOLD;

        // 5. Tầng 2 - Hàng đợi ưu tiên
        List<PriorityOrderItem> priorityOrders = mapPriorityOrders(
                orderRepository.findPriorityOrders(PageRequest.of(0, PRIORITY_LIST_LIMIT)),
                now
        );

        List<LowStockProductItem> lowStockProducts = mapLowStockProducts(
                productRepository.findPriorityLowStockProducts(
                        LOW_STOCK_THRESHOLD,
                        PageRequest.of(0, PRIORITY_LIST_LIMIT)
                )
        );

        // 6. Tầng 3 - Nút thắt quy trình & Doanh thu theo danh mục
        List<PipelineStatusItem> orderPipeline = buildOrderPipeline(statusCountMap, totalOrders30Days);
        List<CategoryRevenueItem> topCategoryRevenues = buildCategoryRevenues(
                orderItemRepository.findCategoryRevenueBetween(
                        periodStart,
                        periodEnd,
                        OrderStatus.CANCELLED,
                        PageRequest.of(0, TOP_CATEGORY_LIMIT)
                )
        );

        // 7. Nhận định nhanh từ dữ liệu thực tế
        List<DashboardInsightItem> quickInsights = buildQuickInsights(
                periodStart,
                periodEnd,
                pendingOrderCount,
                unpaidOnlineOrderCount,
                outOfStockCount,
                highCancellationWarning,
                cancellationRatePercent,
                lowStockProducts
        );

        return AdminDashboardDTO.builder()
                .periodFromDate(fromDate)
                .periodToDate(referenceDate)
                .revenue30Days(currentRevenue)
                .previousRevenue30Days(previousRevenue)
                .revenueTrendPercent(revenueTrendPercent)
                .revenueTrendUp(revenueTrendUp)
                .hasPreviousRevenue(hasPreviousRevenue)
                .nonCancelledOrderCount(nonCancelledOrderCount)
                .paidOrderCount(paidOrderCount)
                .paidRatePercent(paidRatePercent)
                .pendingOrderCount(pendingOrderCount)
                .pendingOrderAmount(pendingOrderAmount)
                .unpaidOnlineOrderCount(unpaidOnlineOrderCount)
                .outOfStockCount(outOfStockCount)
                .lowStockCount(lowStockCount)
                .totalStockAlertCount(totalStockAlertCount)
                .totalOrders30Days(totalOrders30Days)
                .deliveredOrderCount(deliveredOrderCount)
                .cancelledOrderCount(cancelledOrderCount)
                .deliveredRatePercent(deliveredRatePercent)
                .cancellationRatePercent(cancellationRatePercent)
                .highCancellationWarning(highCancellationWarning)
                .priorityOrders(priorityOrders)
                .lowStockProducts(lowStockProducts)
                .orderPipeline(orderPipeline)
                .topCategoryRevenues(topCategoryRevenues)
                .quickInsights(quickInsights)
                .build();
    }

    private List<PriorityOrderItem> mapPriorityOrders(List<Order> orders, LocalDateTime now) {
        if (orders == null || orders.isEmpty()) {
            return List.of();
        }
        return orders.stream()
                .map(order -> {
                    OrderStatus status = order.getStatus();
                    boolean isPaid = "PAID".equalsIgnoreCase(order.getPaymentStatus());
                    boolean isOnlineMethod = order.getPaymentMethod() != null
                            && ("BANKING".equalsIgnoreCase(order.getPaymentMethod())
                            || "VNPAY".equalsIgnoreCase(order.getPaymentMethod()));

                    String paymentStatusLabel;
                    String paymentBadgeCss;
                    if (isPaid) {
                        paymentStatusLabel = "Đã thanh toán";
                        paymentBadgeCss = "status-delivered";
                    } else if ("REFUNDED".equalsIgnoreCase(order.getPaymentStatus())) {
                        paymentStatusLabel = "Đã hoàn tiền";
                        paymentBadgeCss = "status-inactive";
                    } else if (isOnlineMethod) {
                        paymentStatusLabel = "Chờ đối soát chuyển khoản";
                        paymentBadgeCss = "status-pending";
                    } else {
                        paymentStatusLabel = "Chờ thanh toán";
                        paymentBadgeCss = "status-pending";
                    }

                    return PriorityOrderItem.builder()
                            .id(order.getId())
                            .orderCode(order.getOrderCode())
                            .customerName(order.getCustomerName())
                            .customerPhone(order.getCustomerPhone())
                            .createdAt(order.getCreatedAt())
                            .waitTimeLabel(formatWaitTime(order.getCreatedAt(), now))
                            .status(status)
                            .statusDisplay(status != null ? status.getDisplayName() : "Không xác định")
                            .statusCssClass(resolveOrderStatusCss(status))
                            .paymentStatusLabel(paymentStatusLabel)
                            .paymentBadgeCssClass(paymentBadgeCss)
                            .totalAmount(safeAmount(order.getTotalAmount()))
                            .build();
                })
                .toList();
    }

    private List<LowStockProductItem> mapLowStockProducts(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return List.of();
        }
        return products.stream()
                .map(product -> {
                    int stock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
                    int sold = product.getSoldCount() != null ? product.getSoldCount() : 0;
                    return LowStockProductItem.builder()
                            .id(product.getId())
                            .productCode(product.getProductCode())
                            .name(product.getName())
                            .stockQuantity(stock)
                            .soldCount(sold)
                            .outOfStock(stock <= 0)
                            .build();
                })
                .toList();
    }

    private List<PipelineStatusItem> buildOrderPipeline(Map<OrderStatus, Long> statusCountMap, long totalOrders) {
        List<PipelineStatusItem> items = new ArrayList<>();
        for (OrderStatus status : OrderStatus.values()) {
            long count = statusCountMap.getOrDefault(status, 0L);
            items.add(PipelineStatusItem.builder()
                    .status(status)
                    .statusCode(status.name())
                    .displayName(status.getDisplayName())
                    .count(count)
                    .percentage(calculatePercent(count, totalOrders))
                    .barCssClass(resolvePipelineBarCss(status))
                    .build());
        }
        return items;
    }

    private List<CategoryRevenueItem> buildCategoryRevenues(List<Object[]> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<CategoryRevenueItem> rawItems = new ArrayList<>();
        BigDecimal totalTopRevenue = BigDecimal.ZERO;
        for (Object[] row : rows) {
            if (row == null || row.length < 3) {
                continue;
            }
            String categoryName = row[0] != null ? String.valueOf(row[0]) : "Chưa phân loại";
            BigDecimal revenue = toBigDecimal(row[1]);
            long soldQty = toLong(row[2]);
            totalTopRevenue = totalTopRevenue.add(revenue);
            rawItems.add(CategoryRevenueItem.builder()
                    .categoryName(categoryName)
                    .revenue(revenue)
                    .soldQuantity(soldQty)
                    .sharePercent(0.0)
                    .build());
        }

        if (totalTopRevenue.compareTo(BigDecimal.ZERO) > 0) {
            for (CategoryRevenueItem item : rawItems) {
                double share = item.getRevenue()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalTopRevenue, 1, RoundingMode.HALF_UP)
                        .doubleValue();
                item.setSharePercent(share);
            }
        }
        return rawItems;
    }

    private List<DashboardInsightItem> buildQuickInsights(
            LocalDateTime periodStart,
            LocalDateTime periodEnd,
            long pendingOrderCount,
            long unpaidOnlineOrderCount,
            long outOfStockCount,
            boolean highCancellationWarning,
            double cancellationRatePercent,
            List<LowStockProductItem> lowStockProducts) {

        List<DashboardInsightItem> insights = new ArrayList<>();

        // Nhận định 1: Hành vi người dùng từ user_activity_logs
        List<Object[]> topSignals = userActivityLogRepository.findTopProductSignalsBetween(periodStart, periodEnd);
        if (topSignals != null && !topSignals.isEmpty()) {
            Object[] top = topSignals.get(0);
            String productName = top[0] != null ? String.valueOf(top[0]) : "Sản phẩm nổi bật";
            long clicks = toLong(top.length > 1 ? top[1] : 0L);
            long addToCarts = toLong(top.length > 2 ? top[2] : 0L);

            String desc;
            String severity;
            if (clicks > 0 && addToCarts == 0) {
                desc = "\"" + productName + "\" có " + clicks + " lượt xem nhưng chưa phát sinh thêm vào giỏ — nên xem lại giá bán hoặc bổ sung ưu đãi.";
                severity = "warning";
            } else {
                desc = "\"" + productName + "\" đang thu hút tương tác cao nhất (" + clicks + " lượt xem, " + addToCarts + " lượt thêm vào giỏ) — phù hợp đẩy mạnh hiển thị và kiểm tra tồn kho.";
                severity = "info";
            }
            insights.add(DashboardInsightItem.builder()
                    .title("Tín hiệu quan tâm từ khách hàng")
                    .description(desc)
                    .severity(severity)
                    .build());
        } else {
            insights.add(DashboardInsightItem.builder()
                    .title("Tín hiệu hành vi mua sắm")
                    .description("Chưa ghi nhận nhiều lượt tương tác mới trong 30 ngày qua. Bạn có thể theo dõi thêm tại mục phân tích xu hướng.")
                    .severity("info")
                    .build());
        }

        // Nhận định 2: Ưu tiên hành động vận hành
        if (outOfStockCount > 0 && lowStockProducts != null && !lowStockProducts.isEmpty()) {
            LowStockProductItem topUrgent = lowStockProducts.get(0);
            insights.add(DashboardInsightItem.builder()
                    .title("Ưu tiên nhập bổ sung hàng bán chạy")
                    .description("Có " + outOfStockCount + " sản phẩm đang bán bị hết hàng (ưu tiên \"" + topUrgent.getName() + "\" đã bán " + topUrgent.getSoldCount() + " lượt). Nhập hàng sớm để tránh mất đơn.")
                    .severity("warning")
                    .build());
        } else if (highCancellationWarning) {
            insights.add(DashboardInsightItem.builder()
                    .title("Cảnh báo tỷ lệ hủy đơn tăng cao")
                    .description("Tỷ lệ hủy đơn 30 ngày đạt " + String.format(Locale.US, "%.1f", cancellationRatePercent) + "% (vượt ngưỡng 15%). Cần rà soát tốc độ xác nhận đơn và phản hồi giao vận.")
                    .severity("warning")
                    .build());
        } else if (pendingOrderCount > 0 || unpaidOnlineOrderCount > 0) {
            insights.add(DashboardInsightItem.builder()
                    .title("Tối ưu tốc độ xử lý đơn hàng")
                    .description("Hiện có " + pendingOrderCount + " đơn chờ xác nhận và " + unpaidOnlineOrderCount + " đơn chuyển khoản chờ đối soát. Xử lý sớm giúp giảm tỷ lệ khách hủy đơn.")
                    .severity("info")
                    .build());
        } else {
            insights.add(DashboardInsightItem.builder()
                    .title("Vận hành ổn định")
                    .description("Không có đơn tồn đọng hay sản phẩm đứt hàng nghiêm trọng. Tồn kho và tiến độ xử lý đơn đang ở mức an toàn.")
                    .severity("success")
                    .build());
        }

        return insights;
    }

    private double calculateRevenueTrendPercent(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) > 0) {
            return current.subtract(previous)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(previous, 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
    }

    private double calculatePercent(long part, long total) {
        if (total <= 0 || part <= 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(part * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String formatWaitTime(LocalDateTime createdAt, LocalDateTime now) {
        if (createdAt == null) {
            return "Không rõ";
        }
        Duration duration = Duration.between(createdAt, now);
        long minutes = Math.max(0, duration.toMinutes());
        if (minutes < 60) {
            return minutes <= 1 ? "Vừa tạo" : minutes + " phút trước";
        }
        long hours = duration.toHours();
        if (hours < 24) {
            return hours + " giờ trước";
        }
        long days = duration.toDays();
        return days + " ngày trước";
    }

    private String resolveOrderStatusCss(OrderStatus status) {
        if (status == null) {
            return "status-inactive";
        }
        return switch (status) {
            case PENDING -> "status-pending";
            case PROCESSING -> "status-processing";
            case SHIPPED -> "status-shipped";
            case DELIVERED -> "status-delivered";
            case CANCELLED -> "status-cancelled";
        };
    }

    private String resolvePipelineBarCss(OrderStatus status) {
        return switch (status) {
            case PENDING -> "pipeline-bar-pending";
            case PROCESSING -> "pipeline-bar-processing";
            case SHIPPED -> "pipeline-bar-shipped";
            case DELIVERED -> "pipeline-bar-delivered";
            case CANCELLED -> "pipeline-bar-cancelled";
        };
    }

    private Object[] firstRow(List<Object[]> rows) {
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        return rows.get(0);
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number num) {
            return BigDecimal.valueOf(num.doubleValue());
        }
        return new BigDecimal(value.toString());
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number num) {
            return num.longValue();
        }
        return Long.parseLong(value.toString());
    }
}
