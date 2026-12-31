package com.javaentitygenerator.history.infrastructure.adapter.in.rest;

import com.javaentitygenerator.history.application.port.in.QueryHistoryUseCase;
import com.javaentitygenerator.history.application.port.out.HistoryStorageException;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class HistoryController {

    private final QueryHistoryUseCase queryHistory;

    public HistoryController(QueryHistoryUseCase queryHistory) {
        this.queryHistory = queryHistory;
    }

    @GetMapping("/history")
    public List<GenerationRecord> list(@RequestParam(defaultValue = "100") int limit) {
        return queryHistory.latest(limit);
    }

    @GetMapping("/history/{eventId}")
    public ResponseEntity<Object> details(@PathVariable UUID eventId) {
        return queryHistory.findById(eventId)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Génération introuvable"));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @ExceptionHandler(HistoryStorageException.class)
    public ResponseEntity<Object> storageUnavailable() {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Historique momentanément indisponible");
    }

    private static ResponseEntity<Object> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("status", "ERROR", "message", message));
    }
}
