package iuh.wwwprogramming.controller.api;

import iuh.wwwprogramming.dto.OrderDetailResponseDTO;
import iuh.wwwprogramming.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentWebhookControllerTest {

    @Mock
    private OrderService orderService;

    private PaymentWebhookController controller;

    @BeforeEach
    void setUp() {
        controller = new PaymentWebhookController(orderService);
        ReflectionTestUtils.setField(controller, "webhookSecret", "test-secret");
    }

    @Test
    void shouldReturnTheAgreedStatusContract() {
        when(orderService.getPaymentStatus("ORD26000051")).thenReturn("PAID");

        var response = controller.getPaymentStatus("ORD26000051");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(
                Map.entry("orderCode", "ORD26000051"),
                Map.entry("paymentStatus", "PAID"));
    }

    @Test
    void shouldMarkMatchingIncomingTransferAsPaid() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("description", "NGUYEN VAN A chuyen tien");
        payload.put("content", "Thanh toan don ORD26000051");
        payload.put("transferAmount", 125000);
        payload.put("transferType", "in");
        when(orderService.markOrderAsPaid("ORD26000051", new BigDecimal("125000")))
                .thenReturn(OrderDetailResponseDTO.builder()
                        .orderCode("ORD26000051")
                        .paymentStatus("PAID")
                        .build());

        var response = controller.receiveWebhook(payload, "test-secret", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(Map.entry("success", true));
        verify(orderService).markOrderAsPaid("ORD26000051", new BigDecimal("125000"));
    }

    @Test
    void shouldRejectWebhookWhenSecretIsInvalid() {
        var response = controller.receiveWebhook(Map.of("content", "ORD26000051"), "wrong-secret", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectOutgoingTransferAndDoNotMarkOrderPaid() {
        Map<String, Object> payload = Map.of(
                "content", "ORD26000051",
                "transferAmount", 125000,
                "transferType", "out");

        var response = controller.receiveWebhook(payload, null, "Bearer test-secret");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectMismatchedAmountFromService() {
        Map<String, Object> payload = Map.of(
                "data", Map.of(
                        "description", "ORD26000051",
                        "amount", "100000"));
        when(orderService.markOrderAsPaid("ORD26000051", new BigDecimal("100000")))
                .thenThrow(new IllegalArgumentException("Số tiền chuyển khoản không khớp."));

        var response = controller.receiveWebhook(payload, "test-secret", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        verify(orderService).markOrderAsPaid("ORD26000051", new BigDecimal("100000"));
    }

    @Test
    void shouldRejectPaymentForQrOrderThatHasExpired() {
        Map<String, Object> payload = Map.of(
                "content", "Thanh toan ORD26000051",
                "transferAmount", 125000,
                "transferType", "in");
        when(orderService.expireQrOrderIfDue("ORD26000051")).thenReturn(true);

        var response = controller.receiveWebhook(payload, "test-secret", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        verify(orderService, never()).markOrderAsPaid(anyString(), any());
    }

    @Test
    void shouldNotAcceptWebhookWhenSecretHasNotBeenConfigured() {
        ReflectionTestUtils.setField(controller, "webhookSecret", "");

        var response = controller.receiveWebhook(Map.of("content", "ORD26000051"), null, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        verifyNoInteractions(orderService);
    }
}
