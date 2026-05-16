package com.parwana.db.dao;

import com.parwana.model.Camp;

public interface CampDAOInterface extends BaseDAO<Camp> {
    boolean create(Camp camp);
    Camp findByID(String campID);
    boolean updateCapacity(String campID, int newCapacity);
    boolean incrementOccupancy(String campID);
    int getCount();
}
