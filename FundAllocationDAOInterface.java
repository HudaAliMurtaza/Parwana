package com.parwana.db.dao;

import com.parwana.model.FundAllocation;

public interface FundAllocationDAOInterface extends BaseDAO<FundAllocation> {
    boolean create(FundAllocation fa);
    double getTotalAllocated(String fundID);
}
