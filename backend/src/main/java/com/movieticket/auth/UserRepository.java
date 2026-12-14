package com.movieticket.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {
    private static final RowMapper<UserRecord> USER_MAPPER = (result, rowNumber) ->
            new UserRecord(result.getObject("id", UUID.class), result.getString("name"),
                    result.getString("email"), result.getString("password_hash"));

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UserRecord> findByEmail(String email) {
        return jdbc.query("SELECT id, name, email, password_hash FROM users WHERE email = ?",
                USER_MAPPER, email).stream().findFirst();
    }

    public UserRecord create(String name, String email, String passwordHash) {
        return jdbc.queryForObject("""
                INSERT INTO users (id, name, email, password_hash)
                VALUES (?, ?, ?, ?)
                RETURNING id, name, email, password_hash
                """, USER_MAPPER, UUID.randomUUID(), name, email, passwordHash);
    }
}
