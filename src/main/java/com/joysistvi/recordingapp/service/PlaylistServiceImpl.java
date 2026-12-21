package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository repository;

    public PlaylistServiceImpl(PlaylistRepository repository) {
        this.repository = repository;
    }

    private void requireName(String value, String label) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(label + " cannot be blank.");
    }

    private void requireId(int id, String label) {
        if (id <= 0)
            throw new IllegalArgumentException(label + " must be a positive number.");
    }

    @Override
    public List<Playlist> getAllActivePlaylists() { return repository.findAllActive(); }

    @Override
    public List<Playlist> getAllArchivedPlaylists() { return repository.findAllArchived(); }

    @Override
    public boolean createPlaylist(String name, int userId) {
        requireName(name, "Playlist name");
        requireId(userId, "User ID");
        return repository.save(new Playlist(0, name.trim(), userId, false));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        requireId(id, "Playlist ID");
        requireName(name, "Playlist name");
        requireId(userId, "User ID");
        return repository.update(new Playlist(id, name.trim(), userId, false));
    }

    @Override
    public boolean deletePlaylist(int id) {
        requireId(id, "Playlist ID");
        return repository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        requireId(id, "Playlist ID");
        return repository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        requireId(id, "Playlist ID");
        return repository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        requireName(keyword, "Search term");
        return repository.searchByName(keyword.trim());
    }
}