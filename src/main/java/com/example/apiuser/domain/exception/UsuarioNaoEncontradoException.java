package com.example.apiuser.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um usuario nao e encontrado no repositorio.
 */
public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException(UUID uuid) {
        super("Usuario nao encontrado para o identificador: " + uuid);
    }

    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
