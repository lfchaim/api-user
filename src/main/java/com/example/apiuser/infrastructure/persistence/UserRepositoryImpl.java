package com.example.apiuser.infrastructure.persistence;

import com.example.apiuser.domain.model.User;
import com.example.apiuser.domain.repository.UserRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa a porta {@link UserRepository}
 * utilizando JDBC puro (Spring {@link JdbcTemplate}).
 *
 * <p>Nao utiliza JPA/Hibernate, conforme requisito do projeto.</p>
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;
    private final UserRowMapper rowMapper = new UserRowMapper();

    public UserRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User salvar(User user) {
        String sql = "INSERT INTO users (uuid, login, email, senha_cripto) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.uuid(), user.login(), user.email(), user.senhaCripto());
        return user;
    }

    @Override
    public User atualizar(User user) {
        String sql = "UPDATE users SET login = ?, email = ?, senha_cripto = ? WHERE uuid = ?";
        jdbcTemplate.update(sql, user.login(), user.email(), user.senhaCripto(), user.uuid());
        return user;
    }

    @Override
    public Optional<User> buscarPorId(UUID uuid) {
        String sql = "SELECT uuid, login, email, senha_cripto FROM users WHERE uuid = ?";
        try {
            User user = jdbcTemplate.queryForObject(sql, rowMapper, uuid);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> listarTodos() {
        String sql = "SELECT uuid, login, email, senha_cripto FROM users ORDER BY login";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public void deletar(UUID uuid) {
        String sql = "DELETE FROM users WHERE uuid = ?";
        jdbcTemplate.update(sql, uuid);
    }

    @Override
    public boolean existePorId(UUID uuid) {
        String sql = "SELECT COUNT(1) FROM users WHERE uuid = ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, uuid);
        return total != null && total > 0;
    }

    @Override
    public boolean existePorLogin(String login) {
        String sql = "SELECT COUNT(1) FROM users WHERE login = ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, login);
        return total != null && total > 0;
    }

    @Override
    public boolean existePorEmail(String email) {
        String sql = "SELECT COUNT(1) FROM users WHERE email = ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return total != null && total > 0;
    }
}
