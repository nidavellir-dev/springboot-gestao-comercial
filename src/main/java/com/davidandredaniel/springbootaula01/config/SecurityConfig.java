
package com.davidandredaniel.springbootaula01.config;

import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import com.davidandredaniel.springbootaula01.security.DatabaseJwtAuthenticationConverter;

/**
 * Configura a segurança e a autenticação JWT da aplicação.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Disponibiliza o AuthenticationManager para o processo de login.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    /**
     * Configura as regras de acesso e a autenticação Bearer JWT.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectMapper objectMapper,
            DatabaseJwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Documentação pública da API.
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Endpoints públicos de autenticação e inicialização.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/login",
                                "/usuarios/bootstrap"
                        ).permitAll()

                        // Restantes operações exigem autenticação.
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exceptions -> exceptions

                        // Utilizador não autenticado: 401.
                        .authenticationEntryPoint((request, response, exception) -> {

                            response.setStatus(401);
                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE
                            );
                            response.setCharacterEncoding(
                                    StandardCharsets.UTF_8.name()
                            );

                            response.setHeader(
                                    HttpHeaders.WWW_AUTHENTICATE,
                                    "Bearer"
                            );

                            objectMapper.writeValue(
                                    response.getOutputStream(),
                                    Map.of(
                                            "status", 401,
                                            "error", "Unauthorized",
                                            "mensagem",
                                            "Autenticação necessária ou token inválido."
                                    )
                            );
                        })

                        // Utilizador sem autorização: 403.
                        .accessDeniedHandler((request, response, exception) -> {

                            response.setStatus(403);
                            response.setContentType(
                                    MediaType.APPLICATION_JSON_VALUE
                            );
                            response.setCharacterEncoding(
                                    StandardCharsets.UTF_8.name()
                            );

                            objectMapper.writeValue(
                                    response.getOutputStream(),
                                    Map.of(
                                            "status", 403,
                                            "error", "Forbidden",
                                            "mensagem",
                                            "Não tem permissões para executar esta operação."
                                    )
                            );
                        })
                )

                // Activa a validação de tokens JWT Bearer.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }
}
