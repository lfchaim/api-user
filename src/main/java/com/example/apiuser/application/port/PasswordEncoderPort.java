package com.example.apiuser.application.port;

/**
 * Porta de criptografia de senha.
 *
 * <p>Definida na camada de aplicacao para que os casos de uso nao dependam
 * diretamente do Spring Security. A implementacao concreta (BCrypt) fica na
 * camada de infraestrutura, respeitando a inversao de dependencia.</p>
 */
public interface PasswordEncoderPort {

    /**
     * Criptografa uma senha em texto puro.
     *
     * @param senhaPura senha em texto puro
     * @return hash da senha
     */
    String criptografar(String senhaPura);
}
