package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.config.SecurityConfig;
import iuh.wwwprogramming.dto.AiTrendAnalysisDTO;
import iuh.wwwprogramming.security.ShopPrincipal;
import iuh.wwwprogramming.service.OrderService;
import iuh.wwwprogramming.service.PinkyAiService;
import iuh.wwwprogramming.service.impl.ShopUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminAiTrendController.class)
@Import(SecurityConfig.class)
class AdminAiTrendControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PinkyAiService pinkyAiService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private ShopUserDetailsService shopUserDetailsService;

    @Test
    void customDatesUseDayMonthYearInPickerAndQuery() throws Exception {
        ShopPrincipal admin = new ShopPrincipal(
                "admin-1", "admin@pinky.test", "Quản trị viên", "hash", "ROLE_ADMIN", true);
        when(shopUserDetailsService.isCurrent(admin)).thenReturn(true);
        when(pinkyAiService.analyzeTrendSummary(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 5)))
                .thenReturn(new AiTrendAnalysisDTO("Tóm tắt", 0, 0, 0, 0, "Chưa có dữ liệu", "Chưa có dữ liệu"));

        mockMvc.perform(get("/admin/ai-trends")
                        .param("period", "custom")
                        .param("fromDate", "03/12/2026")
                        .param("toDate", "05/12/2026")
                        .with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/ai-trends"))
                .andExpect(content().string(containsString("placeholder=\"dd/MM/yyyy\"")))
                .andExpect(content().string(containsString("value=\"03/12/2026\"")))
                .andExpect(content().string(containsString("value=\"05/12/2026\"")));

        verify(pinkyAiService).analyzeTrendSummary(
                LocalDate.of(2026, 12, 3),
                LocalDate.of(2026, 12, 5)
        );
    }
}
