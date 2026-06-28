package ru.basted.swaggertester.http;

import ru.basted.swaggertester.model.EndpointTask;

public interface ApiClient {
    int executeRequest(EndpointTask task, String baseUrl);
}
