package ru.basted.swaggertester.http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.basted.swaggertester.model.EndpointTask;
import ru.basted.swaggertester.model.TestResult;
import ru.basted.swaggertester.validator.ContractValidator;

public class JavaNetApiClient implements ApiClient {
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String createdId = "1";

    @Override
    public TestResult executeRequest(EndpointTask task, String baseUrl) {
        String method = task.getMethod().toString();
        String requestPayload = task.getRequestPayload();

        String url = baseUrl + task.getPath();
        url = url.replace("{id}", createdId);

        HttpRequest.BodyPublisher bodyPublisher = requestPayload.isBlank()
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(requestPayload);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .method(method, bodyPublisher);

        task.getHeaders().forEach(builder::header);

        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();

            if (method.equals("POST") && statusCode == 201) {
                extractCreatedAccountId(response.body());
            }

            String errorMessage = "";
            if (String.valueOf(statusCode).charAt(0) != '2' && statusCode != 404) {
                errorMessage = extractErrorMessage(response.body());
            }

            return ContractValidator.validate(task, statusCode, errorMessage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void extractCreatedAccountId(String responseBody) throws Exception {
        JsonNode node = objectMapper.readTree(responseBody);
        createdId = node.path("id").asText();
    }

    private String extractErrorMessage(String responseBody) throws Exception {
        JsonNode node = objectMapper.readTree(responseBody);
        return node.path("message").asText();
    }
}
