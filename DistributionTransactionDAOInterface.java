package com.parwana.db.dao;

import com.parwana.model.DistributionTransaction;
import java.util.List;

public interface DistributionTransactionDAOInterface {
    boolean create(DistributionTransaction dt);
    List<DistributionTransaction> findAll();
}
