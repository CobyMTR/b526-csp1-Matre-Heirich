package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;
import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n--- Playlist Management ---");
            System.out.println("1. View active playlists");
            System.out.println("2. Create a playlist");
            System.out.println("3. Update a playlist");
            System.out.println("4. Search playlists");
            System.out.println("5. Archive a playlist");
            System.out.println("6. Restore a playlist");
            System.out.println("7. Permanently delete a playlist");
            System.out.println("0. Back to dashboard");

            int choice = promptForInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> display(playlistService.getAllActivePlaylists(), "No active playlists found.");
                    case 2 -> create();
                    case 3 -> update();
                    case 4 -> search();
                    case 5 -> archive();
                    case 6 -> restore();
                    case 7 -> delete();
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void create() {
        String name = promptForString("Playlist name: ");
        int userId = promptForInt("Owner user ID: ");
        report(playlistService.createPlaylist(name, userId), "Playlist created.", "Could not create playlist.");
    }

    private void update() {
        display(playlistService.getAllActivePlaylists(), "No active playlists found.");
        int id = promptForInt("Playlist ID to update: ");
        String name = promptForString("New name: ");
        int userId = promptForInt("New owner user ID: ");
        report(playlistService.updatePlaylist(id, name, userId), "Playlist updated.", "Playlist not found or not updated.");
    }

    private void search() {
        String keyword = promptForString("Search keyword: ");
        display(playlistService.searchPlaylists(keyword), "No playlists match your search.");
    }

    private void archive() {
        display(playlistService.getAllActivePlaylists(), "No active playlists found.");
        int id = promptForInt("Playlist ID to archive: ");
        report(playlistService.archivePlaylist(id), "Playlist archived.", "Playlist not found.");
    }

    private void restore() {
        List<Playlist> archived = playlistService.getAllArchivedPlaylists();
        if (archived.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return;
        }
        display(archived, "");
        int id = promptForInt("Playlist ID to restore: ");
        report(playlistService.restorePlaylist(id), "Playlist restored.", "Playlist not found.");
    }

    private void delete() {
        int id = promptForInt("Playlist ID to permanently delete: ");
        System.out.print("This cannot be undone. Type 'yes' to confirm: ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        report(playlistService.deletePlaylist(id), "Playlist deleted.", "Playlist not found.");
    }

    private void display(List<Playlist> playlists, String emptyMessage) {
        if (playlists.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        System.out.printf("%-5s %-30s %-8s %-20s%n", "ID", "Name", "UserID", "Owner");
        for (Playlist p : playlists) {
            System.out.printf("%-5d %-30s %-8d %-20s%n", p.getId(), p.getName(), p.getUserId(),
                    p.getUsername() == null ? "-" : p.getUsername());
        }
    }

    private void report(boolean ok, String success, String failure) {
        System.out.println(ok ? success : failure);
    }

    private String promptForString(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private int promptForInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}