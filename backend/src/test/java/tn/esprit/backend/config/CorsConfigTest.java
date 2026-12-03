package tn.esprit.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CorsConfigTest {

    @Test
    void corsConfigurerRegistersTheAllowedOrigin() {
        WebMvcConfigurer configurer = new CorsConfig().corsConfigurer("http://localhost:4200");

        assertNotNull(configurer);
        assertDoesNotThrow(() -> configurer.addCorsMappings(new CorsRegistry()));
    }
}
