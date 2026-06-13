package com.example.apiuser.application.usecase;

import com.example.apiuser.domain.exception.UsuarioNaoEncontradoException;
import com.example.apiuser.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso responsavel pela remocao de um usuario.
 */
@Service
public class DeleteUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(DeleteUserUseCase.class);

    private final UserRepository userRepository;

    public DeleteUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Remove um usuario pelo identificador.
     *
     * @param uuid identificador do usuario
     * @throws UsuarioNaoEncontradoException se o usuario nao existir
     */
    public void executar(UUID uuid) {
        log.info("Removendo usuario uuid={}", uuid);

        if (!userRepository.existePorId(uuid)) {
            throw new UsuarioNaoEncontradoException(uuid);
        }

        userRepository.deletar(uuid);
        log.info("Usuario removido com sucesso. uuid={}", uuid);
    }
}
