package com.inventario.seguridad;

import com.inventario.domain.Ruta;
import com.inventario.repository.RutaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            RutaRepository rutaRepository) throws Exception {

        var rutas = rutaRepository.findAll();

        http.authorizeHttpRequests(auth -> {

            auth.requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/fonts/**",
                    "/webjars/**",
                    "/favicon.ico",
                    "/error",
                    "/login",
                    "/registro",
                    "/registro/**"
            ).permitAll();

            for (Ruta r : rutas) {
                auth.requestMatchers(r.getPatron())
                        .hasRole(r.getRol().getNombre());
            }

            auth.anyRequest().authenticated();

        })
        .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
        )
        .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
        );

        return http.build();
    }
}