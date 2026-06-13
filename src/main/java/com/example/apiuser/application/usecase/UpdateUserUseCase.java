package com.example.apiuser.application.usecase;

import com.example.apiuser.application.dto.PatchUserRequest;
import com.example.apiuser.application.dto.UpdateUserRequest;
import com.example.apiuser.application.dto.UserResponse;
import com.example.apiuser.application.port.PasswordEncoderPort;
import com.example.apiuser.domain.exception.RecursoDuplicadoException;
import com.example.apiuser.domain.exception.UsuarioNaoEncontradoException;
import com.example.apiuser.domain.model.User;
import com.example.apiuser.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso responsavel pela atualizacao completa (PUT) e parcial (PATCH)
 * de usuarios.
 */
@Service
public class UpdateUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateUserUseCase.class);

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public UpdateUserUseCase(UserRepository userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Atualiza completamente um usuario (PUT). Todos os campos sao substituidos.
     *
     * @param uuid    identificador do usuario
     * @param request novos dados
     * @return usuario atualizado
     */
    public UserResponse atualizarCompleto(UUID uuid, UpdateUserRequest request) {
        log.info("Atualizacao completa do usuario uuid={}", uuid);

        User existente = userRepository.buscarPorId(uuid)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(uuid));

        validarUnicidadeLogin(request.login(), existente);
        validarUnicidadeEmail(request.email(), existente);

        String senhaCripto = passwordEncoder.criptografar(request.senha());
        User atualizado = existente.comDados(request.login(), request.email(), senhaCripto);

        User salvo = userRepository.atualizar(atualizado);
        log.info("Usuario atualizado (PUT) com sucesso. uuid={}", salvo.uuid());

        return UserResponse.de(salvo);
    }

    /**
     * Atualiza parcialmente um usuario (PATCH). Apenas campos nao nulos sao alterados.
     *
     * @param uuid    identificador do usuario
     * @param request dados parciais
     * @return usuario atualizado
     */
    public UserResponse atualizarParcial(UUID uuid, PatchUserRequest request) {
        log.info("Atualizacao parcial do usuario uuid={}", uuid);

        User existente = userRepository.buscarPorId(uuid)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(uuid));

        String novoLogin = existente.login();
        if (request.login() != null) {
            validarUnicidadeLogin(request.login(), existente);
            novoLogin = request.login();
        }

        String novoEmail = existente.email();
        if (request.email() != null) {
            validarUnicidadeEmail(request.email(), existente);
            novoEmail = request.email();
        }

        String novaSenhaCripto = existente.senhaCripto();
        if (request.senha() != null) {
            novaSenhaCripto = passwordEncoder.criptografar(request.senha());
        }

        User atualizado = existente.comDados(novoLogin, novoEmail, novaSenhaCripto);
        User salvo = userRepository.atualizar(atualizado);
        log.info("Usuario atualizado (PATCH) com sucesso. uuid={}", salvo.uuid());

        return UserResponse.de(salvo);
    }

    private void validarUnicidadeLogin(String login, User existente) {
        if (!login.equals(existente.login()) && userRepository.existePorLogin(login)) {
            throw new RecursoDuplicadoException("Ja existe um usuario com o login informado: " + login);
        }
    }

    private void validarUnicidadeEmail(String email, User existente) {
        if (!email.equals(existente.email()) && userRepository.existePorEmail(email)) {
            throw new RecursoDuplicadoException("Ja existe um usuario com o email informado: " + email);
        }
    }
}
