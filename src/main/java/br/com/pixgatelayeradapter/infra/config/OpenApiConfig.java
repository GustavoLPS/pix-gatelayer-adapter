package br.com.pixgatelayeradapter.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Transferências")
                        .description("API responsável por simular transferência de uma conta por pix")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Gustavo Luiz")
                                .email("gustavo@email.com"))
                );
    }
}
