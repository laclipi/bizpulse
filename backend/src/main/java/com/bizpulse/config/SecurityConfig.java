
package com.bizpulse.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import com.bizpulse.tenant.BusinessContextFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        BusinessContextFilter businessContextFilter) throws Exception {

                return http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/auth/register",
                                                                "/api/v1/auth/login")
                                                .permitAll()
                                                .anyRequest().authenticated())
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> {
                                                }))
                                .addFilterAfter(
                                                businessContextFilter,
                                                BearerTokenAuthenticationFilter.class)
                                .build();
        }

        /**
         * Evita que Spring Boot registre el filtro también como filtro
         * servlet global. Solo debe ejecutarse dentro de Spring Security.
         */
        @Bean
        public FilterRegistrationBean<BusinessContextFilter> businessContextFilterRegistration(
                        BusinessContextFilter filter) {

                FilterRegistrationBean<BusinessContextFilter> registration = new FilterRegistrationBean<>(filter);

                registration.setEnabled(false);
                return registration;
        }
}
