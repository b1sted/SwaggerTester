package ru.basted.swaggertester.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TestResult {
    private EndpointTask task;
    private boolean isPassed;
    private int actualStatusCode;
    private String errorMessage;
}
