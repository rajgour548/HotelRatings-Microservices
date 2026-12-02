
package com.raj.rating.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Read ratings
                        .requestMatchers(HttpMethod.GET, "/ratings/**")
                        .hasAuthority("read:ratings")

                        // Create ratings
                        .requestMatchers(HttpMethod.POST, "/ratings/**")
                        .hasAuthority("write:ratings")

                        // Delete ratings - Admin only
                        .requestMatchers(HttpMethod.DELETE, "/ratings/**")
                        .hasAuthority("manage:ratings")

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
