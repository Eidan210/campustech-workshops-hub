package com.campustech.hub.config;

import com.campustech.hub.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    // Encodes user passwords using BCrypt.
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    // Configures how user credentials are checked during login.
    @Bean
    public AuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService, PasswordEncoder passwordEncoder){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // Manages the user authentication process.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration){
        return configuration.getAuthenticationManager();
    }

    // Configures CORS to allow requests from the frontend.
    @Bean
    public CorsConfigurationSource  corsConfigurationSource(){
        // Creates a new CORS configuration.
        CorsConfiguration configuration = new CorsConfiguration();

        // Defines the allowed frontend origins.
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:3000"
        ));

        // Defines the allowed HTTP methods.
        configuration.setAllowedMethods(List.of(
                "GET","POST","PUT","PATCH","DELETE","OPTIONS"
        ));

        // Defines the allowed request headers.
        configuration.setAllowedHeaders(List.of(
                "Authorization","Content-Type"
        ));
        // Creates the CORS configuration source.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Applies the CORS configuration to all endpoints.
        source.registerCorsConfiguration("/**", configuration);

        // Returns the registered CORS configuration source.
        return source;
    }
}
