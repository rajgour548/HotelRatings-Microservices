
package com.raj.user.service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Current user's own profile
                        .requestMatchers("/users/me")
                        .authenticated()

                        // Only admins can read other users
                        .requestMatchers(HttpMethod.GET, "/users/**")
                        .hasAuthority("manage:users")

                        // Management operations
                        .requestMatchers(HttpMethod.PUT, "/users/**")
                        .hasAuthority("manage:users")

                        .requestMatchers(HttpMethod.DELETE, "/users/**")
                        .hasAuthority("manage:users")

                        .requestMatchers(HttpMethod.POST, "/users/**")
                        .hasAuthority("manage:users")

                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                )

                .csrf(csrf -> csrf.disable());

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
