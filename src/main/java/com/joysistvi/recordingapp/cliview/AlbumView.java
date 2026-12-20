package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.service.AlbumService;
import java.util.List;
import java.util.Scanner;

public class AlbumView {
    private final AlbumService albumService;
    private final Scanner scanner;

    public AlbumView(AlbumService albumService, Scanner scanner) {
        this.albumService = albumService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== Albums Menu ===");
            System.out.println("1. View Active Albums");
            System.out.println("2. View Archived Albums");
            System.out.println("3. Create Album");
            System.out.println("4. Update Album");
            System.out.println("5. Search Albums");
            System.out.println("6. Archive Album");
            System.out.println("7. Restore Album");
            System.out.println("8. Delete Album");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> displayAllAlbums();
                case "2" -> displayArchivedAlbums();
                case "3" -> promptCreateAlbum();
                case "4" -> promptUpdateAlbum();
                case "5" -> promptSearchAlbums();
                case "6" -> promptArchiveAlbum();
                case "7" -> promptRestoreAlbum();
                case "8" -> promptDeleteAlbum();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printAlbumTable(List<Album> albums) {
        System.out.printf("%-4s %-24s %-6s %-20s%n", "ID", "Name", "Year", "Artist");
        for (Album a : albums) {
            System.out.printf("%-4d %-24s %-6d %-20s%n",
                    a.getId(), a.getName(), a.getYear(), a.getArtistName());
        }
    }

    public void displayAllAlbums() {
        List<Album> albums = albumService.getAllActiveAlbums();
        System.out.println("\n--- Active Albums ---");
        if (albums.isEmpty()) {
            System.out.println("No active albums found.");
            return;
        }
        printAlbumTable(albums);
    }

    public void displayArchivedAlbums() {
        List<Album> albums = albumService.getAllArchivedAlbums();
        System.out.println("\n--- Archived Albums ---");
        if (albums.isEmpty()) {
            System.out.println("No archived albums found.");
            return;
        }
        printAlbumTable(albums);
    }

    public void promptCreateAlbum() {
        System.out.print("Album name: ");
        String name = scanner.nextLine();
        int year = readInt("Release year: ");
        int artistId = readInt("Artist ID: ");

        if (albumService.createAlbum(name, year, artistId)) {
            System.out.println("Album created.");
            displayAllAlbums();
        } else {
            System.out.println("Failed to create album.");
        }
    }

    public void promptUpdateAlbum() {
        displayAllAlbums();
        int id = readInt("Album ID to update: ");
        System.out.print("New album name: ");
        String name = scanner.nextLine();
        int year = readInt("New release year: ");
        int artistId = readInt("New artist ID: ");

        if (albumService.updateAlbum(id, name, year, artistId)) {
            System.out.println("Album updated.");
            displayAllAlbums();
        } else {
            System.out.println("Failed to update album.");
        }
    }

    public void promptDeleteAlbum() {
        displayAllAlbums();
        int id = readInt("Album ID to delete: ");

        if (albumService.deleteAlbum(id)) {
            System.out.println("Album deleted.");
            displayAllAlbums();
        } else {
            System.out.println("Failed to delete album.");
        }
    }

    public void promptArchiveAlbum() {
        displayAllAlbums();
        int id = readInt("Album ID to archive: ");

        if (albumService.archiveAlbum(id)) {
            System.out.println("Album archived.");
            displayAllAlbums();
        } else {
            System.out.println("Failed to archive album.");
        }
    }

    public void promptRestoreAlbum() {
        List<Album> archived = albumService.getAllArchivedAlbums();
        System.out.println("\n--- Archived Albums ---");
        if (archived.isEmpty()) {
            System.out.println("No archived albums to restore.");
            return;
        }
        printAlbumTable(archived);

        int id = readInt("Album ID to restore: ");
        if (albumService.restoreAlbum(id)) {
            System.out.println("Album restored.");
            displayAllAlbums();
        } else {
            System.out.println("Failed to restore album.");
        }
    }

    public void promptSearchAlbums() {
        System.out.print("Search album keyword: ");
        String keyword = scanner.nextLine();
        List<Album> results = albumService.searchAlbums(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching active albums.");
            return;
        }
        printAlbumTable(results);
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