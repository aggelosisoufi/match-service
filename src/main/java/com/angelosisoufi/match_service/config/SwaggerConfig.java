package com.angelosisoufi.match_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI matchServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Match Service API")
                        .description("REST API for managing sports matches and their odds")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Angelos Isoufi")));
    }
}
