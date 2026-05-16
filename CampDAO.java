package com.parwana.db;

import com.parwana.db.dao.CampDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.Camp;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CampDAO implements CampDAOInterface {

    @Override
    public boolean create(Camp c) {
        String sql = "INSERT INTO camps (camp_id, camp_name, location, capacity, occupancy) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getCampID());
            ps.setString(2, c.getCampName());
            ps.setString(3, c.getLocation());
            ps.setInt(4, c.getCapacity());
            ps.setInt(5, c.getOccupancy());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create camp: " + c.getCampID(), e);
        }
    }

    @Override
    public List<Camp> findAll() {
        List<Camp> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM camps")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve camps", e);
        }
        return list;
    }

    @Override
    public Camp findByID(String campID) {
        String sql = "SELECT * FROM camps WHERE camp_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, campID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find camp: " + campID, e);
        }
        return null;
    }

    @Override
    public boolean updateCapacity(String campID, int newCapacity) {
        String sql = "UPDATE camps SET capacity = ? WHERE camp_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, newCapacity);
            ps.setString(2, campID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update capacity for camp: " + campID, e);
        }
    }

    @Override
    public boolean incrementOccupancy(String campID) {
        String sql = "UPDATE camps SET occupancy = occupancy + 1 WHERE camp_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, campID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to increment occupancy for camp: " + campID, e);
        }
    }

    @Override
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM camps")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count camps", e);
        }
        return 0;
    }

    private Camp mapRow(ResultSet rs) throws SQLException {
        return new Camp(
            rs.getString("camp_id"),
            rs.getString("camp_name"),
            rs.getString("location"),
            rs.getInt("capacity"),
            rs.getInt("occupancy")
        );
    }
}
