package iuh.wwwprogramming.service;

import iuh.wwwprogramming.dto.CheckoutRequestDTO;
import iuh.wwwprogramming.dto.OrderDetailResponseDTO;
import iuh.wwwprogramming.dto.OrderFilterDTO;
import iuh.wwwprogramming.dto.OrderResponseDTO;
import iuh.wwwprogramming.dto.TopProductStatDTO;
import iuh.wwwprogramming.dto.OrderAnalyticsDTO;
import iuh.wwwprogramming.entity.OrderStatus;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.time.Duration;

public interface OrderService {
    Duration QR_PAYMENT_WINDOW = Duration.ofMinutes(15);

    // =========================================================================
    // 1. NHÓM HÀM CHO ADMIN (Quản lý, thống kê và cập nhật đơn hàng)
    // =========================================================================

    Page<OrderResponseDTO> getOrders(OrderFilterDTO filterDTO, Pageable pageable);

    List<TopProductStatDTO> getTopOrderedProducts(int limit);

    List<OrderAnalyticsDTO> getOrderAnalytics(LocalDate fromDate, LocalDate toDate);

    List<OrderAnalyticsDTO> getOrderAnalytics(LocalDate fromDate, LocalDate toDate, int limit);

    OrderResponseDTO getOrderById(String id);

    OrderDetailResponseDTO getOrderDetailById(String id);

    OrderDetailResponseDTO updateOrderStatus(String orderId, OrderStatus status);

    OrderDetailResponseDTO cancelOrder(String orderId);

    OrderDetailResponseDTO markOrderAsPaid(String orderCode, BigDecimal paidAmount);

    OrderDetailResponseDTO confirmPaymentReceived(String orderId);

    String getPaymentStatus(String orderCode);


    // =========================================================================
    // 2. NHÓM HÀM CHO CUSTOMER (Tiến hành Checkout và tra cứu đơn)
    // =========================================================================

    OrderResponseDTO placeOrder(HttpSession session, String userEmail, CheckoutRequestDTO request);

    OrderResponseDTO getOrderByCode(String orderCode);

    List<OrderResponseDTO> getCustomerOrders(String userEmail);

    OrderResponseDTO getCustomerOrderByCode(String userEmail, String orderCode);

    int cancelExpiredQrOrders();

    boolean expireQrOrderIfDue(String orderCode);

    long getUnpaidQrOrderCount(String userEmail);
}
