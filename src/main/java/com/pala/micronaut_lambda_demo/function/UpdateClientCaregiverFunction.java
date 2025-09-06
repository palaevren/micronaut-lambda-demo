package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import io.micronaut.serde.ObjectMapper;
import com.pala.micronaut_lambda_demo.model.CaregiverRelationship;
import com.pala.micronaut_lambda_demo.model.Client;
import com.pala.micronaut_lambda_demo.service.ClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class UpdateClientCaregiverFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(UpdateClientCaregiverFunction.class);

    // Lazy-loaded services using Micronaut DI
    private ClientService clientService;
    private ObjectMapper jsonMapper;

    private ClientService getClientService() {
        if (clientService == null) {
            clientService = getBean(ClientService.class);
        }
        return clientService;
    }

    private ObjectMapper getObjectMapper() {
        if (jsonMapper == null) {
            jsonMapper = getBean(ObjectMapper.class);
        }
        return jsonMapper;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        LOG.info("UpdateClientCaregiverFunction invoked with request: {}", requestEvent);

        try {
            // Extract client ID from path parameters
            Map<String, String> pathParameters = requestEvent.getPathParameters();
            if (pathParameters == null || !pathParameters.containsKey("id")) {
                LOG.warn("Client ID not provided in path parameters");
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Client ID is required\"}");
            }

            String clientId = pathParameters.get("id");
            LOG.info("Updating caregiver for client with id: {}", clientId);

            // Extract the body from the API Gateway event
            String requestBody = requestEvent.getBody();
            CaregiverRelationship caregiverRelationship = null;
            
            // Allow empty body to remove caregiver
            if (requestBody != null && !requestBody.trim().isEmpty()) {
                // Parse the JSON body to CaregiverRelationship object
                caregiverRelationship = getObjectMapper().readValue(requestBody, CaregiverRelationship.class);
                LOG.info("Parsed caregiver relationship: {}", caregiverRelationship);
            } else {
                LOG.info("Empty request body - removing caregiver relationship");
            }

            // Update the client caregiver using the lazy-loaded service
            Client updatedClient = getClientService().updateClientCaregiver(clientId, caregiverRelationship);
            LOG.info("Successfully updated caregiver for client with id: {}", updatedClient.getId());

            // Return success response
            String responseBody = getObjectMapper().writeValueAsString(updatedClient);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody(responseBody);

        } catch (IOException e) {
            LOG.error("Error parsing JSON request body", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"Invalid JSON format\"}");
        } catch (IllegalArgumentException e) {
            LOG.error("Validation error updating client caregiver", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error updating client caregiver", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(500)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"Internal server error\"}");
        }
    }
}
