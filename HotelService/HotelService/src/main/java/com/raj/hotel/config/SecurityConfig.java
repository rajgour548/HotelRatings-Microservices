
package com.raj.hotel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Read hotel operations
                        .requestMatchers(HttpMethod.GET, "/hotels/**")
                        .hasAuthority("read:hotels")

                        // Write hotel operations
                        .requestMatchers(HttpMethod.POST, "/hotels/**")
                        .hasAuthority("write:hotels")

                        .requestMatchers(HttpMethod.PUT, "/hotels/**")
                        .hasAuthority("write:hotels")

                        .requestMatchers(HttpMethod.DELETE, "/hotels/**")
                        .hasAuthority("write:hotels")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                new Auth0JwtAuthoritiesConverter()
        );

        return converter;
    }
}
