package com.example.apiuser.infrastructure.web;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Record que representa uma resposta de erro padronizada da API.
 *
 * @param timestamp   momento em que o erro ocorreu
 * @param status      codigo HTTP
 * @param erro        descricao curta do status HTTP
 * @param mensagem    mensagem detalhada do erro
 * @param caminho     caminho (URI) da requisicao
 * @param detalhes    lista opcional de detalhes (ex.: erros de validacao por campo)
 */
@Schema(description = "Resposta de erro padronizada")
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<String> detalhes
) {

    public static ErrorResponse de(int status, String erro, String mensagem, String caminho) {
        return new ErrorResponse(OffsetDateTime.now(), status, erro, mensagem, caminho, null);
    }

    public static ErrorResponse de(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        return new ErrorResponse(OffsetDateTime.now(), status, erro, mensagem, caminho, detalhes);
    }
}
