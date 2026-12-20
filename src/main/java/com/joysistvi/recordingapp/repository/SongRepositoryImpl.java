package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongRepositoryImpl implements SongRepository {
    private final DbConnection dbConnection;

    public SongRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private static final String BASE_SELECT =
            "SELECT songs.id, songs.title, songs.genre, songs.length, songs.album_id, " +
                    "albums.name AS album_name, songs.is_archived " +
                    "FROM songs " +
                    "JOIN albums ON songs.album_id = albums.id ";

    private Song mapRow(ResultSet rs) throws SQLException {
        return new Song(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getString("length"),
                rs.getInt("album_id"),
                rs.getString("album_name"),
                rs.getInt("is_archived") == 1
        );
    }

    @Override
    public List<Song> findAllActive() {
        List<Song> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE songs.is_archived = 0 ORDER BY songs.id";
        try (Connection conn = dbConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllActive songs): " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Song> findAllArchived() {
        List<Song> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE songs.is_archived = 1 ORDER BY songs.id";
        try (Connection conn = dbConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findAllArchived songs): " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean save(Song song) {
        String sql = "INSERT INTO songs (title, genre, length, album_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, song.getTitle());
            ps.setString(2, song.getGenre());
            ps.setString(3, song.getLength());
            ps.setInt(4, song.getAlbumId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (save song): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Song song) {
        String sql = "UPDATE songs SET title = ?, genre = ?, length = ?, album_id = ? WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, song.getTitle());
            ps.setString(2, song.getGenre());
            ps.setString(3, song.getLength());
            ps.setInt(4, song.getAlbumId());
            ps.setInt(5, song.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (update song): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM songs WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete song): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE songs SET is_archived = 1 WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (archive song): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE songs SET is_archived = 0 WHERE id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Repository Error (restore song): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Song> searchByTitle(String keyword) {
        List<Song> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE songs.title LIKE ? AND songs.is_archived = 0 ORDER BY songs.id";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search songs): " + e.getMessage());
        }
        return list;
    }

    @Override
    public Song findById(int id) {
        String sql = BASE_SELECT + "WHERE songs.id = ?";
        try (Connection conn = dbConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (findById song): " + e.getMessage());
        }
        return null;
    }
}