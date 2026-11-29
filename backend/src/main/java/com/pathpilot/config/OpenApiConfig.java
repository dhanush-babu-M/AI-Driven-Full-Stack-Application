package com.pathpilot.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pathPilotOpenApi(AppProperties appProperties) {
        String cookieName = appProperties.jwt() != null ? appProperties.jwt().cookieName() : "pathpilot_token";
        return new OpenAPI()
                .info(new Info()
                        .title(appProperties.name() + " API")
                        .description(appProperties.tagline()
                                + " — Every authenticated endpoint derives user_id strictly from the httpOnly JWT cookie.")
                        .version("v1"))
                .components(new Components()
                        .addSecuritySchemes("cookieAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name(cookieName)
                                .description("Stateless JWT stored in httpOnly cookie")))
                .addSecurityItem(new SecurityRequirement().addList("cookieAuth"));
    }
}
