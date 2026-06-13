package com.example.apiuser.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Record de entrada para atualizacao PARCIAL de usuario (PATCH).
 *
 * <p>Todos os campos sao opcionais (podem ser {@code null}). Apenas os campos
 * informados (nao nulos) serao atualizados. As validacoes de tamanho/formato
 * sao aplicadas somente quando o valor estiver presente.</p>
 *
 * @param login login do usuario (opcional)
 * @param email email do usuario (opcional)
 * @param senha senha em texto puro (opcional)
 */
@Schema(description = "Dados para atualizacao parcial de um usuario (PATCH). Campos nulos sao ignorados.")
public record PatchUserRequest(

        @Schema(description = "Novo login do usuario", example = "joao.silva")
        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
        String login,

        @Schema(description = "Novo email do usuario", example = "joao.silva@email.com")
        @Email(message = "O email deve ter um formato valido")
        @Size(max = 100, message = "O email deve ter no maximo 100 caracteres")
        String email,

        @Schema(description = "Nova senha em texto puro (sera criptografada)", example = "novaSenha123")
        @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres")
        String senha
) {
}
