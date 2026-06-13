package com.example.apiuser.application.usecase;

import com.example.apiuser.application.dto.CreateUserRequest;
import com.example.apiuser.application.dto.UserResponse;
import com.example.apiuser.application.port.PasswordEncoderPort;
import com.example.apiuser.domain.exception.RecursoDuplicadoException;
import com.example.apiuser.domain.model.User;
import com.example.apiuser.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Caso de uso responsavel pela criacao de um novo usuario.
 *
 * <p>Valida a unicidade de login e email, criptografa a senha e persiste o
 * usuario atraves da porta de repositorio.</p>
 */
@Service
public class CreateUserUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateUserUseCase.class);

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;

    /**
     * Injecao de dependencia exclusivamente via construtor.
     *
     * @param userRepository  porta de persistencia de usuarios
     * @param passwordEncoder porta de criptografia de senha
     */
    public CreateUserUseCase(UserRepository userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Executa a criacao de um usuario.
     *
     * @param request dados do usuario a ser criado
     * @return usuario criado
     * @throws RecursoDuplicadoException se login ou email ja existirem
     */
    public UserResponse executar(CreateUserRequest request) {
        log.info("Iniciando criacao de usuario com login={}", request.login());

        if (userRepository.existePorLogin(request.login())) {
            throw new RecursoDuplicadoException("Ja existe um usuario com o login informado: " + request.login());
        }
        if (userRepository.existePorEmail(request.email())) {
            throw new RecursoDuplicadoException("Ja existe um usuario com o email informado: " + request.email());
        }

        String senhaCripto = passwordEncoder.criptografar(request.senha());
        User novoUsuario = User.novo(request.login(), request.email(), senhaCripto);

        User salvo = userRepository.salvar(novoUsuario);
        log.info("Usuario criado com sucesso. uuid={}", salvo.uuid());

        return UserResponse.de(salvo);
    }
}
