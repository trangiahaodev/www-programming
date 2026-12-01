package iuh.wwwprogramming.service.impl;

import iuh.wwwprogramming.dto.AdminDashboardDTO;
import iuh.wwwprogramming.entity.Order;
import iuh.wwwprogramming.entity.OrderStatus;
import iuh.wwwprogramming.entity.Product;
import iuh.wwwprogramming.repository.OrderItemRepository;
import iuh.wwwprogramming.repository.OrderRepository;
import iuh.wwwprogramming.repository.ProductRepository;
import iuh.wwwprogramming.repository.UserActivityLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserActivityLogRepository userActivityLogRepository;

    @InjectMocks
    private AdminDashboardServiceImpl service;

    @Test
    void shouldHandleEmptyDatabaseSafelyWithoutDivisionByZero() {
        when(orderRepository.sumRevenueBetween(any(), any(), eq(OrderStatus.CANCELLED))).thenReturn(null);
        when(orderRepository.countNonCancelledOrdersBetween(any(), any(), eq(OrderStatus.CANCELLED))).thenReturn(0L);
        when(orderRepository.countOrdersBetweenByStatusNotAndPaymentStatus(any(), any(), eq(OrderStatus.CANCELLED), eq("PAID")))
                .thenReturn(0L);
        when(orderRepository.summarizeOrdersByStatus(OrderStatus.PENDING)).thenReturn(List.of());
        when(orderRepository.countUnpaidOnlineOrders(OrderStatus.CANCELLED)).thenReturn(0L);
        when(orderRepository.countOrdersGroupedByStatusBetween(any(), any())).thenReturn(List.of());
        when(orderRepository.findPriorityOrders(any(Pageable.class))).thenReturn(List.of());

        when(productRepository.summarizeLowStockCounts(10)).thenReturn(List.of());
        when(productRepository.findPriorityLowStockProducts(eq(10), any(Pageable.class))).thenReturn(List.of());
        when(orderItemRepository.findCategoryRevenueBetween(any(), any(), eq(OrderStatus.CANCELLED), any(Pageable.class)))
                .thenReturn(List.of());
        when(userActivityLogRepository.findTopProductSignalsBetween(any(), any())).thenReturn(List.of());

        AdminDashboardDTO dto = service.getDashboardSummary(LocalDate.of(2026, 12, 1));

        assertThat(dto.getRevenue30Days()).isEqualByComparingTo("0");
        assertThat(dto.isHasPreviousRevenue()).isFalse();
        assertThat(dto.getRevenueTrendPercent()).isZero();
        assertThat(dto.getPaidRatePercent()).isZero();
        assertThat(dto.getPendingOrderCount()).isZero();
        assertThat(dto.getPendingOrderAmount()).isEqualByComparingTo("0");
        assertThat(dto.getTotalStockAlertCount()).isZero();
        assertThat(dto.getDeliveredRatePercent()).isZero();
        assertThat(dto.getCancellationRatePercent()).isZero();
        assertThat(dto.isHighCancellationWarning()).isFalse();
        assertThat(dto.getPriorityOrders()).isEmpty();
        assertThat(dto.getLowStockProducts()).isEmpty();
        assertThat(dto.getOrderPipeline()).hasSize(OrderStatus.values().length);
        assertThat(dto.getTopCategoryRevenues()).isEmpty();
        assertThat(dto.getQuickInsights()).isNotEmpty();
    }

    @Test
    void shouldComputeActionableMetricsAlertsAndVietnameseLabelsCorrectly() {
        LocalDate today = LocalDate.of(2026, 12, 1);
        LocalDateTime currentStart = today.minusDays(29).atStartOfDay();
        LocalDateTime previousStart = currentStart.minusDays(30);

        when(orderRepository.sumRevenueBetween(eq(currentStart), any(), eq(OrderStatus.CANCELLED)))
                .thenReturn(new BigDecimal("1500000"));
        when(orderRepository.sumRevenueBetween(eq(previousStart), eq(currentStart), eq(OrderStatus.CANCELLED)))
                .thenReturn(new BigDecimal("1000000"));
        when(orderRepository.countNonCancelledOrdersBetween(any(), any(), eq(OrderStatus.CANCELLED))).thenReturn(8L);
        when(orderRepository.countOrdersBetweenByStatusNotAndPaymentStatus(any(), any(), eq(OrderStatus.CANCELLED), eq("PAID")))
                .thenReturn(6L);

        when(orderRepository.summarizeOrdersByStatus(OrderStatus.PENDING))
                .thenReturn(List.<Object[]>of(new Object[]{2L, new BigDecimal("850000")}));
        when(orderRepository.countUnpaidOnlineOrders(OrderStatus.CANCELLED)).thenReturn(1L);

        when(productRepository.summarizeLowStockCounts(10))
                .thenReturn(List.<Object[]>of(new Object[]{2L, 3L}));

        when(orderRepository.countOrdersGroupedByStatusBetween(any(), any())).thenReturn(List.of(
                new Object[]{OrderStatus.PENDING, 2L},
                new Object[]{OrderStatus.PROCESSING, 2L},
                new Object[]{OrderStatus.DELIVERED, 4L},
                new Object[]{OrderStatus.CANCELLED, 2L}
        ));

        Order pendingOrder = Order.builder()
                .id("ord-1")
                .orderCode("ORD26000001")
                .customerName("Nguyễn Thị Lan")
                .customerPhone("0987654321")
                .status(OrderStatus.PENDING)
                .paymentMethod("BANKING")
                .paymentStatus("UNPAID")
                .totalAmount(new BigDecimal("450000"))
                .createdAt(LocalDateTime.now().minusHours(3))
                .build();
        when(orderRepository.findPriorityOrders(any(Pageable.class))).thenReturn(List.of(pendingOrder));

        Product outProduct = Product.builder()
                .id("prod-1")
                .productCode("SP26000006")
                .name("Nước tẩy trang Bioderma")
                .stockQuantity(0)
                .soldCount(480)
                .build();
        when(productRepository.findPriorityLowStockProducts(anyInt(), any(Pageable.class)))
                .thenReturn(List.of(outProduct));

        when(orderItemRepository.findCategoryRevenueBetween(any(), any(), eq(OrderStatus.CANCELLED), any(Pageable.class)))
                .thenReturn(List.of(
                        new Object[]{"Chăm sóc da", new BigDecimal("1000000"), 3L},
                        new Object[]{"Chống nắng", new BigDecimal("500000"), 2L}
                ));
        when(userActivityLogRepository.findTopProductSignalsBetween(any(), any()))
                .thenReturn(List.<Object[]>of(new Object[]{"Serum Hyalu B5", 12L, 0L}));

        AdminDashboardDTO dto = service.getDashboardSummary(today);

        assertThat(dto.isHasPreviousRevenue()).isTrue();
        assertThat(dto.getRevenueTrendPercent()).isEqualTo(50.0);
        assertThat(dto.isRevenueTrendUp()).isTrue();
        assertThat(dto.getPaidRatePercent()).isEqualTo(75.0);

        assertThat(dto.getPendingOrderCount()).isEqualTo(2L);
        assertThat(dto.getPendingOrderAmount()).isEqualByComparingTo("850000");
        assertThat(dto.getUnpaidOnlineOrderCount()).isEqualTo(1L);

        assertThat(dto.getOutOfStockCount()).isEqualTo(2L);
        assertThat(dto.getLowStockCount()).isEqualTo(3L);
        assertThat(dto.getTotalStockAlertCount()).isEqualTo(5L);

        assertThat(dto.getTotalOrders30Days()).isEqualTo(10L);
        assertThat(dto.getDeliveredRatePercent()).isEqualTo(40.0);
        assertThat(dto.getCancellationRatePercent()).isEqualTo(20.0);
        assertThat(dto.isHighCancellationWarning()).isTrue();

        assertThat(dto.getPriorityOrders()).hasSize(1);
        assertThat(dto.getPriorityOrders().get(0).getStatusDisplay()).isEqualTo("Chờ xác nhận");
        assertThat(dto.getPriorityOrders().get(0).getPaymentStatusLabel()).isEqualTo("Chờ đối soát chuyển khoản");

        assertThat(dto.getLowStockProducts()).hasSize(1);
        assertThat(dto.getLowStockProducts().get(0).isOutOfStock()).isTrue();

        assertThat(dto.getTopCategoryRevenues()).hasSize(2);
        assertThat(dto.getTopCategoryRevenues().get(0).getSharePercent()).isEqualTo(66.7);
        assertThat(dto.getQuickInsights()).hasSize(2);
    }

    @Test
    void shouldHandleZeroPreviousRevenueWhenCurrentRevenueExists() {
        when(orderRepository.sumRevenueBetween(any(), any(), eq(OrderStatus.CANCELLED)))
                .thenReturn(new BigDecimal("500000"))
                .thenReturn(BigDecimal.ZERO);
        when(orderRepository.countNonCancelledOrdersBetween(any(), any(), eq(OrderStatus.CANCELLED))).thenReturn(1L);
        when(orderRepository.countOrdersBetweenByStatusNotAndPaymentStatus(any(), any(), eq(OrderStatus.CANCELLED), eq("PAID")))
                .thenReturn(1L);
        when(orderRepository.summarizeOrdersByStatus(OrderStatus.PENDING)).thenReturn(List.of());
        when(orderRepository.countUnpaidOnlineOrders(OrderStatus.CANCELLED)).thenReturn(0L);
        when(orderRepository.countOrdersGroupedByStatusBetween(any(), any())).thenReturn(List.of());
        when(orderRepository.findPriorityOrders(any(Pageable.class))).thenReturn(List.of());
        when(productRepository.summarizeLowStockCounts(10)).thenReturn(List.of());
        when(productRepository.findPriorityLowStockProducts(eq(10), any(Pageable.class))).thenReturn(List.of());
        when(orderItemRepository.findCategoryRevenueBetween(any(), any(), eq(OrderStatus.CANCELLED), any(Pageable.class)))
                .thenReturn(List.of());
        when(userActivityLogRepository.findTopProductSignalsBetween(any(), any())).thenReturn(List.of());

        AdminDashboardDTO dto = service.getDashboardSummary(LocalDate.of(2026, 12, 1));

        assertThat(dto.isHasPreviousRevenue()).isFalse();
        assertThat(dto.getRevenueTrendPercent()).isEqualTo(100.0);
        assertThat(dto.isRevenueTrendUp()).isTrue();
    }
}
