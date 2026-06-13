package com.example.apiuser.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Record de entrada para criacao de usuario.
 *
 * <p>Contem as validacoes de Bean Validation aplicadas aos dados recebidos.</p>
 *
 * @param login login do usuario (obrigatorio, entre 3 e 50 caracteres)
 * @param email email do usuario (obrigatorio, formato valido)
 * @param senha senha em texto puro (obrigatoria, entre 6 e 100 caracteres)
 */
@Schema(description = "Dados necessarios para criar um novo usuario")
public record CreateUserRequest(

        @Schema(description = "Login unico do usuario", example = "joao.silva")
        @NotBlank(message = "O login e obrigatorio")
        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
        String login,

        @Schema(description = "Email unico do usuario", example = "joao.silva@email.com")
        @NotBlank(message = "O email e obrigatorio")
        @Email(message = "O email deve ter um formato valido")
        @Size(max = 100, message = "O email deve ter no maximo 100 caracteres")
        String email,

        @Schema(description = "Senha em texto puro (sera criptografada)", example = "senhaSegura123")
        @NotBlank(message = "A senha e obrigatoria")
        @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres")
        String senha
) {
}
