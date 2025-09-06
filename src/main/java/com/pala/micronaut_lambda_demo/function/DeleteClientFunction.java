package com.pala.micronaut_lambda_demo.function;

import com.pala.micronaut_lambda_demo.service.ClientService;
import io.micronaut.function.aws.MicronautRequestHandler;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

@Singleton
public class DeleteClientFunction extends MicronautRequestHandler<Map<String, Object>, Map<String, Object>> {

    private static final Logger LOG = LoggerFactory.getLogger(DeleteClientFunction.class);

    @Inject
    private ClientService clientService;

    @Inject
    private ObjectMapper jsonMapper;

    @Override
    public Map<String, Object> execute(Map<String, Object> input) {
        LOG.info("DeleteClientFunction invoked with input: {}", input);

        try {
            // Extract the client ID from path parameters
            Map<String, Object> pathParameters = (Map<String, Object>) input.get("pathParameters");
            if (pathParameters == null || !pathParameters.containsKey("id")) {
                return createErrorResponse(400, "MISSING_PARAMETER", "Client ID is required");
            }

            String clientId = (String) pathParameters.get("id");
            if (clientId == null || clientId.trim().isEmpty()) {
                return createErrorResponse(400, "INVALID_PARAMETER", "Client ID cannot be empty");
            }

            // Delete the client
            clientService.deleteClient(clientId);
            
            LOG.info("Successfully deleted client with id: {}", clientId);
            
            return createSuccessResponse(204, null);
            
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid request: {}", e.getMessage());
            return createErrorResponse(404, "CLIENT_NOT_FOUND", e.getMessage());
        } catch (Exception e) {
            LOG.error("Unexpected error deleting client", e);
            return createErrorResponse(500, "INTERNAL_ERROR", "Failed to delete client");
        }
    }

    private Map<String, Object> createSuccessResponse(int statusCode, Object body) {
        Map<String, Object> response = Map.of(
            "statusCode", statusCode,
            "headers", Map.of(
                "Content-Type", "application/json",
                "Access-Control-Allow-Origin", "*"
            )
        );

        // For 204 No Content, don't include a body
        if (statusCode == 204) {
            return response;
        }

        try {
            return Map.of(
                "statusCode", statusCode,
                "headers", Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ),
                "body", jsonMapper.writeValueAsString(body)
            );
        } catch (IOException e) {
            LOG.error("Failed to serialize response", e);
            return createErrorResponse(500, "SERIALIZATION_ERROR", "Failed to serialize response");
        }
    }

    private Map<String, Object> createErrorResponse(int statusCode, String errorCode, String message) {
        Map<String, Object> error = Map.of(
            "error", Map.of(
                "code", errorCode,
                "message", message,
                "status", statusCode,
                "timestamp", java.time.Instant.now().toString()
            )
        );

        try {
            return Map.of(
                "statusCode", statusCode,
                "headers", Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ),
                "body", jsonMapper.writeValueAsString(error)
            );
        } catch (IOException e) {
            // Fallback to simple string response if JSON serialization fails
            return Map.of(
                "statusCode", 500,
                "headers", Map.of("Content-Type", "text/plain"),
                "body", "Internal server error"
            );
        }
    }
}
