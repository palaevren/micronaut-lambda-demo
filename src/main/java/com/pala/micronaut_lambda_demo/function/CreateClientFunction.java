package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.pala.micronaut_lambda_demo.model.Client;
import com.pala.micronaut_lambda_demo.service.ClientService;
import io.micronaut.serde.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class CreateClientFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(CreateClientFunction.class);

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
        LOG.info("CreateClientFunction invoked with request: {}", requestEvent);

        try {
            // Extract the body from the API Gateway event
            String requestBody = requestEvent.getBody();
            if (requestBody == null || requestBody.trim().isEmpty()) {
                LOG.warn("Request body is null or empty");
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Request body is required\"}");
            }

            // Parse the JSON body to Client object using lazy-loaded ObjectMapper
            Client client = getObjectMapper().readValue(requestBody, Client.class);
            LOG.info("Parsed client: {}", client);

            // Add the client using the lazy-loaded service
            Client createdClient = getClientService().addClient(client);
            LOG.info("Successfully created client with id: {}", createdClient.getId());

            // Return success response
            String responseBody = getObjectMapper().writeValueAsString(createdClient);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(201)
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
        } catch (Exception e) {
            LOG.error("Error creating client", e);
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
