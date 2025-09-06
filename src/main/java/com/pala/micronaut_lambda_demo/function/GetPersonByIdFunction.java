package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import io.micronaut.serde.ObjectMapper;
import com.pala.micronaut_lambda_demo.model.Person;
import com.pala.micronaut_lambda_demo.service.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

public class GetPersonByIdFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(GetPersonByIdFunction.class);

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
        LOG.info("GetPersonByIdFunction invoked with request: {}", requestEvent);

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
            LOG.info("Looking for person with id: {}", personId);

            // Use lazy-loaded service to get person
            Optional<Person> person = getPersonService().getPersonById(personId);

            if (person.isEmpty()) {
                LOG.info("Person not found with id: {}", personId);
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(404)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Person not found\"}");
            }

            // Use lazy-loaded ObjectMapper to serialize response
            String responseBody = getObjectMapper().writeValueAsString(person.get());
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody(responseBody);

        } catch (IllegalArgumentException e) {
            LOG.error("Validation error getting person", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error getting person", e);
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
