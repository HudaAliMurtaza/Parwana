package com.parwana.db.dao;

import com.parwana.model.Resource;

public interface ResourceDAOInterface extends BaseDAO<Resource> {
    boolean updateQuantity(String resourceID, int newQuantity);
    int getTotalStock();
    int getUrgentCount();
}
