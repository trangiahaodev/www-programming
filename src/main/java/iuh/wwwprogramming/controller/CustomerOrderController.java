package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.dto.OrderResponseDTO;
import iuh.wwwprogramming.exception.OrderNotFoundException;
import iuh.wwwprogramming.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final OrderService orderService;

    @GetMapping
    public String listOrders(Principal principal, Model model) {
        List<OrderResponseDTO> orders = orderService.getCustomerOrders(principal.getName());
        model.addAttribute("orders", orders);
        model.addAttribute("activeMenu", "orders");
        return "customer/order-list";
    }
    @GetMapping("/{orderCode}")
    public String viewOrder(@PathVariable String orderCode,
                            Principal principal,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        try {
            OrderResponseDTO order = orderService.getCustomerOrderByCode(principal.getName(), orderCode);
            model.addAttribute("order", order);
            model.addAttribute("activeMenu", "orders");
            return "customer/order-detail";
        } catch (OrderNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/orders";
        }
    }
}
