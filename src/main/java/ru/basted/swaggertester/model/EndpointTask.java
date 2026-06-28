package ru.basted.swaggertester.model;

import java.util.Map;

import io.swagger.v3.oas.models.PathItem;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EndpointTask {
    private String path;
    private PathItem.HttpMethod method;
    private String requestPayload;
    private int expectedStatus;
    private Map<String, String> headers;
}
