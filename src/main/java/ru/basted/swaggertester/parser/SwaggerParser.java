package ru.basted.swaggertester.parser;

import java.util.List;

import ru.basted.swaggertester.model.EndpointTask;

public interface SwaggerParser {
    List<EndpointTask> parse(String source);
}
