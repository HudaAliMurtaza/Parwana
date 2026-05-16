package com.parwana.db.dao;

import com.parwana.model.RedZoneArea;

public interface RedZoneAreaDAOInterface extends BaseDAO<RedZoneArea> {
    boolean create(RedZoneArea rz);
    RedZoneArea findByName(String areaName);
    int getCount();
}
