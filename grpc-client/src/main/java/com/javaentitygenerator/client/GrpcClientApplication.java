package com.javaentitygenerator.client;

import com.javaentitygenerator.grpc.FieldDefinition;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;

import io.grpc.StatusRuntimeException;

import java.io.PrintStream;
import java.time.Duration;
import java.util.Map;

/**
 * Usage : {@code java -jar grpc-client.jar [NomEntity TypeId [attribut:Type ...]]}
 * Sans argument, une Entity de démonstration est envoyée.
 * Code de sortie : 0 succès, 1 erreur gRPC, 2 configuration ou arguments invalides.
 */
public final class GrpcClientApplication {

    private static final String[] DEMO =
            {"Commande", "UUID", "reference:String", "montant:BigDecimal"};

    private GrpcClientApplication() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.getenv(), System.out, System.err));
    }

    static int run(String[] args, Map<String, String> env, PrintStream out, PrintStream err) {
        String host;
        int port;
        Duration timeout;
        GenerateEntityRequest request;
        try {
            host = required(env, "GRPC_SERVER_HOST");
            port = Integer.parseInt(required(env, "GRPC_SERVER_PORT"));
            timeout = Duration.ofSeconds(
                    Long.parseLong(env.getOrDefault("GRPC_TIMEOUT_SECONDS", "5")));
            request = toRequest(args.length == 0 ? DEMO : args);
        } catch (IllegalArgumentException e) {
            err.println("Erreur : " + e.getMessage());
            err.println("Usage : GRPC_SERVER_HOST=... GRPC_SERVER_PORT=... "
                    + "java -jar grpc-client.jar [NomEntity TypeId [attribut:Type ...]]");
            return 2;
        }

        try (var client = new EntityGeneratorClient(host, port, timeout)) {
            out.printf("Demande de génération de %s vers %s:%d%n",
                    request.getEntityName(), host, port);
            GenerateEntityResponse response = client.generate(request);
            out.printf("Réponse : %s (%s)%n%n%s%n",
                    response.getStatus(), response.getEntityName(), response.getGeneratedCode());
            return 0;
        } catch (StatusRuntimeException e) {
            err.println(describe(e));
            return 1;
        }
    }

    static GenerateEntityRequest toRequest(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Le nom et le type d'identifiant sont requis");
        }
        var request = GenerateEntityRequest.newBuilder()
                .setEntityName(args[0])
                .setIdType(args[1]);
        for (int i = 2; i < args.length; i++) {
            String[] parts = args[i].split(":", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Attribut attendu sous la forme nom:Type : " + args[i]);
            }
            request.addFields(FieldDefinition.newBuilder().setName(parts[0]).setType(parts[1]));
        }
        return request.build();
    }

    private static String describe(StatusRuntimeException e) {
        String prefix = switch (e.getStatus().getCode()) {
            case UNAVAILABLE -> "Serveur gRPC injoignable";
            case DEADLINE_EXCEEDED -> "Délai d'attente dépassé";
            case INVALID_ARGUMENT -> "Demande refusée";
            default -> "Erreur gRPC";
        };
        return "%s [%s] %s".formatted(prefix, e.getStatus().getCode(),
                e.getStatus().getDescription() == null ? "" : e.getStatus().getDescription());
    }

    private static String required(Map<String, String> env, String name) {
        String value = env.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("La variable d'environnement " + name + " est requise");
        }
        return value;
    }
}
