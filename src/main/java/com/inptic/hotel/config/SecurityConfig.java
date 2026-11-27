package com.inptic.hotel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/error").permitAll()
                // Tarifs et paramètres : directeur uniquement
                .requestMatchers("/types-chambre/**", "/saisons/**", "/services/**").hasRole("DIRECTEUR")
                // Liste des chambres en lecture : les 3 rôles
                .requestMatchers(HttpMethod.GET, "/chambres").hasAnyRole("DIRECTEUR", "RECEPTIONNISTE", "GOUVERNANTE")
                // Modification des chambres : directeur et gouvernante
                .requestMatchers("/chambres/**").hasAnyRole("DIRECTEUR", "GOUVERNANTE")
                // Accueil et facturation
                .requestMatchers("/clients/**", "/reservations/**", "/sejours/**", "/factures/**")
                    .hasAnyRole("DIRECTEUR", "RECEPTIONNISTE")
                .requestMatchers("/tableau-de-bord").hasAnyRole("DIRECTEUR", "RECEPTIONNISTE")
                .requestMatchers("/journal").hasRole("DIRECTEUR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(e -> e.accessDeniedPage("/acces-refuse"));

        return http.build();
    }
}