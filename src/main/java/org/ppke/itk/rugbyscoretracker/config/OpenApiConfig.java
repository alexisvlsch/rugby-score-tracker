package org.ppke.itk.rugbyscoretracker.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Adds an "Authorize" button to Swagger UI so secured endpoints can be tried with Basic Auth. */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Rugby Score Tracker API", version = "1.0",
                description = "Top 14 fixtures, results, standings and rosters"),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {
}
