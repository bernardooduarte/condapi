package com.example.condapi.config;

import com.example.condapi.security.JwtAuthFilter;
import com.example.condapi.security.JwtService;
import com.example.condapi.service.UsuarioService;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                            UsuarioService usuarioService) {
        return http
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(
                                "/api/v1/encomendas/**",
                                "/api/v1/moradores/**").hasRole("ADMIN")
                        .requestMatchers(
                                "/api/v1/areasComuns/**",
                                "/api/v1/blocos/**",
                                "/api/v1/condominios/**",
                                "/api/v1/funcionarios/**",
                                "/api/v1/moradoresUnidades/**",
                                "/api/v1/obras/**",
                                "/api/v1/porteiros/**",
                                "/api/v1/prestadoresServicos/**",
                                "/api/v1/requisicoesObras/**",
                                "/api/v1/reservas/**",
                                "/api/v1/unidades/**",
                                "/api/v1/veiculos/**",
                                "/api/v1/usuarios/**").permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtAuthFilter(jwtService, usuarioService),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
