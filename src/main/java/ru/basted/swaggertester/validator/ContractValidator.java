package ru.basted.swaggertester.validator;

import ru.basted.swaggertester.model.EndpointTask;
import ru.basted.swaggertester.model.TestResult;

public class ContractValidator {
    public static TestResult validate(EndpointTask task, int actualStatusCode, String errorMessage) {
        boolean passed = (task.getExpectedStatus() == actualStatusCode);
        return TestResult.builder()
                .task(task)
                .isPassed(passed)
                .actualStatusCode(actualStatusCode)
                .errorMessage(errorMessage).build();
    }
}
