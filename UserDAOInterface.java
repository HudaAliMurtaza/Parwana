package com.parwana.db.dao;

import com.parwana.model.User;

public interface UserDAOInterface {
    User authenticate(String username, String password);
}
