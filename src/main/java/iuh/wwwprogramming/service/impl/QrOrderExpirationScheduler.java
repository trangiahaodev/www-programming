package iuh.wwwprogramming.service.impl;

import iuh.wwwprogramming.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class QrOrderExpirationScheduler {

    private final OrderService orderService;

    @Scheduled(fixedDelay = 10000)
    public void cancelExpiredOrders() {
        int cancelledCount = orderService.cancelExpiredQrOrders();
        if (cancelledCount > 0) {
            log.info("Đã tự hủy {} đơn QR quá hạn thanh toán.", cancelledCount);
        }
    }
}
