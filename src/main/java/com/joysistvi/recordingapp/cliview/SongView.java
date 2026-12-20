package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

public class SongView {
    private final SongService songService;
    private final Scanner scanner;

    public SongView(SongService songService, Scanner scanner) {
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== Songs Menu ===");
            System.out.println("1. View Active Songs");
            System.out.println("2. View Archived Songs");
            System.out.println("3. Create Song");
            System.out.println("4. Update Song");
            System.out.println("5. Search Songs");
            System.out.println("6. Archive Song");
            System.out.println("7. Restore Song");
            System.out.println("8. Delete Song");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> displayAllSongs();
                case "2" -> displayArchivedSongs();
                case "3" -> promptCreateSong();
                case "4" -> promptUpdateSong();
                case "5" -> promptSearchSongs();
                case "6" -> promptArchiveSong();
                case "7" -> promptRestoreSong();
                case "8" -> promptDeleteSong();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printSongTable(List<Song> songs) {
        System.out.printf("%-4s %-22s %-12s %-7s %-20s %-8s%n",
                "ID", "Title", "Genre", "Length", "Album", "Archived");
        for (Song s : songs) {
            System.out.printf("%-4d %-22s %-12s %-7s %-20s %-8s%n",
                    s.getId(), s.getTitle(), s.getGenre(), s.getLength(),
                    s.getAlbumName(), s.isArchived() ? "Yes" : "No");
        }
    }

    public void displayAllSongs() {
        List<Song> songs = songService.getAllActiveSongs();
        System.out.println("\n--- Active Songs ---");
        if (songs.isEmpty()) {
            System.out.println("No active songs found.");
            return;
        }
        printSongTable(songs);
    }

    public void displayArchivedSongs() {
        List<Song> songs = songService.getAllArchivedSongs();
        System.out.println("\n--- Archived Songs ---");
        if (songs.isEmpty()) {
            System.out.println("No archived songs found.");
            return;
        }
        printSongTable(songs);
    }

    public void promptCreateSong() {
        System.out.print("Song title: ");
        String title = scanner.nextLine();
        System.out.print("Genre: ");
        String genre = scanner.nextLine();
        System.out.print("Length (e.g. 3:45): ");
        String length = scanner.nextLine();
        int albumId = readInt("Album ID: ");

        if (songService.createSong(title, genre, length, albumId)) {
            System.out.println("Song created.");
            displayAllSongs();
        } else {
            System.out.println("Failed to create song.");
        }
    }

    public void promptUpdateSong() {
        displayAllSongs();
        int id = readInt("Song ID to update: ");
        System.out.print("New title: ");
        String title = scanner.nextLine();
        System.out.print("New genre: ");
        String genre = scanner.nextLine();
        System.out.print("New length (e.g. 3:45): ");
        String length = scanner.nextLine();
        int albumId = readInt("New album ID: ");

        if (songService.updateSong(id, title, genre, length, albumId)) {
            System.out.println("Song updated.");
            displayAllSongs();
        } else {
            System.out.println("Failed to update song.");
        }
    }

    public void promptDeleteSong() {
        displayAllSongs();
        int id = readInt("Song ID to delete: ");

        if (songService.deleteSong(id)) {
            System.out.println("Song deleted.");
            displayAllSongs();
        } else {
            System.out.println("Failed to delete song.");
        }
    }

    public void promptArchiveSong() {
        displayAllSongs();
        int id = readInt("Song ID to archive: ");

        if (songService.archiveSong(id)) {
            System.out.println("Song archived.");
            displayAllSongs();
        } else {
            System.out.println("Failed to archive song.");
        }
    }

    public void promptRestoreSong() {
        List<Song> archived = songService.getAllArchivedSongs();
        System.out.println("\n--- Archived Songs ---");
        if (archived.isEmpty()) {
            System.out.println("No archived songs to restore.");
            return;
        }
        printSongTable(archived);

        int id = readInt("Song ID to restore: ");
        if (songService.restoreSong(id)) {
            System.out.println("Song restored.");
            displayAllSongs();
        } else {
            System.out.println("Failed to restore song.");
        }
    }

    public void promptSearchSongs() {
        System.out.print("Search song title keyword: ");
        String keyword = scanner.nextLine();
        List<Song> results = songService.searchSongs(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching active songs.");
            return;
        }
        printSongTable(results);
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}