package com.parwana.db.dao;

import com.parwana.model.Refugee;
import java.util.List;

public interface RefugeeDAOInterface extends BaseDAO<Refugee> {
    boolean create(Refugee refugee);
    Refugee findByID(String refugeeID);
    Refugee findByCNIC(String cnic);
    List<Refugee> findByStatus(String status);
    boolean updateStatus(String refugeeID, String status);
    boolean assignCamp(String refugeeID, String campID);
    int getCount();
}
