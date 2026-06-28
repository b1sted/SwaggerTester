package ru.basted.swaggertester.parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.cdimascio.dotenv.Dotenv;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.parameters.RequestBody;
import lombok.extern.slf4j.Slf4j;

import ru.basted.swaggertester.model.EndpointTask;

@Slf4j
public class OpenApiJsonParser implements SwaggerParser {
    private final OpenApiDataGenerator dataGenerator = new OpenApiDataGenerator();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String token = Dotenv.load().get("BASIC_AUTHENTICATION");
    private final Set<String> methodsWithBody = Set.of("POST", "PUT", "PATCH");

    @Override
    public List<EndpointTask> parse(String source) {
        OpenAPI openAPI = new OpenAPIParser().readLocation(source, null, null).getOpenAPI();

        if (openAPI == null || openAPI.getPaths() == null) {
            return List.of();
        }

        return openAPI.getPaths().entrySet().stream()
                .flatMap(entry -> toTaskStream(openAPI, entry.getKey(), entry.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private Stream<EndpointTask> toTaskStream(OpenAPI openAPI, String path, PathItem pathItem) {
        return pathItem.readOperationsMap().entrySet().stream()
                .flatMap(entry ->
                        toStatusStream(openAPI, path, entry.getKey(), entry.getValue()));
    }

    private Stream<EndpointTask> toStatusStream(
            OpenAPI openAPI, String path, PathItem.HttpMethod method, Operation op
    ) {
        if (op.getResponses() == null) {
            return Stream.empty();
        }

        String jsonPayload = extractPayload(openAPI, op);

        return op.getResponses().keySet().stream()
                .filter(status -> status.matches("^(?!409|400$)\\d+$"))
                .map(status -> EndpointTask.builder()
                        .path(path)
                        .method(method)
                        .requestPayload(jsonPayload)
                        .expectedStatus(Integer.parseInt(status))
                        .headers(getHeaders(method, status))
                        .build()
                );
    }

    private String extractPayload(OpenAPI openAPI, Operation op) {
        return Optional.ofNullable(op.getRequestBody())
                .map(RequestBody::getContent)
                .map(content -> content.get("application/json"))
                .map(MediaType::getSchema)
                .map(schema -> {
                    try {
                        Map<String, Object> dataMap = dataGenerator.generateFromSchema(openAPI, schema);
                        return objectMapper.writeValueAsString(dataMap);
                    } catch (Exception e) {
                        log.error("Не удалось сериализовать сгенерированные данные в JSON-строку", e);
                        return "{}";
                    }
                })
                .orElse("");
    }

    private Map<String, String> getHeaders(PathItem.HttpMethod method, String responseCode) {
        Map<String, String> headers = new HashMap<>();

        if (!responseCode.equals("404")) {
            headers.put("Authorization", "Basic " + token);
        }

        if (methodsWithBody.contains(method.toString())) {
            headers.put("Content-Type", "application/json");
        }

        return headers;
    }
}
