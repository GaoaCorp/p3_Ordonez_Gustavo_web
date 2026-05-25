package co.udes.microinternships.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos de la documentación OpenAPI (Swagger UI en /swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI microinternshipsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MicroInternships API")
                        .description("Plataforma de micro pasantías universitarias — UDES 2026")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Universidad de Santander")
                                .email("desarrollo@udes.edu.co"))
                        .license(new License().name("MIT")));
    }
}
