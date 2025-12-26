package com.example.bankcards.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Bank Card Management System API",
        version = "1.0.0",
        description = """
                        REST API для системы управления банковскими картами.
                        
                        ## Основные возможности:
                        - Аутентификация и авторизация (JWT)
                        - Управление банковскими картами
                        - Переводы между картами
                        - Администрирование пользователей
                        
                        ## Роли:
                        - **USER**: Просмотр карт, переводы между своими картами
                        - **ADMIN**: Полный доступ ко всем функциям
                        """,
        contact = @Contact(
            name = "Bank Support",
            email = "support@bank.com",
            url = "https://bank.com/support"
        ),
        license = @License(
            name = "Apache 2.0",
            url = "http://www.apache.org/licenses/LICENSE-2.0.html"
        ),
        termsOfService = "https://bank.com/terms"
    ),
    servers = {
        @Server(url = "http://localhost:8089", description = "Local Development Server"),
        @Server(url = "https://api.bank.com", description = "Production Server")
    },
    security = {
        @SecurityRequirement(name = "bearerAuth")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer",
    description = "JWT аутентификация",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
