package com.parwana.db.dao;

import com.parwana.model.Task;
import java.util.List;

public interface TaskDAOInterface extends BaseDAO<Task> {
    boolean create(Task task);
    List<Task> findByStatus(String status);
}
