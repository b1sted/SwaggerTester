package ru.basted.swaggertester.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EndpointTask {
    private String path;
    private String method;
    private int expectedStatus;
    private boolean requiresAuth;
}
