package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.SongRepository;
import java.util.Collections;
import java.util.List;

public class SongServiceImpl implements SongService {
    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;

    public SongServiceImpl(SongRepository songRepository, AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
    }

    private boolean isValidId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be positive.");
            return false;
        }
        return true;
    }

    private boolean albumExists(int albumId) {
        if (!isValidId(albumId, "Album")) {
            return false;
        }
        if (albumRepository.findById(albumId) == null) {
            System.out.println("Validation Error: Album ID " + albumId + " does not exist.");
            return false;
        }
        return true;
    }

    private boolean hasRequiredFields(String title, String genre, String length) {
        if (title == null || title.isBlank()) {
            System.out.println("Validation Error: Song title must not be blank.");
            return false;
        }
        if (genre == null || genre.isBlank()) {
            System.out.println("Validation Error: Genre must not be blank.");
            return false;
        }
        if (length == null || length.isBlank()) {
            System.out.println("Validation Error: Length must not be blank.");
            return false;
        }
        return true;
    }

    @Override
    public List<Song> getAllActiveSongs() {
        return songRepository.findAllActive();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        return songRepository.findAllArchived();
    }

    @Override
    public Song getSongById(int id) {
        if (!isValidId(id, "Song")) {
            return null;
        }
        return songRepository.findById(id);
    }

    @Override
    public boolean createSong(String title, String genre, String length, int albumId) {
        if (!hasRequiredFields(title, genre, length) || !albumExists(albumId)) {
            return false;
        }
        return songRepository.save(new Song(title.trim(), genre.trim(), length.trim(), albumId));
    }

    @Override
    public boolean updateSong(int id, String title, String genre, String length, int albumId) {
        if (!isValidId(id, "Song") || !hasRequiredFields(title, genre, length) || !albumExists(albumId)) {
            return false;
        }
        Song song = new Song();
        song.setId(id);
        song.setTitle(title.trim());
        song.setGenre(genre.trim());
        song.setLength(length.trim());
        song.setAlbumId(albumId);
        return songRepository.update(song);
    }

    @Override
    public boolean deleteSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.deleteById(id);
    }

    @Override
    public boolean archiveSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.archiveById(id);
    }

    @Override
    public boolean restoreSong(int id) {
        if (!isValidId(id, "Song")) {
            return false;
        }
        return songRepository.restoreById(id);
    }

    @Override
    public List<Song> searchSongs(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            System.out.println("Validation Error: Search keyword must not be blank.");
            return Collections.emptyList();
        }
        return songRepository.searchByTitle(keyword.trim());
    }
}