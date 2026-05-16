package com.parwana.db.dao;

import com.parwana.model.FundSource;

public interface FundSourceDAOInterface extends BaseDAO<FundSource> {
    boolean updateBalance(String fundID, double newBalance);
    double getTotalBalance();
}
