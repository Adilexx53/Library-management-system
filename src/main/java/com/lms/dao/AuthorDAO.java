package com.lms.dao;

import com.lms.util.DatabaseManager;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AuthorDAO — fetch authors for combo boxes.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class AuthorDAO {
    private static final Logger LOG = Logger.getLogger(AuthorDAO.class.getName());

    /** Returns map of author_id -> "First Last" */
    public Map<Integer, String> findAllAsMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = "SELECT author_id, CONCAT(first_name,' ',last_name) AS name FROM authors ORDER BY last_name";
        try (Statement st = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getInt("author_id"), rs.getString("name"));
        } catch (SQLException e) { LOG.log(Level.SEVERE, "findAllAuthors failed", e); }
        return map;
    }

    public boolean insert(String firstName, String lastName, String nationality) {
        String sql = "INSERT INTO authors(first_name,last_name,nationality) VALUES(?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName); ps.setString(2, lastName); ps.setString(3, nationality);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "insertAuthor failed", e); return false; }
    }
}
