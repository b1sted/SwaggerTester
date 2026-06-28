package ru.basted.swaggertester.http;

import ru.basted.swaggertester.model.EndpointTask;
import ru.basted.swaggertester.model.TestResult;

public interface ApiClient {
    TestResult executeRequest(EndpointTask task, String baseUrl);
}
