package ru.basted.swaggertester;

import java.util.List;

import ru.basted.swaggertester.model.EndpointTask;
import ru.basted.swaggertester.parser.OpenApiJsonParser;

public class SwaggerTesterApplication {
    public static void main(String[] args) {
        OpenApiJsonParser parser = new OpenApiJsonParser();
        List<EndpointTask> endpoints = parser.parse("http://localhost:8080/v3/api-docs");
        System.out.println(endpoints);
    }
}
