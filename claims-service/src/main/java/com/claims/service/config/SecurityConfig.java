package com.claims.service.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {

        return (request, response, exception) -> {

            response.setStatus(
                HttpServletResponse.SC_UNAUTHORIZED
            );

            response.setContentType("application/json");

            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                """
                {
                    "status": 401,
                    "message": "Authentication required or invalid credentials"
                }
                """
            );
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http
    ) throws Exception {

        http

           .csrf(csrf -> csrf

    .csrfTokenRepository(
        CookieCsrfTokenRepository.withHttpOnlyFalse()
    )

    .csrfTokenRequestHandler(
        csrfTokenRequestHandler()
    )
)

            .sessionManagement(session -> session

                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                .requestMatchers(
                    "/actuator/health",
                    "/api/auth/csrf"
                ).permitAll()

                .requestMatchers(
                    "/api/auth/**"
                ).authenticated()

                .requestMatchers(
                    "/api/policies/my"
                ).hasRole("CLAIMANT")

                .requestMatchers(
                    "/api/staff/**"
                ).hasAnyRole("OFFICER", "MANAGER")

                .requestMatchers(
                    "/api/dashboard/**"
                ).hasAnyRole("OFFICER", "MANAGER")

                .anyRequest().authenticated()
            )

            .exceptionHandling(exceptions -> exceptions

                .authenticationEntryPoint(
                    restAuthenticationEntryPoint()
                )
            )

            .httpBasic(basic -> basic

                .authenticationEntryPoint(
                    restAuthenticationEntryPoint()
                )
            );

        return http.build();
    }

    private CsrfTokenRequestAttributeHandler csrfTokenRequestHandler() {

    CsrfTokenRequestAttributeHandler handler =
        new CsrfTokenRequestAttributeHandler();

    handler.setCsrfRequestAttributeName(null);

    return handler;
}
}