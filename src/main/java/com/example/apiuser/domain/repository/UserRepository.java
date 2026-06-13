package com.example.apiuser.domain.repository;

import com.example.apiuser.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta (interface) de persistencia de usuarios.
 *
 * <p>Faz parte da camada de dominio e define o contrato que a infraestrutura
 * deve implementar. Seguindo o principio da inversao de dependencia da
 * Clean Architecture, o dominio nao conhece detalhes de como os dados sao
 * armazenados (JDBC, PostgreSQL, etc.).</p>
 */
public interface UserRepository {

    /**
     * Persiste um novo usuario.
     *
     * @param user usuario a ser salvo
     * @return usuario salvo
     */
    User salvar(User user);

    /**
     * Atualiza um usuario existente.
     *
     * @param user usuario com os dados atualizados
     * @return usuario atualizado
     */
    User atualizar(User user);

    /**
     * Busca um usuario pelo seu identificador unico.
     *
     * @param uuid identificador do usuario
     * @return {@link Optional} contendo o usuario, se encontrado
     */
    Optional<User> buscarPorId(UUID uuid);

    /**
     * Lista todos os usuarios cadastrados.
     *
     * @return lista de usuarios
     */
    List<User> listarTodos();

    /**
     * Remove um usuario pelo seu identificador.
     *
     * @param uuid identificador do usuario
     */
    void deletar(UUID uuid);

    /**
     * Verifica se existe usuario com o identificador informado.
     *
     * @param uuid identificador do usuario
     * @return {@code true} se existir
     */
    boolean existePorId(UUID uuid);

    /**
     * Verifica se existe usuario com o login informado.
     *
     * @param login login a verificar
     * @return {@code true} se existir
     */
    boolean existePorLogin(String login);

    /**
     * Verifica se existe usuario com o email informado.
     *
     * @param email email a verificar
     * @return {@code true} se existir
     */
    boolean existePorEmail(String email);
}
