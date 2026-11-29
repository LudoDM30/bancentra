package com.bancentra;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifica che i test utilizzino il database PostgreSQL per i test.
 */
@SpringBootTest
@ActiveProfiles("test")
class DatabaseConnectionTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Verifica il nome del database attualmente utilizzato.
     */
    @Test
    void shouldConnectToTestDatabase() {
        String databaseName = jdbcTemplate.queryForObject("SELECT current_database()", String.class);
        assertEquals("bancentra_test_db", databaseName);
    }
}