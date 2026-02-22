package com.skillconnect.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "SkillConnect API - Rural Job Portal",
        version = "1.0.0",
        description = "Connecting Rural Skilled Workers to City Customers. " +
                      "A simplified Urban Company for Rural India.",
        contact = @Contact(name = "SkillConnect Team", email = "support@skillconnect.in")
    )
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT Auth. Paste: Bearer <your_token>",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class SwaggerConfig {
}
