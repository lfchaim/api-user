package com.example.apiuser.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracao de seguranca.
 *
 * <p>O Spring Security e utilizado APENAS para disponibilizar o
 * {@link PasswordEncoder} BCrypt. A autenticacao/autorizacao de endpoints
 * NAO e implementada: todas as requisicoes sao liberadas.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Bean do codificador de senha BCrypt.
     *
     * @return instancia de {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Cadeia de filtros de seguranca. Libera todas as rotas (sem autenticacao),
     * pois o requisito e usar o Spring Security somente para hash de senha.
     *
     * @param http objeto de configuracao
     * @return cadeia de filtros configurada
     * @throws Exception em caso de erro de configuracao
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API stateless sem necessidade de CSRF
                .csrf(AbstractHttpConfigurer::disable)
                // Libera todos os endpoints (sem autenticacao/autorizacao)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
