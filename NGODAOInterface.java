package com.parwana.db.dao;

import com.parwana.model.NGO;
import java.util.List;

public interface NGODAOInterface extends BaseDAO<NGO> {
    boolean create(NGO ngo);
    NGO findByLicense(String licenseNumber);
    List<NGO> findApproved();
}
