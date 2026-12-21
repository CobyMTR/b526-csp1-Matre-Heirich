package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {
    private static final String SELECT_BASE =
            "SELECT p.id, p.name, p.user_id, p.is_archived, u.username " +
                    "FROM playlists p LEFT JOIN users u ON p.user_id = u.id ";

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    // Use the SAME method name here that you typed on line 29 earlier
    private Connection openConnection() throws SQLException {
        return dbConnection.connect();
    }

    private Playlist map(ResultSet rs) throws SQLException {
        return new Playlist(rs.getInt("id"), rs.getString("name"),
                rs.getInt("user_id"), rs.getInt("is_archived") == 1,
                rs.getString("username"));
    }

    private List<Playlist> query(String sql, String param) {
        List<Playlist> list = new ArrayList<>();
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return list;
    }

    private boolean execute(String sql, Object... params) {
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Playlist> findAllActive() {
        return query(SELECT_BASE + "WHERE p.is_archived = 0 ORDER BY p.id", null);
    }

    @Override
    public List<Playlist> findAllArchived() {
        return query(SELECT_BASE + "WHERE p.is_archived = 1 ORDER BY p.id", null);
    }

    @Override
    public boolean save(Playlist p) {
        return execute("INSERT INTO playlists (name, user_id, is_archived) VALUES (?, ?, 0)",
                p.getName(), p.getUserId());
    }

    @Override
    public boolean update(Playlist p) {
        return execute("UPDATE playlists SET name = ?, user_id = ? WHERE id = ?",
                p.getName(), p.getUserId(), p.getId());
    }

    @Override
    public boolean deleteById(int id) {
        return execute("DELETE FROM playlists WHERE id = ?", id);
    }

    @Override
    public boolean archiveById(int id) {
        return execute("UPDATE playlists SET is_archived = 1 WHERE id = ?", id);
    }

    @Override
    public boolean restoreById(int id) {
        return execute("UPDATE playlists SET is_archived = 0 WHERE id = ?", id);
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        return query(SELECT_BASE + "WHERE p.is_archived = 0 AND p.name LIKE ? ORDER BY p.id",
                "%" + keyword + "%");
    }
}