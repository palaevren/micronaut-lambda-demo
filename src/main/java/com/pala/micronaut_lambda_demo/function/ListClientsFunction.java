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

import java.util.List;
import java.util.Map;

public class ListClientsFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(ListClientsFunction.class);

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
        LOG.info("ListClientsFunction invoked with request: {}", requestEvent);

        try {
            // Use lazy-loaded service to get clients
            List<Client> clients = getClientService().listClients();
            LOG.info("Retrieved {} clients", clients.size());

            // Use lazy-loaded ObjectMapper to serialize response
            String responseBody = getObjectMapper().writeValueAsString(clients);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody(responseBody);

        } catch (Exception e) {
            LOG.error("Error retrieving clients", e);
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
