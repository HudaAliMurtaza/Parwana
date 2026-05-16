package com.parwana.service;

import com.parwana.db.FundAllocationDAO;
import com.parwana.db.dao.FundAllocationDAOInterface;
import com.parwana.db.dao.FundSourceDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.FundAllocation;
import com.parwana.model.FundSource;

import java.time.LocalDate;

import com.parwana.util.AppEventBus;

/**
 * [GRASP — High Cohesion] Service layer for fund allocation.
 */
public class FundService {

    private final FundSourceDAOInterface fundSourceDAO;
    private final FundAllocationDAOInterface fundAllocationDAO;

    public FundService() {
        this.fundSourceDAO = DAOFactory.getFundSourceDAO();
        this.fundAllocationDAO = DAOFactory.getFundAllocationDAO();
    }

    /**
     * Generates the next unique allocation ID.
     */
    public String generateNextAllocationID() {
        int count = ((FundAllocationDAO) fundAllocationDAO).getCount() + 1;
        return String.format("ALLOC-%03d", count);
    }

    /**
     * UC8: Allocate funds from a source to a recipient.
     * Validates amount and balance, creates allocation record, decrements source balance.
     *
     * @return the created FundAllocation
     * @throws IllegalArgumentException if validation fails
     */
    public FundAllocation allocateFunds(FundSource source, String recipient,
                                        double amount, String userID) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (!source.hasSufficientBalance(amount)) {
            throw new IllegalArgumentException(
                "Allocation of $" + String.format("%,.2f", amount) +
                " exceeds available balance of $" + String.format("%,.2f", source.getBalance()) +
                ". Dual-key authorization would be required.");
        }

        String allocID = generateNextAllocationID();
        FundAllocation fa = new FundAllocation(
            allocID, amount, LocalDate.now(),
            source.getFundID(), recipient, userID
        );

        fundAllocationDAO.create(fa);

        // Decrement source balance
        double newBalance = source.getBalance() - amount;
        fundSourceDAO.updateBalance(source.getFundID(), newBalance);

        AppEventBus.publish(AppEventBus.STATS_CHANGED);

        return fa;
    }

    public double getTotalBalance() {
        return fundSourceDAO.getTotalBalance();
    }
}
