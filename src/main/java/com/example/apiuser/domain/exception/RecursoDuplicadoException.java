package com.example.apiuser.domain.exception;

/**
 * Excecao lancada quando se tenta criar/atualizar um usuario com login
 * ou email que ja existe (violacao de unicidade).
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
