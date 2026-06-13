package com.example.apiuser.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Record de entrada para atualizacao COMPLETA de usuario (PUT).
 *
 * <p>Todos os campos sao obrigatorios pois a atualizacao substitui o recurso
 * por inteiro.</p>
 *
 * @param login login do usuario
 * @param email email do usuario
 * @param senha senha em texto puro
 */
@Schema(description = "Dados para atualizacao completa de um usuario (PUT)")
public record UpdateUserRequest(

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
