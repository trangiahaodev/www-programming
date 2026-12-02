package iuh.wwwprogramming.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pinkyCloudOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PinkyCloud E-Commerce REST API")
                        .description("Tài liệu REST API hệ thống PinkyCloud: Voucher, Tracking & AI Advice," +
                                "Thanh toán VietQR/SePay Webhook và Phân tích quản trị.")
                        .version("1.0.0"));
    }
}