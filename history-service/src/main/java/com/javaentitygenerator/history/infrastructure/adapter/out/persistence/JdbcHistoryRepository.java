package com.javaentitygenerator.history.infrastructure.adapter.out.persistence;

import com.javaentitygenerator.history.application.port.out.HistoryRepository;
import com.javaentitygenerator.history.application.port.out.HistoryStorageException;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import org.springframework.stereotype.Component;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** La clé primaire sur event_id garantit l'idempotence, même entre plusieurs instances. */
@Component
public class JdbcHistoryRepository implements HistoryRepository {

    private static final String UNIQUE_VIOLATION = "23505";
    private static final String COLUMNS = "event_id, entity_name, id_type, generated_at, status";

    private final DataSource dataSource;

    public JdbcHistoryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean saveIfAbsent(GenerationRecord generation) {
        String sql = "INSERT INTO generation_history (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, generation.eventId());
            statement.setString(2, generation.entityName());
            statement.setString(3, generation.idType());
            statement.setObject(4, generation.generatedAt().atOffset(ZoneOffset.UTC));
            statement.setString(5, generation.status());
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
                return false;
            }
            // Classe 22 : donnée refusée par la base, réessayer ne servirait à rien.
            if (e.getSQLState() != null && e.getSQLState().startsWith("22")) {
                throw new IllegalArgumentException("Donnée refusée par la base", e);
            }
            throw new HistoryStorageException("Enregistrement impossible", e);
        }
    }

    @Override
    public List<GenerationRecord> findLatest(int limit) {
        return query("SELECT " + COLUMNS
                + " FROM generation_history ORDER BY generated_at DESC, event_id LIMIT ?", limit);
    }

    @Override
    public Optional<GenerationRecord> findById(UUID eventId) {
        return query("SELECT " + COLUMNS + " FROM generation_history WHERE event_id = ?", eventId)
                .stream()
                .findFirst();
    }

    private List<GenerationRecord> query(String sql, Object parameter) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, parameter);
            try (ResultSet rows = statement.executeQuery()) {
                List<GenerationRecord> result = new ArrayList<>();
                while (rows.next()) {
                    result.add(new GenerationRecord(
                            rows.getObject("event_id", UUID.class),
                            rows.getString("entity_name"),
                            rows.getString("id_type"),
                            rows.getObject("generated_at", OffsetDateTime.class).toInstant(),
                            rows.getString("status")));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new HistoryStorageException("Lecture de l'historique impossible", e);
        }
    }
}
