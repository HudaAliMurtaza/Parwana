package com.parwana.db;

import com.parwana.db.dao.RefugeeDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.Refugee;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RefugeeDAO implements RefugeeDAOInterface {

    @Override
    public boolean create(Refugee r) {
        String sql = "INSERT INTO refugees (refugee_id, cnic, full_name, date_of_birth, gender, family_size, status, registration_date, camp_id) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, r.getRefugeeID());
            ps.setString(2, r.getCnic());
            ps.setString(3, r.getFullName());
            ps.setDate(4, r.getDateOfBirth() != null ? Date.valueOf(r.getDateOfBirth()) : null);
            ps.setString(5, r.getGender());
            ps.setInt(6, r.getFamilySize());
            ps.setString(7, r.getStatus());
            ps.setDate(8, Date.valueOf(r.getRegistrationDate()));
            ps.setString(9, r.getCampID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create refugee: " + r.getRefugeeID(), e);
        }
    }

    @Override
    public Refugee findByCNIC(String cnic) {
        String sql = "SELECT * FROM refugees WHERE cnic = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, cnic);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find refugee by CNIC: " + cnic, e);
        }
        return null;
    }

    @Override
    public Refugee findByID(String refugeeID) {
        String sql = "SELECT * FROM refugees WHERE refugee_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, refugeeID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find refugee: " + refugeeID, e);
        }
        return null;
    }

    @Override
    public List<Refugee> findAll() {
        List<Refugee> list = new ArrayList<>();
        String sql = "SELECT * FROM refugees ORDER BY registration_date DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve refugees", e);
        }
        return list;
    }

    @Override
    public List<Refugee> findByStatus(String status) {
        List<Refugee> list = new ArrayList<>();
        String sql = "SELECT * FROM refugees WHERE status = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find refugees by status: " + status, e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(String refugeeID, String status) {
        String sql = "UPDATE refugees SET status = ? WHERE refugee_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, refugeeID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update status for refugee: " + refugeeID, e);
        }
    }

    @Override
    public boolean assignCamp(String refugeeID, String campID) {
        String sql = "UPDATE refugees SET camp_id = ? WHERE refugee_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, campID);
            ps.setString(2, refugeeID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to assign camp for refugee: " + refugeeID, e);
        }
    }

    @Override
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM refugees")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count refugees", e);
        }
        return 0;
    }

    private Refugee mapRow(ResultSet rs) throws SQLException {
        Date dob = rs.getDate("date_of_birth");
        Date regDate = rs.getDate("registration_date");
        return new Refugee(
            rs.getString("refugee_id"),
            rs.getString("cnic"),
            rs.getString("full_name"),
            dob != null ? dob.toLocalDate() : null,
            rs.getString("gender"),
            rs.getInt("family_size"),
            rs.getString("status"),
            regDate != null ? regDate.toLocalDate() : LocalDate.now(),
            rs.getString("camp_id")
        );
    }
}
