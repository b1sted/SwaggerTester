package ru.basted.swaggertester.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestResult {
    private EndpointTask task;
    private boolean isPassed;
    private int actualStatusCode;
    private String errorMessage;
}
