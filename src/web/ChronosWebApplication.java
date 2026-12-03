package web;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {"web.controller", "web.renderer", "web.config", "web.security", "services", "models"})
public class ChronosWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChronosWebApplication.class, args);
    }

    @Bean
    public CommandLineRunner deploymentReadiness() {
        return args -> {
            boolean clustered = Boolean.parseBoolean(System.getenv("APP_CLUSTERED"));
            if (clustered) {
                System.out.println("⚠ WARNING: APP_CLUSTERED=true but application state is held in per-instance memory. "
                    + "Horizontal scaling without an externalized state store will cause data divergence between instances. "
                    + "Run a single instance or externalize sessions/tasks/pomodoros to a shared store.");
            } else {
                System.out.println("ℹ Deployment mode: single-instance (in-memory state). "
                    + "Set APP_CLUSTERED=true only after externalizing state to a shared store.");
            }

            String registrationPrefix = "spring.security.oauth2.client.registration.";
            boolean hasProvider = false;
            for (String provider : new String[]{"google", "github", "apple", "discord", "slack"}) {
                if (System.getenv(registrationPrefix + provider + ".client-id") != null
                    || System.getProperty(registrationPrefix + provider + ".client-id") != null) {
                    hasProvider = true;
                    break;
                }
            }
            if (!hasProvider) {
                System.out.println("⚠ WARNING: No OAuth2 client registration properties detected. "
                    + "OAuth2 login will not function until spring.security.oauth2.client.registration.*.client-id "
                    + "and *.client-secret are configured.");
            }
        };
    }
}
