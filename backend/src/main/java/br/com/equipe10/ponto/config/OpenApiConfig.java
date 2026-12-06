package br.com.equipe10.ponto.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger disponível em http://localhost:8080/swagger-ui.html */
@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("API - Detecção de Irregularidades em Registro de Ponto")
                .description("Projeto final Equipe 10 - #ElasTech")
                .version("0.0.1"));
    }
}
