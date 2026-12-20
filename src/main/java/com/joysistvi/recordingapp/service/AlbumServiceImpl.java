package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import java.util.Collections;
import java.util.List;

public class AlbumServiceImpl implements AlbumService {
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    public AlbumServiceImpl(AlbumRepository albumRepository, ArtistRepository artistRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }

    private boolean isValidYear(int year) {
        if (year < 1900 || year > 2100) {
            System.out.println("Validation Error: Year must be between 1900 and 2100.");
            return false;
        }
        return true;
    }

    private boolean isValidId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " ID must be positive.");
            return false;
        }
        return true;
    }

    private boolean artistExists(int artistId) {
        if (!isValidId(artistId, "Artist")) {
            return false;
        }
        if (artistRepository.findById(artistId) == null) {
            System.out.println("Validation Error: Artist ID " + artistId + " does not exist.");
            return false;
        }
        return true;
    }

    @Override
    public List<Album> getAllActiveAlbums() {
        return albumRepository.findAllActive();
    }

    @Override
    public List<Album> getAllArchivedAlbums() {
        return albumRepository.findAllArchived();
    }

    @Override
    public Album getAlbumById(int id) {
        if (!isValidId(id, "Album")) {
            return null;
        }
        return albumRepository.findById(id);
    }

    @Override
    public boolean createAlbum(String name, int year, int artistId) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name must not be blank.");
            return false;
        }
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be positive.");
            return false;
        }
        if (!isValidYear(year) || !artistExists(artistId)) {
            return false;
        }
        return albumRepository.save(new Album(name.trim(), year, artistId));
    }

    @Override
    public boolean updateAlbum(int id, String name, int year, int artistId) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name must not be blank.");
            return false;
        }
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be positive.");
            return false;
        }
        if (!isValidYear(year) || !artistExists(artistId)) {
            return false;
        }
        Album album = new Album();
        album.setId(id);
        album.setName(name.trim());
        album.setYear(year);
        album.setArtistId(artistId);
        return albumRepository.update(album);
    }

    @Override
    public boolean deleteAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.deleteById(id);
    }

    @Override
    public boolean archiveAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.archiveById(id);
    }

    @Override
    public boolean restoreAlbum(int id) {
        if (!isValidId(id, "Album")) {
            return false;
        }
        return albumRepository.restoreById(id);
    }

    @Override
    public List<Album> searchAlbums(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword must not be blank.");
            return Collections.emptyList();
        }
        return albumRepository.searchByName(keyword.trim());
    }
}