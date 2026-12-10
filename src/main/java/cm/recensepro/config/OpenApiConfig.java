package cm.recensepro.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI recenseProOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Recense Pro — BUCREP")
                        .version("1.0.0")
                        .description("API REST permettant aux citoyens camerounais de se recenser en ligne "
                                + "en renseignant leurs informations personnelles et leur lieu de résidence "
                                + "(région, département, arrondissement, quartier).")
                        .contact(new Contact()
                                .name("Équipe Backend Recense Pro — BUCREP")
                                .email("contact@recensepro.cm")
                                .url("https://recensepro.cm"))
                        .license(new License()
                                .name("Usage pédagogique — TP Spring Boot")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
