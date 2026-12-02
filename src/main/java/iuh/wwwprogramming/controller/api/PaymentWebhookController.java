package iuh.wwwprogramming.controller.api;

import iuh.wwwprogramming.dto.OrderDetailResponseDTO;
import iuh.wwwprogramming.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private static final Pattern ORDER_CODE_PATTERN =
            Pattern.compile("(?i)(?<![A-Z0-9])ORD[A-Z0-9-]{1,17}(?![A-Z0-9])");

    private final OrderService orderService;

    @Value("${app.payment.webhook-secret:}")
    private String webhookSecret;

    @GetMapping("/status/{orderCode}")
    public ResponseEntity<Map<String, String>> getPaymentStatus(@PathVariable("orderCode") String orderCode) {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("orderCode", orderCode);
        try {
            response.put("paymentStatus", orderService.getPaymentStatus(orderCode));
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("paymentStatus", "UNPAID");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> receiveWebhook(
            @RequestBody(required = false) Map<String, Object> payload,
            @RequestHeader(value = "X-Webhook-Secret", required = false) String suppliedSecret,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "Webhook chưa được cấu hình secret.");
        }
        if (!isAuthorized(suppliedSecret, authorization)) {
            return error(HttpStatus.UNAUTHORIZED, "Webhook secret không hợp lệ.");
        }
        if (payload == null || payload.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Payload webhook không được để trống.");
        }

        Map<String, Object> data = nestedData(payload);
        if (Boolean.FALSE.equals(payload.get("success")) || Boolean.FALSE.equals(data.get("success"))) {
            return error(HttpStatus.UNPROCESSABLE_ENTITY, "Giao dịch chưa được xác nhận thành công.");
        }

        String transferType = firstText(payload, data, "transferType", "type");
        if ("out".equalsIgnoreCase(transferType) || "debit".equalsIgnoreCase(transferType)) {
            return error(HttpStatus.UNPROCESSABLE_ENTITY, "Không chấp nhận giao dịch chuyển tiền ra.");
        }

        String orderCode = findOrderCode(payload, data);
        if (orderCode == null) {
            return error(HttpStatus.BAD_REQUEST, "Không tìm thấy mã đơn hàng ORD trong nội dung chuyển khoản.");
        }

        BigDecimal amount = firstAmount(payload, data);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return error(HttpStatus.BAD_REQUEST, "Số tiền thanh toán không hợp lệ.");
        }

        try {
            if (orderService.expireQrOrderIfDue(orderCode)) {
                return error(HttpStatus.UNPROCESSABLE_ENTITY, "Đơn hàng đã hết thời gian thanh toán và bị hủy.");
            }
            orderService.markOrderAsPaid(orderCode, amount);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    private boolean isAuthorized(String suppliedSecret, String authorization) {
        String candidate = suppliedSecret;
        if (candidate == null && authorization != null) {
            if (authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
                candidate = authorization.substring(7).trim();
            } else if (authorization.regionMatches(true, 0, "Apikey ", 0, 7)) {
                candidate = authorization.substring(7).trim();
            }
        }
        return candidate != null && MessageDigest.isEqual(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8));
    }

    private Map<String, Object> nestedData(Map<String, Object> payload) {
        Object value = payload.get("data");
        if (!(value instanceof Map<?, ?> nested)) {
            return payload;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        nested.forEach((key, item) -> data.put(String.valueOf(key), item));
        return data;
    }

    private BigDecimal firstAmount(Map<String, Object> payload, Map<String, Object> data) {
        for (String key : new String[]{"transferAmount", "amount", "totalAmount", "value"}) {
            BigDecimal amount = toBigDecimal(data.get(key));
            if (amount != null) return amount;
            amount = toBigDecimal(payload.get(key));
            if (amount != null) return amount;
        }
        return null;
    }

    private String findOrderCode(Map<String, Object> payload, Map<String, Object> data) {
        for (String key : new String[]{"code", "content", "description", "addInfo", "reference"}) {
            String value = firstText(payload, data, key);
            Matcher matcher = ORDER_CODE_PATTERN.matcher(value);
            if (matcher.find()) {
                return matcher.group().toUpperCase();
            }
        }
        return null;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        try {
            return new BigDecimal(String.valueOf(value).replace(",", "").trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String firstText(Map<String, Object> payload, Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value != null && !String.valueOf(value).isBlank()) return String.valueOf(value);
            value = payload.get(key);
            if (value != null && !String.valueOf(value).isBlank()) return String.valueOf(value);
        }
        return "";
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", false);
        response.put("message", message);
        return ResponseEntity.status(status).body(response);
    }
}
