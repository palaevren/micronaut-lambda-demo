package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import io.micronaut.serde.ObjectMapper;
import com.pala.micronaut_lambda_demo.model.ContactInfo;
import com.pala.micronaut_lambda_demo.service.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class AddPersonContactFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(AddPersonContactFunction.class);

    // Lazy-loaded services using Micronaut DI
    private PersonService personService;
    private ObjectMapper jsonMapper;

    private PersonService getPersonService() {
        if (personService == null) {
            personService = getBean(PersonService.class);
        }
        return personService;
    }

    private ObjectMapper getObjectMapper() {
        if (jsonMapper == null) {
            jsonMapper = getBean(ObjectMapper.class);
        }
        return jsonMapper;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        LOG.info("AddPersonContactFunction invoked with request: {}", requestEvent);

        try {
            // Extract person ID from path parameters
            Map<String, String> pathParameters = requestEvent.getPathParameters();
            if (pathParameters == null || !pathParameters.containsKey("id")) {
                LOG.warn("Person ID not provided in path parameters");
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Person ID is required\"}");
            }

            String personId = pathParameters.get("id");
            LOG.info("Adding contact info for person with id: {}", personId);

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

            // Parse the JSON body to ContactInfo object using lazy-loaded ObjectMapper
            ContactInfo contactInfo = getObjectMapper().readValue(requestBody, ContactInfo.class);
            LOG.info("Parsed contact info: {}", contactInfo);

            // Add the contact info using the lazy-loaded service
            getPersonService().addContactInfo(personId, contactInfo);
            LOG.info("Successfully added contact info for person with id: {}", personId);

            // Return success response
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(201)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"message\":\"Contact info added successfully\"}");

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
            LOG.error("Validation error adding contact info", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error adding contact info", e);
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
