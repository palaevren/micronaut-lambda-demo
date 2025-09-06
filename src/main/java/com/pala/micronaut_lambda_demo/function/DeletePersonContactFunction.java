package com.pala.micronaut_lambda_demo.function;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.pala.micronaut_lambda_demo.model.ContactType;
import com.pala.micronaut_lambda_demo.service.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class DeletePersonContactFunction extends MicronautLambdaHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(DeletePersonContactFunction.class);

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
        LOG.info("DeletePersonContactFunction invoked with request: {}", requestEvent);

        try {
            // Extract parameters from path
            Map<String, String> pathParameters = requestEvent.getPathParameters();
            if (pathParameters == null ||
                !pathParameters.containsKey("id") ||
                !pathParameters.containsKey("contactId") ||
                !pathParameters.containsKey("contactType")) {
                LOG.warn("Required path parameters not provided");
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Person ID, Contact ID, and Contact Type are required\"}");
            }

            String personId = pathParameters.get("id");
            String contactId = pathParameters.get("contactId");
            String contactTypeStr = pathParameters.get("contactType");
            
            LOG.info("Deleting contact {} of type {} for person: {}", contactId, contactTypeStr, personId);

            // Parse contact type
            ContactType contactType;
            try {
                contactType = ContactType.valueOf(contactTypeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                LOG.error("Invalid contact type: {}", contactTypeStr);
                return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of(
                        "Content-Type", "application/json",
                        "Access-Control-Allow-Origin", "*"
                    ))
                    .withBody("{\"error\":\"Invalid contact type. Must be EMAIL or PHONE\"}");
            }

            // Delete the contact info using the lazy-loaded service
            getPersonService().deleteContactInfo(personId, contactId, contactType);
            LOG.info("Successfully deleted contact {} for person: {}", contactId, personId);

            // Return success response
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(204)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("");

        } catch (IllegalArgumentException e) {
            LOG.error("Validation error deleting contact info", e);
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(400)
                .withHeaders(Map.of(
                    "Content-Type", "application/json",
                    "Access-Control-Allow-Origin", "*"
                ))
                .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            LOG.error("Error deleting contact info", e);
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
