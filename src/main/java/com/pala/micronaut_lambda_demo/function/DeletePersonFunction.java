package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.pala.micronaut_lambda_demo.service.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class DeletePersonFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(DeletePersonFunction.class);

    // Lazy-loaded services using Micronaut DI
    private PersonService personService;

    private PersonService getPersonService() {
        if (personService == null) {
            personService = getBean(PersonService.class);
        }
        return personService;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent requestEvent, Context context) {
        LOG.info("DeletePersonFunction invoked with request: {}", requestEvent);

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
            LOG.info("Deleting person with id: {}", personId);

            // Delete the person using the lazy-loaded service
            getPersonService().deletePerson(personId);
            LOG.info("Successfully deleted person with id: {}", personId);

            // Return success response
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(204)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("");

        } catch (IllegalArgumentException e) {
            LOG.error("Validation error deleting person", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error deleting person", e);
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
