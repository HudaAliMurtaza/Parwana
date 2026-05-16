package com.parwana.report;

import java.time.LocalDate;

/**
 * [GoF — Strategy] Interface
 * Defines the contract for all report generation strategies.
 */
public interface ReportStrategy {

    /**
     * Generate a report for the given date range.
     *
     * @param from start date (inclusive)
     * @param to   end date (inclusive)
     * @return the report as a PDF byte array
     */
    byte[] generateReport(LocalDate from, LocalDate to);
}
