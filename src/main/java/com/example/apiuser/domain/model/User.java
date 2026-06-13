package com.example.apiuser.domain.model;

import java.util.UUID;

/**
 * Entidade de dominio que representa um Usuario.
 *
 * <p>Implementada como um {@code record} do Java 21, sendo imutavel.
 * Esta entidade pertence ao nucleo do dominio e nao possui qualquer
 * dependencia de frameworks de persistencia ou web (Clean Architecture).</p>
 *
 * @param uuid        identificador unico do usuario (chave primaria)
 * @param login       login unico do usuario
 * @param email       email unico do usuario
 * @param senhaCripto senha ja criptografada (hash BCrypt)
 */
public record User(
        UUID uuid,
        String login,
        String email,
        String senhaCripto
) {

    /**
     * Cria uma nova instancia de {@link User} gerando um novo UUID.
     *
     * @param login       login do usuario
     * @param email       email do usuario
     * @param senhaCripto senha ja criptografada
     * @return novo usuario com UUID gerado
     */
    public static User novo(String login, String email, String senhaCripto) {
        return new User(UUID.randomUUID(), login, email, senhaCripto);
    }

    /**
     * Retorna uma copia deste usuario com novos dados, mantendo o mesmo UUID.
     *
     * @param login       novo login
     * @param email       novo email
     * @param senhaCripto nova senha criptografada
     * @return usuario atualizado
     */
    public User comDados(String login, String email, String senhaCripto) {
        return new User(this.uuid, login, email, senhaCripto);
    }
}
