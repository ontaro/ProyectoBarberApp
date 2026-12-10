package com.barberapp.barberapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    public static final String[] PUBLIC_URLS = {
        "/", "/nosotros", "/registro", "/login", "/acceso_denegado",
        "/css/**", "/img/**", "/js/**", "/webjars/**"
    };
    public static final String[] CLIENTE_URLS = {
        "/reservar/**", "/mis-citas"
    };
    public static final String[] BARBERO_URLS = {
        "/barbero/**"
    };
    public static final String[] ADMIN_URLS = {
        "/admin/**"
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        SavedRequestAwareAuthenticationSuccessHandler porDefecto =
                new SavedRequestAwareAuthenticationSuccessHandler();
        porDefecto.setDefaultTargetUrl("/");

        AuthenticationSuccessHandler porRol = (request, response, authentication) -> {
            boolean esAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean esBarbero = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_BARBERO"));
            if (esAdmin) {
                response.sendRedirect(request.getContextPath() + "/admin");
            } else if (esBarbero) {
                response.sendRedirect(request.getContextPath() + "/barbero/agenda");
            } else {
                porDefecto.onAuthenticationSuccess(request, response, authentication);
            }
        };

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(CLIENTE_URLS).hasRole("CLIENTE")
                .requestMatchers(BARBERO_URLS).hasRole("BARBERO")
                .requestMatchers(ADMIN_URLS).hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("correo")
                .successHandler(porRol)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll()
            )
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")
            );

        return http.build();
    }
}