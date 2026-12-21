package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.PlaylistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.repository.*;
import com.joysistvi.recordingapp.service.*;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection dbConnection = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(dbConnection);
        AlbumRepository albumRepository = new AlbumRepositoryImpl(dbConnection);
        SongRepository songRepository = new SongRepositoryImpl(dbConnection);
        PlaylistRepository playlistRepository = new PlaylistRepositoryImpl(dbConnection);

        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        AlbumService albumService = new AlbumServiceImpl(albumRepository, artistRepository);
        SongService songService = new SongServiceImpl(songRepository, albumRepository);
        PlaylistService playlistService = new PlaylistServiceImpl(playlistRepository);

        ArtistView artistView = new ArtistView(artistService, scanner);
        AlbumView albumView = new AlbumView(albumService, scanner);
        SongView songView = new SongView(songService, scanner);
        PlaylistView playlistView = new PlaylistView(playlistService, scanner);

        while (true) {
            System.out.println("\n=== Recording Studio Menu ===");
            System.out.println("1. Manage Artists");
            System.out.println("2. Manage Albums");
            System.out.println("3. Manage Songs");
            System.out.println("4. Manage Playlists");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1 -> artistView.handleMenu();
                case 2 -> albumView.handleMenu();
                case 3 -> songView.handleMenu();
                case 4 -> playlistView.handleMenu();
                case 0 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}