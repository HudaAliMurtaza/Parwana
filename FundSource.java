package com.parwana.model;

public class FundSource {
    private String fundID;
    private String sourceName;
    private double balance;
    private double initialAmount;

    public FundSource() {}

    public FundSource(String fundID, String sourceName, double balance, double initialAmount) {
        this.fundID = fundID;
        this.sourceName = sourceName;
        this.balance = balance;
        this.initialAmount = initialAmount;
    }

    public String getFundID() { return fundID; }
    public void setFundID(String fundID) { this.fundID = fundID; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public double getInitialAmount() { return initialAmount; }
    public void setInitialAmount(double initialAmount) { this.initialAmount = initialAmount; }

    /** [GRASP — Information Expert] Fund source knows if it can cover an amount. */
    public boolean hasSufficientBalance(double amount) {
        return amount <= balance;
    }

    @Override
    public String toString() {
        return sourceName;
    }
}
