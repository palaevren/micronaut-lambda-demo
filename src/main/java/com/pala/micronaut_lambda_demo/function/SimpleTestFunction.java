package com.pala.micronaut_lambda_demo.function;

import java.util.HashMap;
import java.util.Map;

public class SimpleTestFunction {

    public Map<String, Object> handleRequest(Map<String, Object> input) {
        System.out.println("SimpleTestFunction invoked with input: " + input);

        Map<String, Object> response = new HashMap<>();
        response.put("statusCode", 200);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Access-Control-Allow-Origin", "*");
        response.put("headers", headers);

        response.put("body", "{\"message\":\"Hello from SimpleTestFunction!\",\"timestamp\":\"" +
                    java.time.Instant.now().toString() + "\"}");

        return response;
    }
}
