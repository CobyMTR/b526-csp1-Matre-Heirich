package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Album;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlbumRepositoryImpl implements AlbumRepository {
    private final DbConnection dbConnection;

    public AlbumRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private static final String BASE_SELECT =
            "SELECT albums.id, albums.name, albums.year, albums.artist_id, " +
                    "artists.name AS artist_name, albums.is_archived " +
                    "FROM albums " +
                    "JOIN artists ON albums.artist_id = artists.id ";

    private Album mapRow(ResultSet rs) throws SQLException {
        return new Album(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("year"),
                rs.getInt("artist_id"),
                rs.getString("artist_name"),
                rs.getInt("is_archived") == 1
        );
    }

    @Override
    public List<Album> findAllActive() {
        List<Album> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE albums.is_archived = 0 ORDER BY albums.id";
        try (Connection conn = dbConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive albums): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Album> findAllArchived() {
        List<Album> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE albums.is_archived = 1 ORDER BY albums.id";
        try (Connection conn = dbConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived albums): " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean save(Album album) {
        String sql = "INSERT INTO albums (name, year, artist_id) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, album.getName());
            ps.setInt(2, album.getYear());
            ps.setInt(3, album.getArtistId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save album): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Album album) {
        String sql = "UPDATE albums SET name = ?, year = ?, artist_id = ? WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, album.getName());
            ps.setInt(2, album.getYear());
            ps.setInt(3, album.getArtistId());
            ps.setInt(4, album.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update album): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM albums WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete album): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE albums SET is_archived = 1 WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (archive album): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE albums SET is_archived = 0 WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (restore album): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Album> searchByName(String keyword) {
        List<Album> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE albums.name LIKE ? AND albums.is_archived = 0 ORDER BY albums.id";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search albums): " + e.getMessage());
        }
        return list;
    }

    @Override
    public Album findById(int id) {
        String sql = BASE_SELECT + "WHERE albums.id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById album): " + e.getMessage());
        }
        return null;
    }
}