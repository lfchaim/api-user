package com.example.apiuser.infrastructure.persistence;

import com.example.apiuser.domain.model.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Mapeia uma linha do {@link ResultSet} da tabela {@code users} para a
 * entidade de dominio {@link User}.
 */
public class UserRowMapper implements RowMapper<User> {

    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new User(
                rs.getObject("uuid", UUID.class),
                rs.getString("login"),
                rs.getString("email"),
                rs.getString("senha_cripto")
        );
    }
}
