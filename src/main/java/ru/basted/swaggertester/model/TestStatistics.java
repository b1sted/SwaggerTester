package ru.basted.swaggertester.model;

import lombok.Getter;

@Getter
public class TestStatistics {
    private int passedCount = 0;
    private int failedCount = 0;

    public void incrementPassed() {
        passedCount++;
    }

    public void incrementFailed() {
        failedCount++;
    }

    public int getTotalCount() {
        return passedCount + failedCount;
    }
}
