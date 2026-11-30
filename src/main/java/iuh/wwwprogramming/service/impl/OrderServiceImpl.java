package iuh.wwwprogramming.service.impl;

import iuh.wwwprogramming.dto.*;
import iuh.wwwprogramming.entity.Order;
import iuh.wwwprogramming.entity.OrderItem;
import iuh.wwwprogramming.entity.OrderStatus;
import iuh.wwwprogramming.entity.Product;
import iuh.wwwprogramming.entity.User;
import iuh.wwwprogramming.event.OrderPlacedEvent;
import iuh.wwwprogramming.exception.InvalidOrderStatusException;
import iuh.wwwprogramming.exception.OrderNotFoundException;
import iuh.wwwprogramming.repository.OrderItemRepository;
import iuh.wwwprogramming.repository.OrderRepository;
import iuh.wwwprogramming.repository.ProductRepository;
import iuh.wwwprogramming.repository.UserRepository;
import iuh.wwwprogramming.service.CartService;
import iuh.wwwprogramming.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    public static final Sort DEFAULT_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.desc("id")
    );

    // Gộp toàn bộ Dependency của 2 nhánh
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository,
                            CartService cartService,
                            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.eventPublisher = eventPublisher;
    }

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository,
                            CartService cartService) {
        this(orderRepository, orderItemRepository, productRepository, userRepository, cartService, null);
    }

    // =========================================================================
    // 1. NHÓM HÀM CHO ADMIN (Quản lý đơn hàng)
    // =========================================================================

    @Override
    public Page<OrderResponseDTO> getOrders(OrderFilterDTO filterDTO, Pageable pageable) {
        if (filterDTO == null) {
            filterDTO = new OrderFilterDTO();
        }

        if (filterDTO.isDateRangeInvalid()) {
            throw new IllegalArgumentException("Khoảng thời gian không hợp lệ: Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc.");
        }

        String keyword = (filterDTO.getKeyword() != null && !filterDTO.getKeyword().trim().isEmpty())
                ? filterDTO.getKeyword().trim()
                : null;

        LocalDateTime startDateTime = filterDTO.getFromDate() != null
                ? filterDTO.getFromDate().atStartOfDay()
                : null;

        LocalDateTime endDateTime = filterDTO.getToDate() != null
                ? filterDTO.getToDate().atTime(LocalTime.MAX)
                : null;

        Pageable sortedPageable = (pageable != null && pageable.getSort().isSorted())
                ? pageable
                : PageRequest.of(
                pageable != null ? pageable.getPageNumber() : 0,
                pageable != null ? pageable.getPageSize() : 10,
                DEFAULT_SORT
        );

        Page<Order> orderPage = orderRepository.searchOrders(
                keyword,
                filterDTO.getStatus(),
                startDateTime,
                endDateTime,
                sortedPageable
        );

        return orderPage.map(this::convertToResponseDTO);
    }

    @Override
    public List<TopProductStatDTO> getTopOrderedProducts(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return orderItemRepository.findTopOrderedProducts(PageRequest.of(0, safeLimit))
                .stream()
                .map(row -> new TopProductStatDTO(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        ((Number) row[2]).longValue()))
                .limit(safeLimit)
                .toList();
    }

    @Override
    public List<OrderAnalyticsDTO> getOrderAnalytics(LocalDate fromDate, LocalDate toDate) {
        return getOrderAnalytics(fromDate, toDate, 5);
    }

    @Override
    public List<OrderAnalyticsDTO> getOrderAnalytics(LocalDate fromDate, LocalDate toDate, int limit) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Khoảng thời gian thống kê không hợp lệ.");
        }
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to = toDate.plusDays(1).atStartOfDay();
        long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        LocalDateTime previousFrom = from.minusDays(days);
        return orderItemRepository.findOrderAnalytics(from, to, previousFrom, from, safeLimit)
                .stream()
                .map(row -> new OrderAnalyticsDTO(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        ((Number) row[3]).longValue(),
                        ((Number) row[4]).longValue(),
                        new BigDecimal(row[5].toString()),
                        ((Number) row[6]).longValue()))
                .toList();
    }

    @Override
    public OrderResponseDTO getOrderById(String id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị gỡ bỏ khỏi hệ thống: " + id));
        return convertToResponseDTO(order);
    }

    @Override
    public OrderDetailResponseDTO getOrderDetailById(String id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị gỡ bỏ khỏi hệ thống: " + id));

        return convertToOrderDetailResponseDTO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponseDTO updateOrderStatus(String orderId, OrderStatus newStatus) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không được để trống.");
        }

        Order order = orderRepository.findByIdWithItems(orderId.trim())
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị xóa khỏi hệ thống."));

        OrderStatus currentStatus = order.getStatus();
        if (currentStatus == newStatus) {
            return convertToOrderDetailResponseDTO(order);
        }
        if (currentStatus == null || !currentStatus.getAllowedTransitions().contains(newStatus)) {
            String currentDisplay = currentStatus != null ? currentStatus.getDisplayName() : "không xác định";
            throw new InvalidOrderStatusException(
                    "Không thể chuyển trạng thái đơn hàng từ '" + currentDisplay + "' sang '" + newStatus.getDisplayName() + "'."
            );
        }

        if (newStatus == OrderStatus.CANCELLED) {
            cancelOrderAndRestock(order);
        } else {
            order.setStatus(newStatus);
            orderRepository.save(order);
        }

        return convertToOrderDetailResponseDTO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponseDTO cancelOrder(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }

        Order order = orderRepository.findByIdWithItems(orderId.trim())
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị xóa khỏi hệ thống: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.info("Đơn hàng {} đã ở trạng thái hủy trước đó, bỏ qua hoàn kho lặp lại.", order.getOrderCode());
            return convertToOrderDetailResponseDTO(order);
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderStatusException("Không thể hủy đơn hàng đã hoàn tất giao hàng.");
        }

        cancelOrderAndRestock(order);

        return convertToOrderDetailResponseDTO(order);
    }

    private void cancelOrderAndRestock(Order order) {
        List<OrderItem> items = order.getItems();
        if (items != null) {
            for (OrderItem item : items) {
                Product product = item.getProduct();
                if (product == null && item.getProductId() != null && !item.getProductId().isBlank()) {
                    product = productRepository.findById(item.getProductId()).orElse(null);
                }
                if (product == null && item.getProductCode() != null && !item.getProductCode().isBlank()) {
                    product = productRepository.findByProductCode(item.getProductCode()).orElse(null);
                }

                if (product != null && item.getQuantity() != null && item.getQuantity() > 0) {
                    int qty = item.getQuantity();
                    int currentStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
                    product.setStockQuantity(currentStock + qty);

                    int currentSold = product.getSoldCount() != null ? product.getSoldCount() : 0;
                    product.setSoldCount(Math.max(0, currentSold - qty));

                    productRepository.save(product);
                }
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponseDTO updateOrderItemQuantity(String orderId, String itemId, int quantity) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã sản phẩm trong đơn hàng không được để trống.");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn hoặc bằng 1.");
        }

        Order order = orderRepository.findByIdWithItems(orderId.trim())
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị xóa khỏi hệ thống."));
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException("Không thể thay đổi số lượng sản phẩm của đơn hàng đã hoàn tất hoặc đã hủy.");
        }

        OrderItem target = order.getItems().stream()
                .filter(item -> item.getId() != null && item.getId().equals(itemId.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không thuộc đơn hàng này."));

        int oldQuantity = target.getQuantity() != null ? target.getQuantity() : 0;
        if (oldQuantity == quantity) {
            return convertToOrderDetailResponseDTO(order);
        }

        Product product = target.getProduct();
        if (product == null && target.getProductId() != null && !target.getProductId().isBlank()) {
            product = productRepository.findById(target.getProductId()).orElse(null);
        }

        int quantityDelta = quantity - oldQuantity;
        if (product != null && quantityDelta > 0) {
            int stock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
            if (stock < quantityDelta) {
                throw new IllegalArgumentException("Sản phẩm '" + target.getProductName()
                        + "' không đủ số lượng trong kho (chỉ còn " + stock + " sản phẩm).");
            }
            product.setStockQuantity(stock - quantityDelta);
            product.setSoldCount((product.getSoldCount() != null ? product.getSoldCount() : 0) + quantityDelta);
            productRepository.save(product);
        } else if (product != null && quantityDelta < 0) {
            int released = -quantityDelta;
            product.setStockQuantity((product.getStockQuantity() != null ? product.getStockQuantity() : 0) + released);
            product.setSoldCount(Math.max(0, (product.getSoldCount() != null ? product.getSoldCount() : 0) - released));
            productRepository.save(product);
        }

        target.setQuantity(quantity);
        target.setSubtotal(target.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
        orderItemRepository.save(target);

        BigDecimal recomputedTotal = order.getItems().stream()
                .map(item -> item.getSubtotal() != null
                        ? item.getSubtotal()
                        : item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity() != null ? item.getQuantity() : 0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(recomputedTotal);
        orderRepository.save(order);

        return convertToOrderDetailResponseDTO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponseDTO markOrderAsPaid(String orderCode, BigDecimal paidAmount) {
        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        if (paidAmount == null || paidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán không hợp lệ.");
        }

        Order order = orderRepository.findByOrderCodeAndIsDeletedFalse(orderCode.trim())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng: " + orderCode));

        if (order.getPaymentMethod() == null
                || !order.getPaymentMethod().equalsIgnoreCase("BANKING")) {
            throw new IllegalArgumentException("Đơn hàng không sử dụng phương thức chuyển khoản ngân hàng.");
        }
        if ("REFUNDED".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new IllegalArgumentException("Không thể ghi nhận thanh toán cho đơn hàng đã hoàn tiền.");
        }
        if (order.getTotalAmount().compareTo(paidAmount) != 0) {
            throw new IllegalArgumentException("Số tiền chuyển khoản không khớp với tổng tiền đơn hàng.");
        }

        if (!"PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            order.setPaymentStatus("PAID");
            orderRepository.save(order);
        }
        return convertToOrderDetailResponseDTO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponseDTO confirmPaymentReceived(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }

        Order order = orderRepository.findByIdWithItems(orderId.trim())
                .orElseThrow(() -> new OrderNotFoundException("Đơn hàng yêu cầu không tồn tại hoặc đã bị xóa khỏi hệ thống."));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException("Không thể xác nhận thanh toán cho đơn hàng đã hủy.");
        }
        if ("REFUNDED".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new InvalidOrderStatusException("Không thể xác nhận thu tiền cho đơn hàng đã hoàn tiền.");
        }
        if (!"PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            order.setPaymentStatus("PAID");
            orderRepository.save(order);
        }
        return convertToOrderDetailResponseDTO(order);
    }

    @Override
    public String getPaymentStatus(String orderCode) {
        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        Order order = orderRepository.findByOrderCodeAndIsDeletedFalse(orderCode.trim())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng: " + orderCode));
        return order.getPaymentStatus() != null ? order.getPaymentStatus() : "UNPAID";
    }

    // =========================================================================
    // 2. NHÓM HÀM CHO CUSTOMER (Tiến hành Checkout và tra cứu đơn)
    // =========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponseDTO placeOrder(HttpSession session, String userEmail, CheckoutRequestDTO request) {
        CartDTO cart = cartService.getCart(session);
        if (cart == null || cart.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng của bạn đang trống! Vui lòng chọn sản phẩm trước khi đặt hàng.");
        }

        // Hỗ trợ cả khách có tài khoản và khách vãng lai
        User user = null;
        if (userEmail != null && !userEmail.trim().isEmpty()) {
            user = userRepository.findByEmail(userEmail).orElse(null);
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal computedTotal = BigDecimal.ZERO;

        for (CartItemDTO item : cart.getItems().values()) {
            Product product = productRepository.findByIdAndActiveTrue(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Sản phẩm '" + item.getProductName() + "' không còn khả dụng!"));

            if (item.getQuantity() > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "Sản phẩm '" + product.getName() + "' không đủ số lượng trong kho (chỉ còn lại " + product.getStockQuantity() + " sản phẩm)!"
                );
            }

            // Trừ tồn kho sản phẩm & tăng số lượng đã bán (soldCount)
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            int currentSold = product.getSoldCount() != null ? product.getSoldCount() : 0;
            product.setSoldCount(currentSold + item.getQuantity());
            productRepository.save(product);

            BigDecimal lineSubtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            computedTotal = computedTotal.add(lineSubtotal);

            // Bắt buộc lưu productId và liên kết Product vào OrderItem theo quy chuẩn
            OrderItem detail = OrderItem.builder()
                    .productId(product.getId())
                    .product(product)
                    .productName(product.getName())
                    .productCode(product.getProductCode())
                    .unitPrice(product.getPrice())
                    .quantity(item.getQuantity())
                    .subtotal(lineSubtotal)
                    .build();

            orderItems.add(detail);
        }

        String paymentMethod = request.getPaymentMethod() != null
                ? request.getPaymentMethod().trim().toUpperCase(Locale.ROOT)
                : "COD";
        if (!"COD".equals(paymentMethod) && !"BANKING".equals(paymentMethod)) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ: " + request.getPaymentMethod());
        }

        String orderCode = generateUniqueOrderCode();

        // ĐÃ FIX: Chuyển các thuộc tính về chuẩn Entity của V1
        Order order = Order.builder()
                .orderCode(orderCode)
                .user(user)
                .customerName(request.getRecipientName().trim())
                .customerPhone(request.getRecipientPhone().trim())
                .shippingAddress(request.getShippingAddress().trim())
                .note(request.getNote() != null ? request.getNote().trim() : null)
                .paymentMethod(paymentMethod)
                .paymentStatus("UNPAID")
                .totalAmount(computedTotal)
                .status(OrderStatus.PENDING) // Ép kiểu Enum
                .build();

        for (OrderItem detail : orderItems) {
            detail.setOrder(order);
        }
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(session);

        // Gửi email xác nhận đơn hàng bất đồng bộ sau khi giao dịch commit thành công
        if (eventPublisher != null) {
            eventPublisher.publishEvent(new OrderPlacedEvent(
                    savedOrder.getId(),
                    savedOrder.getOrderCode(),
                    savedOrder.getCustomerName(),
                    savedOrder.getCustomerPhone(),
                    userEmail,
                    savedOrder.getTotalAmount()
            ));
        }

        return convertToResponseDTO(savedOrder);
    }

    @Override
    public OrderResponseDTO getOrderByCode(String orderCode) {
        Order order = orderRepository.findWithDetailsByOrderCode(orderCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng với mã: " + orderCode));
        return convertToResponseDTO(order);
    }

    private String generateUniqueOrderCode() {
        int currentYear = Year.now().getValue() % 100;
        Random random = new Random();
        String candidateCode;
        do {
            int seq = 100000 + random.nextInt(900000);
            candidateCode = String.format("ORD%02d%d", currentYear, seq); // Thống nhất tiền tố ORD
        } while (orderRepository.existsByOrderCode(candidateCode));
        return candidateCode;
    }

    // =========================================================================
    // 3. CÁC HÀM MAPPING DỮ LIỆU
    // =========================================================================

    private OrderDetailResponseDTO convertToOrderDetailResponseDTO(Order order) {
        List<OrderItemResponseDTO> itemDTOs = mapItems(order.getItems());
        int totalItems = itemDTOs.stream().mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0).sum();

        return OrderDetailResponseDTO.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .shippingAddress(order.getShippingAddress())
                .note(order.getNote())
                .orderDate(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .status(order.getStatus())
                .statusDisplay(order.getStatus() != null ? order.getStatus().getDisplayName() : "")
                .totalItems(totalItems)
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .items(itemDTOs)
                .build();
    }

    private OrderResponseDTO convertToResponseDTO(Order order) {
        List<OrderItemResponseDTO> itemDTOs = mapItems(order.getItems());
        int totalItems = itemDTOs.stream().mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0).sum();

        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .shippingAddress(order.getShippingAddress())
                .note(order.getNote())
                .createdAt(order.getCreatedAt())
                .status(order.getStatus())
                .statusDisplay(order.getStatus() != null ? order.getStatus().getDisplayName() : "")
                .totalItems(totalItems)
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .items(itemDTOs)
                .build();
    }

    private List<OrderItemResponseDTO> mapItems(List<OrderItem> items) {
        if (items == null) return Collections.emptyList();

        return items.stream()
                .map(item -> OrderItemResponseDTO.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productCode(item.getProductCode())
                        .productName(item.getProductName())
                        .unitPrice(item.getUnitPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());
    }
}
