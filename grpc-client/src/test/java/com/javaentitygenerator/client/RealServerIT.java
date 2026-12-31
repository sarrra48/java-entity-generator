package com.javaentitygenerator.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Intégration avec un generator-service réellement démarré.
 * Ignoré si GRPC_SERVER_HOST n'est pas défini.
 */
@EnabledIfEnvironmentVariable(named = "GRPC_SERVER_HOST", matches = ".+")
class RealServerIT {

    @Test
    void shouldGenerateThroughTheRealServer() {
        try (var client = new EntityGeneratorClient(
                System.getenv("GRPC_SERVER_HOST"),
                Integer.parseInt(System.getenv("GRPC_SERVER_PORT")),
                Duration.ofSeconds(10))) {

            var response = client.generate(GrpcClientApplication.toRequest(
                    new String[] {"Facture", "Long", "total:BigDecimal"}));

            assertEquals("SUCCESS", response.getStatus());
            assertTrue(response.getGeneratedCode().contains("public class Facture"));
        }
    }
}
