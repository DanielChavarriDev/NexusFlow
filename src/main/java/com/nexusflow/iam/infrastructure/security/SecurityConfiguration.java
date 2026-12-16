
package com.nexusflow.iam.infrastructure.security;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfiguration(
                        JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http
                                .csrf(AbstractHttpConfigurer::disable)
                                .formLogin(AbstractHttpConfigurer::disable)
                                .httpBasic(AbstractHttpConfigurer::disable)
                                .logout(AbstractHttpConfigurer::disable)

                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                .authorizeHttpRequests(auth -> auth

                                                // Autenticación pública.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/auth/login")
                                                .permitAll()

                                                // Registro público de usuarios.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/users")
                                                .hasAuthority("IAM.USER_CREATE")

                                                // Documentación Swagger.
                                                .requestMatchers(
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/**",
                                                                "/v3/api-docs/**",
                                                                "/v3/api-docs.yaml")
                                                .permitAll()

                                                // Gestión de empresas.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/companies")
                                                .hasAuthority("IAM.COMPANY_CREATE")

                                                // Creación de membresías.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/memberships")
                                                .hasAuthority("IAM.MEMBERSHIP_CREATE")

                                                // Activación de membresías.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/memberships/*/activate")
                                                .hasAuthority("IAM.MEMBERSHIP_ACTIVATE")

                                                // Desactivación de membresías.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/memberships/*/deactivate")
                                                .hasAuthority("IAM.MEMBERSHIP_DEACTIVATE")

                                                // Asignación de roles.
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/v1/iam/memberships/*/roles/*")
                                                .hasAuthority("IAM.ROLE_ASSIGN")

                                                // Consulta de membresías.
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/iam/memberships/**")
                                                .hasAuthority("IAM.MEMBERSHIP_READ")

                                                // Consulta de usuarios.
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/iam/users",
                                                                "/api/v1/iam/users/*")
                                                .hasAuthority("IAM.USER_READ")

                                                // Consulta de roles.
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/iam/roles",
                                                                "/api/v1/iam/roles/*")
                                                .hasAuthority("IAM.ROLE_READ")

                                                // Consulta de permisos.
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/iam/permissions",
                                                                "/api/v1/iam/permissions/*")
                                                .hasAuthority("IAM.ROLE_READ")

                                                // Actualización del perfil propio.
                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/v1/iam/users/*")
                                                .authenticated()

                                                // Activación global de cuentas.
                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/v1/iam/users/*/activate")
                                                .hasAuthority("IAM.USER_ACTIVATE")

                                                // Desactivación global de cuentas.
                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/v1/iam/users/*/deactivate")
                                                .hasAuthority("IAM.USER_DEACTIVATE")

                                                // Bloqueo global de cuentas.
                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/v1/iam/users/*/block")
                                                .hasAuthority("IAM.USER_BLOCK")

                                                // Desbloqueo global de cuentas.
                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/v1/iam/users/*/unblock")
                                                .hasAuthority("IAM.USER_UNBLOCK")

                                                // Denegación por defecto.
                                                .anyRequest().denyAll())

                                .exceptionHandling(exceptions -> exceptions

                                                // No autenticado: 401.
                                                .authenticationEntryPoint((request, response, exception) -> {
                                                        response.sendError(
                                                                        HttpServletResponse.SC_UNAUTHORIZED,
                                                                        "Unauthorized");
                                                })

                                                // Autenticado sin permiso: 403.
                                                .accessDeniedHandler((request, response, exception) -> {
                                                        response.sendError(
                                                                        HttpServletResponse.SC_FORBIDDEN,
                                                                        "Forbidden");
                                                }))

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}