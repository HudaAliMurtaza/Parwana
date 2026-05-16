package com.parwana.db;

import com.parwana.db.dao.FundAllocationDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.FundAllocation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FundAllocationDAO implements FundAllocationDAOInterface {

    @Override
    public boolean create(FundAllocation fa) {
        String sql = "INSERT INTO fund_allocations (allocation_id, amount, allocation_date, fund_id, recipient_entity, user_id) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, fa.getAllocationID());
            ps.setDouble(2, fa.getAmount());
            ps.setDate(3, Date.valueOf(fa.getAllocationDate()));
            ps.setString(4, fa.getFundID());
            ps.setString(5, fa.getRecipientEntity());
            ps.setString(6, fa.getUserID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create fund allocation: " + fa.getAllocationID(), e);
        }
    }

    @Override
    public List<FundAllocation> findAll() {
        List<FundAllocation> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM fund_allocations ORDER BY allocation_date DESC")) {
            while (rs.next()) {
                Date d = rs.getDate("allocation_date");
                list.add(new FundAllocation(
                    rs.getString("allocation_id"),
                    rs.getDouble("amount"),
                    d != null ? d.toLocalDate() : null,
                    rs.getString("fund_id"),
                    rs.getString("recipient_entity"),
                    rs.getString("user_id")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve fund allocations", e);
        }
        return list;
    }

    @Override
    public double getTotalAllocated(String fundID) {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM fund_allocations WHERE fund_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, fundID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total allocated for fund: " + fundID, e);
        }
        return 0;
    }

    /**
     * Returns the total number of allocations — used by service layer for ID generation.
     */
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM fund_allocations")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count fund allocations", e);
        }
        return 0;
    }
}
