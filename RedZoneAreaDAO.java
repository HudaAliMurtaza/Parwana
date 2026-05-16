package com.parwana.db;

import com.parwana.db.dao.RedZoneAreaDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.RedZoneArea;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RedZoneAreaDAO implements RedZoneAreaDAOInterface {

    @Override
    public boolean create(RedZoneArea rz) {
        String sql = "INSERT INTO red_zone_areas (area_id, area_name, severity_level, affected_population, hazard_details, timestamp) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rz.getAreaID());
            ps.setString(2, rz.getAreaName());
            ps.setString(3, rz.getSeverityLevel());
            ps.setInt(4, rz.getAffectedPopulation());
            ps.setString(5, rz.getHazardDetails());
            ps.setTimestamp(6, Timestamp.valueOf(rz.getTimestamp()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create red zone area: " + rz.getAreaID(), e);
        }
    }

    @Override
    public List<RedZoneArea> findAll() {
        List<RedZoneArea> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM red_zone_areas ORDER BY timestamp DESC")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve red zone areas", e);
        }
        return list;
    }

    @Override
    public RedZoneArea findByName(String areaName) {
        String sql = "SELECT * FROM red_zone_areas WHERE area_name = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, areaName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find red zone area by name: " + areaName, e);
        }
        return null;
    }

    @Override
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM red_zone_areas")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count red zone areas", e);
        }
        return 0;
    }

    private RedZoneArea mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("timestamp");
        return new RedZoneArea(
            rs.getString("area_id"),
            rs.getString("area_name"),
            rs.getString("severity_level"),
            rs.getInt("affected_population"),
            rs.getString("hazard_details"),
            ts != null ? ts.toLocalDateTime() : LocalDateTime.now()
        );
    }
}
