package ru.basted.swaggertester;

import java.util.Comparator;
import java.util.List;

import ru.basted.swaggertester.formatter.OutputFormatter;
import ru.basted.swaggertester.http.JavaNetApiClient;
import ru.basted.swaggertester.model.EndpointTask;
import ru.basted.swaggertester.model.TestResult;
import ru.basted.swaggertester.model.TestStatistics;
import ru.basted.swaggertester.parser.OpenApiJsonParser;

public class SwaggerTesterApplication {
    public static void main(String[] args) {
        OpenApiJsonParser parser = new OpenApiJsonParser();
        JavaNetApiClient apiClient = new JavaNetApiClient();
        TestStatistics testStatistics = new TestStatistics();

        System.out.println("[START] Swagger Contract Testing\n");

        List<EndpointTask> endpoints = parser.parse("http://localhost:8080/v3/api-docs");
        endpoints.sort(Comparator
                .comparing((EndpointTask endpointTask) -> getBaseResource(endpointTask.getPath()))
                .thenComparingInt(task -> getMethodPriority(task.getMethod().name()))
                .thenComparing(EndpointTask::getPath)
        );

        endpoints.forEach(endpointTask -> {
            TestResult testResult = apiClient.executeRequest(endpointTask, "http://localhost:8080");
            OutputFormatter.printTestResult(testResult, testStatistics);
        });

        OutputFormatter.printGrandTotal(testStatistics);
    }

    private static String getBaseResource(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }

        String cleanPath = path.startsWith("/") ? path.substring(1) : path;

        if (cleanPath.startsWith("api/v1/")) {
            cleanPath = cleanPath.substring("api/v1/".length());
        }

        return cleanPath.split("/")[0];
    }

    private static int getMethodPriority(String methodName) {
        return switch (methodName) {
            case "POST" -> 1;
            case "GET" -> 2;
            case "PATCH" -> 3;
            case "PUT" -> 4;
            case "DELETE" -> 5;
            default -> 6;
        };
    }
}
