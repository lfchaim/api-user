package com.example.apiuser.application.usecase;

import com.example.apiuser.application.dto.UserResponse;
import com.example.apiuser.domain.exception.UsuarioNaoEncontradoException;
import com.example.apiuser.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso responsavel pela consulta de usuarios (por id e listagem).
 */
@Service
public class GetUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetUserUseCase.class);

    private final UserRepository userRepository;

    public GetUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Busca um usuario pelo identificador.
     *
     * @param uuid identificador do usuario
     * @return usuario encontrado
     * @throws UsuarioNaoEncontradoException se nao existir
     */
    public UserResponse buscarPorId(UUID uuid) {
        log.info("Buscando usuario por id={}", uuid);
        return userRepository.buscarPorId(uuid)
                .map(UserResponse::de)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(uuid));
    }

    /**
     * Lista todos os usuarios.
     *
     * @return lista de usuarios
     */
    public List<UserResponse> listarTodos() {
        log.info("Listando todos os usuarios");
        return userRepository.listarTodos().stream()
                .map(UserResponse::de)
                .toList();
    }
}
