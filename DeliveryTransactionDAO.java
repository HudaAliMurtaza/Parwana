package com.parwana.db;

import com.parwana.db.dao.DeliveryTransactionDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.DeliveryTransaction;
import java.sql.*;

public class DeliveryTransactionDAO implements DeliveryTransactionDAOInterface {

    @Override
    public boolean create(DeliveryTransaction dt) {
        String sql = "INSERT INTO delivery_transactions (delivery_id, date, quantity, resource_id, camp_id, user_id) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, dt.getDeliveryID());
            ps.setDate(2, Date.valueOf(dt.getDate()));
            ps.setInt(3, dt.getQuantity());
            ps.setString(4, dt.getResourceID());
            ps.setString(5, dt.getCampID());
            ps.setString(6, dt.getUserID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create delivery transaction: " + dt.getDeliveryID(), e);
        }
    }

    /**
     * Returns the total number of deliveries — used by service layer for ID generation.
     */
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM delivery_transactions")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count delivery transactions", e);
        }
        return 0;
    }
}
