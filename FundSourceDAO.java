package com.parwana.db;

import com.parwana.db.dao.FundSourceDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.FundSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FundSourceDAO implements FundSourceDAOInterface {

    @Override
    public List<FundSource> findAll() {
        List<FundSource> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM fund_sources")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve fund sources", e);
        }
        return list;
    }

    @Override
    public boolean updateBalance(String fundID, double newBalance) {
        String sql = "UPDATE fund_sources SET balance = ? WHERE fund_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setString(2, fundID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update balance for fund: " + fundID, e);
        }
    }

    @Override
    public double getTotalBalance() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(balance),0) FROM fund_sources")) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to get total fund balance", e);
        }
        return 0;
    }

    private FundSource mapRow(ResultSet rs) throws SQLException {
        return new FundSource(
            rs.getString("fund_id"),
            rs.getString("source_name"),
            rs.getDouble("balance"),
            rs.getDouble("initial_amount")
        );
    }
}
