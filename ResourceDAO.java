package com.parwana.db;

import com.parwana.db.dao.ResourceDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.Resource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResourceDAO implements ResourceDAOInterface {

    @Override
    public List<Resource> findAll() {
        List<Resource> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM resources ORDER BY resource_name")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve resources", e);
        }
        return list;
    }

    @Override
    public boolean updateQuantity(String resourceID, int newQuantity) {
        String sql = "UPDATE resources SET quantity = ? WHERE resource_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setString(2, resourceID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update quantity for resource: " + resourceID, e);
        }
    }

    @Override
    public int getTotalStock() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(quantity),0) FROM resources")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total stock", e);
        }
        return 0;
    }

    @Override
    public int getUrgentCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(quantity),0) FROM resources WHERE status IN ('Urgent','Low_Stock')")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get urgent resource count", e);
        }
        return 0;
    }

    private Resource mapRow(ResultSet rs) throws SQLException {
        return new Resource(
            rs.getString("resource_id"),
            rs.getString("resource_type"),
            rs.getString("resource_name"),
            rs.getInt("quantity"),
            rs.getString("camp_id"),
            rs.getString("expiry_date"),
            rs.getString("status")
        );
    }
}
