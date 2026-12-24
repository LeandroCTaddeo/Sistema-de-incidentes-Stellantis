package ar.com.sistemaincidentes.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class IncidentesApiApplication {

    public static void main(String[] args) {
        var app = new SpringApplication(IncidentesApiApplication.class);
        app.addInitializers(context -> {
            var env = context.getEnvironment();
            ar.com.sistemaincidentes.api.security.ConexionSegura.validar(
                    env.getRequiredProperty("spring.datasource.url"));
            for (String key : java.util.List.of("spring.datasource.username", "spring.datasource.password")) {
                if (env.getRequiredProperty(key).isBlank()) throw new IllegalStateException("Falta " + key);
            }
            if (!env.getProperty("api.security.identity-from-principal", Boolean.class, false))
                throw new IllegalStateException("Se requiere identidad autenticada.");
            if (!env.matchesProfiles("corporate")) {
                if (!java.util.Set.of("localhost","127.0.0.1","::1").contains(env.getProperty("server.address"))
                        || env.getProperty("api.security.token", "").isBlank()
                        || env.getProperty("API_INTERNAL_USER", "").isBlank())
                    throw new IllegalStateException("Desarrollo requiere loopback, API_INTERNAL_TOKEN y API_INTERNAL_USER.");
            } else if (!env.getProperty("server.ssl.enabled", Boolean.class, false)
                    || !env.getProperty("OIDC_ISSUER_URI", "").startsWith("https://")
                    || env.getProperty("OIDC_AUDIENCE", "").isBlank()) {
                throw new IllegalStateException("Verificar HTTPS y configuración OIDC.");
            }
        });
        app.run(args);
    }
}
