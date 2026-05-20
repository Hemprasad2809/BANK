package com.amex.ar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Swagger/OpenAPI configuration for the Accounts Receivable Management System.
 * Includes JWT Bearer authentication scheme so Swagger UI shows the "Authorize" button.
 */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI arOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Accounts Receivable Management API")
                        .description("Enterprise-grade API for managing customers, invoices, and payments.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Global Accounts Receivable Team")
                                .email("ar-support@amex.com")
                                .url("https://www.americanexpress.com"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project Documentation")
                        .url("https://github.com/amex/ar-management"))
                // Add JWT Bearer security scheme
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token (without 'Bearer ' prefix)")
                        ));
    }
}
