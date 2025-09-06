package com.pala.micronaut_lambda_demo.function;

import com.pala.micronaut_lambda_demo.model.Client;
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
public class UpdateClientFunction extends MicronautRequestHandler<Map<String, Object>, Map<String, Object>> {

    private static final Logger LOG = LoggerFactory.getLogger(UpdateClientFunction.class);

    @Inject
    private ClientService clientService;

    @Inject
    private ObjectMapper jsonMapper;

    @Override
    public Map<String, Object> execute(Map<String, Object> input) {
        LOG.info("UpdateClientFunction invoked with input: {}", input);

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

            // Extract the body from the API Gateway event
            String body = (String) input.get("body");
            if (body == null || body.trim().isEmpty()) {
                return createErrorResponse(400, "INVALID_INPUT", "Request body is required");
            }

            // Parse the client from JSON
            Client client = jsonMapper.readValue(body, Client.class);
            
            // Update the client
            Client updatedClient = clientService.updateClient(clientId, client);
            
            LOG.info("Successfully updated client with id: {}", clientId);
            
            return createSuccessResponse(200, updatedClient);
            
        } catch (IOException e) {
            LOG.error("Failed to parse request body", e);
            return createErrorResponse(400, "INVALID_JSON", "Invalid JSON in request body");
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid request: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return createErrorResponse(404, "CLIENT_NOT_FOUND", e.getMessage());
            } else {
                return createErrorResponse(400, "VALIDATION_ERROR", e.getMessage());
            }
        } catch (Exception e) {
            LOG.error("Unexpected error updating client", e);
            return createErrorResponse(500, "INTERNAL_ERROR", "Failed to update client");
        }
    }

    private Map<String, Object> createSuccessResponse(int statusCode, Object body) {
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
