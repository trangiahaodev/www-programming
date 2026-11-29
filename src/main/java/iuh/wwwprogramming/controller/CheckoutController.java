package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.dto.CartDTO;
import iuh.wwwprogramming.dto.CheckoutRequestDTO;
import iuh.wwwprogramming.dto.OrderResponseDTO;
import iuh.wwwprogramming.entity.User;
import iuh.wwwprogramming.repository.UserRepository;
import iuh.wwwprogramming.service.CartService;
import iuh.wwwprogramming.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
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
import java.util.Arrays;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final Environment environment;

    @Value("${app.payment.bank-id:MB}")
    private String bankId = "MB";

    @Value("${app.payment.account-no:0123456789}")
    private String accountNo = "0123456789";

    @Value("${app.payment.account-name:PINKYCLOUD COSMETIC}")
    private String accountName = "PINKYCLOUD COSMETIC";

    @Value("${app.payment.dev-mode:true}")
    private boolean devModeEnabled = true;

    @GetMapping
    public String showCheckoutForm(Principal principal, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        CartDTO cart = cartService.getCart(session);
        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống! Vui lòng chọn sản phẩm trước khi thanh toán.");
            return "redirect:/cart";
        }

        CheckoutRequestDTO checkoutRequest = new CheckoutRequestDTO();

        // Nạp sẵn thông tin tài khoản nếu người dùng đã có thông tin cá nhân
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

        // 1. Kiểm tra lỗi Validate JSR-380
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cart);
            return "checkout/checkout-form";
        }

        String userEmail = principal != null ? principal.getName() : "khachhang@pinkycloud.com";

        try {
            // 2. Thực thi đặt hàng và trừ kho tại Service
            OrderResponseDTO placedOrder = orderService.placeOrder(session, userEmail, checkoutRequest);

            String paymentMethod = placedOrder.getPaymentMethod() != null
                    ? placedOrder.getPaymentMethod()
                    : checkoutRequest.getPaymentMethod();

            if ("BANKING".equalsIgnoreCase(paymentMethod)) {
                return "redirect:/checkout/qr/" + placedOrder.getOrderCode();
            }

            // 3. Nếu chọn COD: Chuyển hướng sang trang thông báo thành công (PRG pattern)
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
                                Model model,
                                RedirectAttributes redirectAttributes) {
        OrderResponseDTO order;
        try {
            order = orderService.getOrderByCode(orderCode);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin đơn hàng!");
            return "redirect:/cart";
        }

        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())
                || !"BANKING".equalsIgnoreCase(order.getPaymentMethod())) {
            return "redirect:/checkout/success?orderCode=" + order.getOrderCode();
        }

        BigDecimal totalAmount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
        String amountStr = totalAmount.setScale(0, RoundingMode.HALF_UP).toPlainString();

        model.addAttribute("order", order);
        model.addAttribute("bankId", bankId);
        model.addAttribute("accountNo", accountNo);
        model.addAttribute("accountName", accountName);
        model.addAttribute("amountNumber", amountStr);
        model.addAttribute("qrImageUrl", buildVietQrUrl(amountStr, order.getOrderCode()));
        model.addAttribute("isDevMode", isDevEnvironment());
        return "checkout/checkout-qr";
    }

    private String buildVietQrUrl(String amountStr, String orderCode) {
        String encodedBank = URLEncoder.encode(bankId, StandardCharsets.UTF_8);
        String encodedAccount = URLEncoder.encode(accountNo, StandardCharsets.UTF_8);
        String encodedOrderCode = URLEncoder.encode(orderCode, StandardCharsets.UTF_8);
        String encodedAccountName = URLEncoder.encode(accountName, StandardCharsets.UTF_8).replace("+", "%20");
        return String.format(
                "https://img.vietqr.io/image/%s-%s-compact2.svg?amount=%s&addInfo=%s&accountName=%s",
                encodedBank,
                encodedAccount,
                amountStr,
                encodedOrderCode,
                encodedAccountName
        );
    }

    private boolean isDevEnvironment() {
        if (!devModeEnabled) {
            return false;
        }
        String[] activeProfiles = environment.getActiveProfiles();
        if (activeProfiles.length == 0) {
            return true;
        }
        boolean isProd = Arrays.stream(activeProfiles)
                .anyMatch(p -> "prod".equalsIgnoreCase(p) || "production".equalsIgnoreCase(p));
        if (isProd) {
            return false;
        }
        return Arrays.stream(activeProfiles)
                .anyMatch(p -> "dev".equalsIgnoreCase(p) || "local".equalsIgnoreCase(p) || "default".equalsIgnoreCase(p));
    }

    @GetMapping("/success")
    public String orderSuccess(@RequestParam(value = "orderCode", required = false) String paramCode,
                               Model model) {
        if (!model.containsAttribute("order")) {
            if (paramCode != null && !paramCode.isBlank()) {
                try {
                    OrderResponseDTO order = orderService.getOrderByCode(paramCode);
                    model.addAttribute("order", order);
                } catch (IllegalArgumentException e) {
                    model.addAttribute("errorMessage", "Không tìm thấy thông tin đơn hàng!");
                }
            }
        }
        return "checkout/order-success";
    }
}
