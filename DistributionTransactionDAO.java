package com.parwana.db;

import com.parwana.db.dao.DistributionTransactionDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.DistributionTransaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DistributionTransactionDAO implements DistributionTransactionDAOInterface {

    @Override
    public boolean create(DistributionTransaction dt) {
        String sql = "INSERT INTO distribution_transactions (distribution_id, date, quantity, resource_id, refugee_id, user_id) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, dt.getDistributionID());
            ps.setDate(2, Date.valueOf(dt.getDate()));
            ps.setInt(3, dt.getQuantity());
            ps.setString(4, dt.getResourceID());
            ps.setString(5, dt.getRefugeeID());
            ps.setString(6, dt.getUserID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create distribution transaction: " + dt.getDistributionID(), e);
        }
    }

    @Override
    public List<DistributionTransaction> findAll() {
        List<DistributionTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM distribution_transactions ORDER BY date DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                DistributionTransaction dt = new DistributionTransaction(
                    rs.getString("distribution_id"),
                    rs.getDate("date").toLocalDate(),
                    rs.getInt("quantity"),
                    rs.getString("resource_id"),
                    rs.getString("refugee_id"),
                    rs.getString("user_id")
                );
                list.add(dt);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve distribution transactions", e);
        }
        return list;
    }

    /**
     * Returns the total number of distributions — used by service layer for ID generation.
     */
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM distribution_transactions")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count distribution transactions", e);
        }
        return 0;
    }
}
