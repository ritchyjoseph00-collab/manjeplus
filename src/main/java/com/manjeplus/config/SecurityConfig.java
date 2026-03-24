package com.manjeplus.config;

import com.manjeplus.security.CustomUserDetailsService;
import com.manjeplus.security.jwt.JwtAuthEntryPoint;
import com.manjeplus.security.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthEntryPoint jwtAuthEntryPoint;

    @Autowired
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomUserDetailsService userDetailsService,
                          JwtAuthEntryPoint jwtAuthEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
        this.jwtAuthEntryPoint = jwtAuthEntryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // IMPORTANT: retourne du JSON au lieu de HTML pour les erreurs auth
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthEntryPoint)
                .accessDeniedHandler((request, response, denied) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(403);
                    response.getWriter().write(
                        "{\"success\":false,\"message\":\"Acces refuse. Role insuffisant.\"}");
                })
            )

            .authorizeHttpRequests(auth -> auth
                // === PUBLICS ===
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/restaurants/**").permitAll()
                .requestMatchers("/api/payment/callback", "/api/payment/thankyou").permitAll()
                .requestMatchers("/api/payment/simulate/**").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .requestMatchers("/*.html", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/uploads/**", "/static/**").permitAll()
                .requestMatchers("/", "/index.html").permitAll()

                // === UPLOAD D'IMAGES (tout utilisateur connecte peut uploader) ===
                // NOUVEAU: endpoint pour televersement d'images
                .requestMatchers("/api/upload/**").authenticated()

                // === ADMIN ===
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // === RESTAURANT ===
                .requestMatchers("/api/restaurant/**").hasRole("RESTAURANT")

                // === LIVREUR ===
                .requestMatchers("/api/delivery/available").hasRole("DELIVERY")
                .requestMatchers("/api/delivery/accept/**").hasRole("DELIVERY")
                .requestMatchers("/api/delivery/history").hasRole("DELIVERY")
                .requestMatchers("/api/delivery/*/picked-up").hasRole("DELIVERY")
                .requestMatchers("/api/delivery/*/delivered").hasRole("DELIVERY")
                .requestMatchers("/api/delivery/*/location").hasRole("DELIVERY")

                // === CLIENT ===
                .requestMatchers("/api/orders/**").hasRole("CLIENT")
                .requestMatchers("/api/payment/initiate/**").hasRole("CLIENT")
                .requestMatchers("/api/payment/status/**").hasRole("CLIENT")
                .requestMatchers("/api/delivery/track/**").authenticated()

                // === TOUT LE RESTE ===
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
