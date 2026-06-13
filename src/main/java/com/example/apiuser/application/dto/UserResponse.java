package com.example.apiuser.application.dto;

import com.example.apiuser.domain.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Record de saida que representa um usuario nas respostas da API.
 *
 * <p>Nao expoe a senha (nem mesmo o hash) por seguranca.</p>
 *
 * @param uuid  identificador unico do usuario
 * @param login login do usuario
 * @param email email do usuario
 */
@Schema(description = "Representacao de um usuario nas respostas da API")
public record UserResponse(

        @Schema(description = "Identificador unico do usuario", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID uuid,

        @Schema(description = "Login do usuario", example = "joao.silva")
        String login,

        @Schema(description = "Email do usuario", example = "joao.silva@email.com")
        String email
) {

    /**
     * Converte uma entidade de dominio {@link User} em {@link UserResponse}.
     *
     * @param user entidade de dominio
     * @return DTO de resposta
     */
    public static UserResponse de(User user) {
        return new UserResponse(user.uuid(), user.login(), user.email());
    }
}
