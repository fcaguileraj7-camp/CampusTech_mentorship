package cp.campus.campustech.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * NOTA PARA FABIAN (módulo frontend/base):
 * Este bean configura el esquema Bearer JWT en Swagger UI.
 * Si Fabian agrega su propio OpenApiConfig, debe consolidar ambos en uno solo
 * para evitar conflicto de beans duplicados.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CampusTech Mentorship API")
                        .version("1.0")
                        .description("API REST para talleres y mentorías técnicas"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
