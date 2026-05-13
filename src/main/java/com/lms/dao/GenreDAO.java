package com.lms.dao;

import com.lms.util.DatabaseManager;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * GenreDAO — fetch genres for combo boxes.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class GenreDAO {
    private static final Logger LOG = Logger.getLogger(GenreDAO.class.getName());

    public Map<Integer, String> findAllAsMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = "SELECT genre_id, genre_name FROM genres ORDER BY genre_name";
        try (Statement st = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getInt("genre_id"), rs.getString("genre_name"));
        } catch (SQLException e) { LOG.log(Level.SEVERE, "findAllGenres failed", e); }
        return map;
    }
}
