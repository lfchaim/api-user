package com.example.apiuser.infrastructure.config;

import com.example.apiuser.application.port.PasswordEncoderPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adaptador que implementa a porta {@link PasswordEncoderPort} delegando para
 * o {@link PasswordEncoder} do Spring Security (configurado como BCrypt).
 */
@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoderPort {

    private final PasswordEncoder passwordEncoder;

    public BCryptPasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String criptografar(String senhaPura) {
        return passwordEncoder.encode(senhaPura);
    }
}
