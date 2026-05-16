package com.parwana.db;

import com.parwana.db.dao.NGODAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.NGO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NGODAO implements NGODAOInterface {

    @Override
    public boolean create(NGO n) {
        String sql = "INSERT INTO ngos (ngo_id, organization_name, license_number, contact_person, phone, email, status, capability) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, n.getNgoID());
            ps.setString(2, n.getOrganizationName());
            ps.setString(3, n.getLicenseNumber());
            ps.setString(4, n.getContactPerson());
            ps.setString(5, n.getPhone());
            ps.setString(6, n.getEmail());
            ps.setString(7, n.getStatus());
            ps.setString(8, n.getCapability());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create NGO: " + n.getNgoID(), e);
        }
    }

    @Override
    public NGO findByLicense(String licenseNumber) {
        String sql = "SELECT * FROM ngos WHERE license_number = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, licenseNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find NGO by license: " + licenseNumber, e);
        }
        return null;
    }

    @Override
    public List<NGO> findAll() {
        List<NGO> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ngos ORDER BY organization_name")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve NGOs", e);
        }
        return list;
    }

    @Override
    public List<NGO> findApproved() {
        List<NGO> list = new ArrayList<>();
        String sql = "SELECT * FROM ngos WHERE status = 'Approved'";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve approved NGOs", e);
        }
        return list;
    }

    /**
     * Returns the total number of NGOs — used by the service layer for ID generation.
     */
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM ngos")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count NGOs", e);
        }
        return 0;
    }

    private NGO mapRow(ResultSet rs) throws SQLException {
        return new NGO(
            rs.getString("ngo_id"),
            rs.getString("organization_name"),
            rs.getString("license_number"),
            rs.getString("contact_person"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("status"),
            rs.getString("capability")
        );
    }
}
