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

import java.util.List;
import java.util.Map;

public class ListPersonsFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(ListPersonsFunction.class);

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
        LOG.info("ListPersonsFunction invoked with request: {}", requestEvent);

        try {
            // Use lazy-loaded service to get persons
            List<Person> persons = getPersonService().listPersons();
            LOG.info("Retrieved {} persons", persons.size());

            // Use lazy-loaded ObjectMapper to serialize response
            String responseBody = getObjectMapper().writeValueAsString(persons);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(200)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody(responseBody);

        } catch (Exception e) {
            LOG.error("Error listing persons", e);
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
