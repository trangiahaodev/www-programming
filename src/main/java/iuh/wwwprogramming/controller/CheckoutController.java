package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.dto.CartDTO;
import iuh.wwwprogramming.dto.CheckoutRequestDTO;
import iuh.wwwprogramming.dto.OrderResponseDTO;
import iuh.wwwprogramming.entity.OrderStatus;
import iuh.wwwprogramming.exception.OrderNotFoundException;
import iuh.wwwprogramming.repository.UserRepository;
import iuh.wwwprogramming.service.CartService;
import iuh.wwwprogramming.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.ZoneId;
import java.util.Objects;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserRepository userRepository;

    @Value("${app.payment.bank-code:}")
    private String bankCode;

    @Value("${app.payment.account-number:}")
    private String accountNumber;

    @Value("${app.payment.account-name:}")
    private String accountName;

    @GetMapping
    public String showCheckoutForm(Principal principal, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        CartDTO cart = cartService.getCart(session);
        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống! Vui lòng chọn sản phẩm trước khi thanh toán.");
            return "redirect:/cart";
        }

        CheckoutRequestDTO checkoutRequest = new CheckoutRequestDTO();

        if (principal != null) {
            userRepository.findByEmail(principal.getName()).ifPresent(user -> {
                checkoutRequest.setRecipientName(user.getFullName());
                checkoutRequest.setRecipientPhone(user.getPhone() != null ? user.getPhone() : "");
                checkoutRequest.setShippingAddress(user.getAddress() != null ? user.getAddress() : "");
            });
        }

        model.addAttribute("cart", cart);
        model.addAttribute("checkoutRequest", checkoutRequest);
        return "checkout/checkout-form";
    }

    @PostMapping
    public String processCheckout(@Valid @ModelAttribute("checkoutRequest") CheckoutRequestDTO checkoutRequest,
                                  BindingResult bindingResult,
                                  Principal principal,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        CartDTO cart = cartService.getCart(session);
        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng của bạn đang trống!");
            return "redirect:/cart";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cart);
            return "checkout/checkout-form";
        }

        String userEmail = principal != null ? principal.getName() : "khachhang@pinkycloud.com";

        try {
            OrderResponseDTO placedOrder = orderService.placeOrder(session, userEmail, checkoutRequest);

            String paymentMethod = placedOrder.getPaymentMethod() != null
                    ? placedOrder.getPaymentMethod()
                    : checkoutRequest.getPaymentMethod();

            if ("BANKING".equalsIgnoreCase(paymentMethod)) {
                return "redirect:/checkout/qr/" + placedOrder.getOrderCode();
            }

            redirectAttributes.addFlashAttribute("orderCode", placedOrder.getOrderCode());
            redirectAttributes.addFlashAttribute("order", placedOrder);
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công! Cảm ơn quý khách.");
            return "redirect:/checkout/success";

        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("cart", cart);
            model.addAttribute("errorMessage", e.getMessage());
            return "checkout/checkout-form";
        }
    }

    @GetMapping("/qr/{orderCode}")
    public String showQrPayment(@PathVariable("orderCode") String orderCode,
                                Principal principal,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        OrderResponseDTO order;
        try {
            order = orderService.getCustomerOrderByCode(principal.getName(), orderCode);
        } catch (OrderNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/orders";
        }

        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())
                || !"BANKING".equalsIgnoreCase(order.getPaymentMethod())) {
            return "redirect:/checkout/success?orderCode=" + order.getOrderCode();
        }
        if (order.getStatus() == null
                || order.getStatus() == OrderStatus.CANCELLED
                || "REFUNDED".equalsIgnoreCase(order.getPaymentStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng này không thể tiếp tục thanh toán.");
            return "redirect:/orders/" + order.getOrderCode();
        }
        if (order.getCreatedAt() == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không xác định được thời gian đặt hàng để thanh toán.");
            return "redirect:/orders/" + order.getOrderCode();
        }

        BigDecimal totalAmount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
        String amountStr = totalAmount.setScale(0, RoundingMode.HALF_UP).toPlainString();

        model.addAttribute("order", order);
        model.addAttribute("bankId", bankCode);
        model.addAttribute("accountNo", accountNumber);
        model.addAttribute("accountName", accountName);
        model.addAttribute("qrImageUrl", buildVietQrUrl(amountStr, order.getOrderCode()));
        model.addAttribute("qrExpiresAtMillis", order.getCreatedAt()
                .plus(OrderService.QR_PAYMENT_WINDOW)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        return "checkout/checkout-qr";
    }

    private String buildVietQrUrl(String amountStr, String orderCode) {
        String encodedBank = URLEncoder.encode(Objects.toString(bankCode, ""), StandardCharsets.UTF_8);
        String encodedAccount = URLEncoder.encode(Objects.toString(accountNumber, ""), StandardCharsets.UTF_8);
        String encodedOrderCode = URLEncoder.encode(Objects.toString(orderCode, ""), StandardCharsets.UTF_8);
        String encodedAccountName = URLEncoder.encode(Objects.toString(accountName, ""), StandardCharsets.UTF_8).replace("+", "%20");
        return String.format(
                "https://img.vietqr.io/image/%s-%s-compact2.svg?amount=%s&addInfo=%s&accountName=%s",
                encodedBank,
                encodedAccount,
                amountStr,
                encodedOrderCode,
                encodedAccountName
        );
    }

    @GetMapping("/success")
    public String orderSuccess(@RequestParam(value = "orderCode", required = false) String paramCode,
                               Principal principal,
                               Model model) {
        if (!model.containsAttribute("order")) {
            if (paramCode != null && !paramCode.isBlank()) {
                try {
                    OrderResponseDTO order = orderService.getCustomerOrderByCode(principal.getName(), paramCode);
                    model.addAttribute("order", order);
                } catch (OrderNotFoundException e) {
                    model.addAttribute("errorMessage", "Không tìm thấy thông tin đơn hàng!");
                }
            }
        }
        return "checkout/order-success";
    }
}