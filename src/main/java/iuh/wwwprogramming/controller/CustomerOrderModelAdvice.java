package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.service.OrderService;
import iuh.wwwprogramming.controller.customer.NewsController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice(assignableTypes = {
        CartController.class,
        CheckoutController.class,
        CustomerOrderController.class,
        HomeController.class,
        ProductController.class,
        NewsController.class
})
@RequiredArgsConstructor
public class CustomerOrderModelAdvice {

    private final OrderService orderService;

    @ModelAttribute("unpaidQrOrderCount")
    public long addUnpaidQrOrderCount(Principal principal) {
        return principal == null ? 0 : orderService.getUnpaidQrOrderCount(principal.getName());
    }
}
