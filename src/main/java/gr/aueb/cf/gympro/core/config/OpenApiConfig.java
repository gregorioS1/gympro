package gr.aueb.cf.gympro.core.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Ρυθμίσεις της τεκμηρίωσης Swagger / OpenAPI.
 * <p>
 * Ορίζει το σχήμα ασφαλείας "bearerAuth" (JWT), ώστε να εμφανιστεί το κουμπί
 * «Authorize» στο Swagger UI. Μόλις βάλουμε εκεί το token, το Swagger το στέλνει
 * αυτόματα σε κάθε αίτημα ως header: Authorization: Bearer &lt;token&gt;
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "GymPro API",
                version = "1.0",
                description = "REST API για τη διαχείριση γυμναστηρίου: συνδρομές, μαθήματα, κρατήσεις"
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}