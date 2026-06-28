package ru.basted.swaggertester.formatter;

import ru.basted.swaggertester.model.TestResult;
import ru.basted.swaggertester.model.TestStatistics;

public class OutputFormatter {
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";

    private static final String ANSI_BOLD_RED = "\u001B[1;31m";
    private static final String ANSI_BOLD_GREEN = "\u001B[1;32m";

    private static final String ANSI_RESET = "\u001B[0m";

    private static String formatTag(boolean isPassed) {
        return (isPassed)
                ? "[" + ANSI_BOLD_GREEN + "PASS" + ANSI_RESET + "]"
                : "[" + ANSI_BOLD_RED + "FAIL" + ANSI_RESET + "]";
    }

    public static void printTestResult(TestResult testResult, TestStatistics testStatistics) {
        boolean isPassed = testResult.isPassed();

        String stringResult =
                formatTag(isPassed) + " " +
                        testResult.getTask().getMethod().name() + " " +
                        testResult.getTask().getPath() + " — " +
                        "Excepted: " + testResult.getTask().getExpectedStatus() +
                        ", Actual: " + testResult.getActualStatusCode();

        String errorMessage = (isPassed) ? "" : " (" + testResult.getErrorMessage() + ")";

        System.out.println(stringResult + errorMessage);

        if (isPassed) {
            testStatistics.incrementPassed();
        } else {
            testStatistics.incrementFailed();
        }
    }

    public static void printGrandTotal(TestStatistics testStatistics) {
        System.out.println("\n[DONE] Total: " + testStatistics.getTotalCount() +
                ", Passed: " + ANSI_GREEN + testStatistics.getPassedCount() + ANSI_RESET +
                ", Failed: " + ANSI_RED + testStatistics.getFailedCount() + ANSI_RESET);
    }
}
