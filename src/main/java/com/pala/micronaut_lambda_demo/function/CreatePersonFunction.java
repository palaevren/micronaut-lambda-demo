package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.pala.micronaut_lambda_demo.model.Person;
import com.pala.micronaut_lambda_demo.service.PersonService;
import io.micronaut.serde.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class CreatePersonFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(CreatePersonFunction.class);

    // Lazy-loaded services using Micronaut DI
    private PersonService personService;
    private ObjectMapper objectMapper;

    private PersonService getPersonService() {
        if (personService == null) {
            personService = getBean(PersonService.class);
        }
        return personService;
    }

    private ObjectMapper getObjectMapper() {
        if (objectMapper == null) {
            objectMapper = getBean(ObjectMapper.class);
        }
        return objectMapper;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        LOG.info("CreatePersonFunction invoked with request: {}", requestEvent);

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

            // Parse the JSON body to Person object using lazy-loaded ObjectMapper
            Person person = getObjectMapper().readValue(requestBody, Person.class);
            LOG.info("Parsed person: {}", person);

            // Add the person using the lazy-loaded service
            Person createdPerson = getPersonService().addPerson(person);
            LOG.info("Successfully created person with id: {}", createdPerson.getId());

            // Return success response
            String responseBody = getObjectMapper().writeValueAsString(createdPerson);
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
        } catch (IllegalArgumentException e) {
            LOG.error("Validation error creating person", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error creating person", e);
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
