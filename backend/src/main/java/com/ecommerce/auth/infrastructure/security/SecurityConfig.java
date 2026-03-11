package com.ecommerce.auth.infrastructure.security;

import com.ecommerce.auth.infrastructure.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/actuator/health", "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.GET, "/users/verify-email").permitAll()
                .requestMatchers(HttpMethod.POST, "/payments/webhook").permitAll()
                .requestMatchers(HttpMethod.GET, "/categories", "/categories/**",
                    "/products", "/products/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> writeError(res, 401,
                    "UNAUTHORIZED", "Autenticação necessária"))
                .accessDeniedHandler((req, res, e) -> writeError(res, 403,
                    "FORBIDDEN", "Acesso negado"))
            )
            .build();
    }

    private void writeError(jakarta.servlet.http.HttpServletResponse res,
                            int status, String code, String message) throws java.io.IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.getWriter().write(
            "{\"code\":\"" + code + "\",\"message\":\"" + message + "\","
            + "\"timestamp\":\"" + java.time.Instant.now() + "\"}"
        );
    }
}
