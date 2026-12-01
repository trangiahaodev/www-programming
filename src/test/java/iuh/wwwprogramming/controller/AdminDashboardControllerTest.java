package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.config.SecurityConfig;
import iuh.wwwprogramming.dto.AdminDashboardDTO;
import iuh.wwwprogramming.dto.AdminDashboardDTO.CategoryRevenueItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.DashboardInsightItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.LowStockProductItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.PipelineStatusItem;
import iuh.wwwprogramming.dto.AdminDashboardDTO.PriorityOrderItem;
import iuh.wwwprogramming.entity.OrderStatus;
import iuh.wwwprogramming.security.ShopPrincipal;
import iuh.wwwprogramming.service.AdminDashboardService;
import iuh.wwwprogramming.service.OrderService;
import iuh.wwwprogramming.service.impl.ShopUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminDashboardController.class)
@Import(SecurityConfig.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AdminDashboardService adminDashboardService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private ShopUserDetailsService shopUserDetailsService;

    @Test
    void shouldRequireAuthenticationAndAdminRoleForAdminDashboard() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        ShopPrincipal customer = new ShopPrincipal("cust-1", "cust@pinky.test", "Khách hàng", "hash", "ROLE_CUSTOMER", true);
        when(shopUserDetailsService.isCurrent(customer)).thenReturn(true);

        mvc.perform(get("/admin").with(user(customer)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRenderDecisionDrivenDashboardInVietnameseWithBackToHomeButton() throws Exception {
        ShopPrincipal admin = new ShopPrincipal("admin-1", "admin@pinky.test", "Quản trị viên", "hash", "ROLE_ADMIN", true);
        when(shopUserDetailsService.isCurrent(admin)).thenReturn(true);

        AdminDashboardDTO sampleDto = AdminDashboardDTO.builder()
                .periodFromDate(LocalDate.of(2026, 11, 2))
                .periodToDate(LocalDate.of(2026, 12, 1))
                .revenue30Days(new BigDecimal("1250000"))
                .previousRevenue30Days(new BigDecimal("1000000"))
                .revenueTrendPercent(25.0)
                .revenueTrendUp(true)
                .hasPreviousRevenue(true)
                .nonCancelledOrderCount(10L)
                .paidOrderCount(8L)
                .paidRatePercent(80.0)
                .pendingOrderCount(3L)
                .pendingOrderAmount(new BigDecimal("850000"))
                .unpaidOnlineOrderCount(1L)
                .outOfStockCount(2L)
                .lowStockCount(5L)
                .totalStockAlertCount(7L)
                .totalOrders30Days(12L)
                .deliveredOrderCount(6L)
                .cancelledOrderCount(2L)
                .deliveredRatePercent(50.0)
                .cancellationRatePercent(16.7)
                .highCancellationWarning(true)
                .priorityOrders(List.of(PriorityOrderItem.builder()
                        .id("ord-1")
                        .orderCode("ORD26000001")
                        .customerName("Nguyễn Thị Lan")
                        .customerPhone("0987654321")
                        .createdAt(LocalDateTime.of(2026, 12, 1, 9, 0))
                        .waitTimeLabel("2 giờ trước")
                        .status(OrderStatus.PENDING)
                        .statusDisplay("Chờ xác nhận")
                        .statusCssClass("status-pending")
                        .paymentStatusLabel("Chờ đối soát chuyển khoản")
                        .paymentBadgeCssClass("status-pending")
                        .totalAmount(new BigDecimal("850000"))
                        .build()))
                .lowStockProducts(List.of(LowStockProductItem.builder()
                        .id("prod-1")
                        .productCode("SP26000006")
                        .name("Nước tẩy trang Bioderma")
                        .stockQuantity(0)
                        .soldCount(480)
                        .outOfStock(true)
                        .build()))
                .orderPipeline(List.of(
                        PipelineStatusItem.builder()
                                .status(OrderStatus.PENDING)
                                .statusCode("PENDING")
                                .displayName("Chờ xác nhận")
                                .count(3L)
                                .percentage(25.0)
                                .barCssClass("pipeline-bar-pending")
                                .build()
                ))
                .topCategoryRevenues(List.of(
                        CategoryRevenueItem.builder()
                                .categoryName("Chăm sóc da")
                                .revenue(new BigDecimal("1250000"))
                                .sharePercent(100.0)
                                .soldQuantity(4L)
                                .build()
                ))
                .quickInsights(List.of(
                        DashboardInsightItem.builder()
                                .title("Ưu tiên nhập bổ sung hàng bán chạy")
                                .description("Có 2 sản phẩm đang bán bị hết hàng.")
                                .severity("warning")
                                .build()
                ))
                .build();

        when(adminDashboardService.getDashboardSummary()).thenReturn(sampleDto);

        mvc.perform(get("/admin").with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("activeMenu", "dashboard"))
                .andExpect(model().attributeExists("dashboard"))
                .andExpect(content().string(containsString("Bảng điều khiển")))
                .andExpect(content().string(containsString("Về trang chủ")))
                .andExpect(content().string(containsString("href=\"/\"")))
                .andExpect(content().string(containsString("1.250.000 ₫")))
                .andExpect(content().string(containsString("Chờ xác nhận")))
                .andExpect(content().string(containsString("Chờ đối soát chuyển khoản")))
                .andExpect(content().string(containsString("Nước tẩy trang Bioderma")))
                .andExpect(content().string(not(containsString("Decision-Driven"))))
                .andExpect(content().string(not(containsString("UNPAID QR"))));

        verify(adminDashboardService).getDashboardSummary();
    }

    @Test
    void shouldKeepOrderStatisticsRouteWorking() throws Exception {
        ShopPrincipal admin = new ShopPrincipal("admin-1", "admin@pinky.test", "Quản trị viên", "hash", "ROLE_ADMIN", true);
        when(shopUserDetailsService.isCurrent(admin)).thenReturn(true);
        when(orderService.getOrderAnalytics(any(), any(), anyInt())).thenReturn(List.of());

        mvc.perform(get("/admin/order-statistics").with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/order-statistics"))
                .andExpect(model().attribute("activeMenu", "order-statistics"));
    }
}
