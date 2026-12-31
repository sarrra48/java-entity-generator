package com.javaentitygenerator.history.infrastructure.adapter.out.persistence;

import com.javaentitygenerator.history.application.port.out.HistoryStorageException;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcHistoryRepositoryTest {

    private JdbcHistoryRepository repository;

    @BeforeEach
    void createSchema() throws Exception {
        var h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        applySchema(h2);
        repository = new JdbcHistoryRepository(h2);
    }

    @Test
    void shouldStoreOnceAndListNewestFirst() {
        GenerationRecord older = generation("Client", "2026-12-29T10:00:00Z");
        GenerationRecord newer = generation("Commande", "2026-12-30T10:00:00Z");

        assertTrue(repository.saveIfAbsent(older));
        assertTrue(repository.saveIfAbsent(newer));
        assertFalse(repository.saveIfAbsent(newer));

        assertEquals(List.of(newer, older), repository.findLatest(10));
        assertEquals(older, repository.findById(older.eventId()).orElseThrow());
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldSignalUnavailableStorage() {
        var broken = new JdbcDataSource();
        broken.setURL("jdbc:h2:mem:" + UUID.randomUUID()); // sans table

        assertThrows(HistoryStorageException.class,
                () -> new JdbcHistoryRepository(broken).findLatest(1));
    }

    private static GenerationRecord generation(String name, String date) {
        return new GenerationRecord(
                UUID.randomUUID(), name, "UUID", Instant.parse(date), "SUCCESS");
    }

    private static void applySchema(DataSource dataSource) throws Exception {
        try (InputStream schema =
                     JdbcHistoryRepositoryTest.class.getResourceAsStream("/schema.sql");
             Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            String sql = new String(schema.readAllBytes(), StandardCharsets.UTF_8);
            for (String part : sql.split(";")) {
                if (!part.isBlank()) {
                    statement.execute(part);
                }
            }
        }
    }
}
