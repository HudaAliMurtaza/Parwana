package com.parwana.report;

import java.time.LocalDate;

/**
 * [GoF — Strategy] Context
 * Holds a ReportStrategy and delegates report generation to it.
 */
public class ReportContext {

    private ReportStrategy strategy;

    public ReportContext(ReportStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(ReportStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Delegates report generation to the current strategy.
     */
    public byte[] executeReport(LocalDate from, LocalDate to) {
        return strategy.generateReport(from, to);
    }
}
