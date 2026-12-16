
package com.nexusflow.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI nexusFlowOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("NexusFlow API")
                        .description(
                                "Enterprise Supply Chain Management Platform. " +
                                        "API REST para la gestión integral de la cadena de suministro.")
                        .version("v1")
                        .contact(new Contact()
                                .name("NexusFlow Development Team")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .name("Authorization")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}