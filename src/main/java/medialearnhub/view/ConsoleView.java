package medialearnhub.view;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import medialearnhub.model.Comment;
import medialearnhub.model.MediaItem;
import medialearnhub.model.MediaType;
import medialearnhub.model.Playlist;
import medialearnhub.model.Role;
import medialearnhub.model.User;

public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    public int showGuestMenu() {
        System.out.println();
        System.out.println("=== MediaLearn Hub ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        return askInt("Choose option: ");
    }

    public int showUserMenu(boolean creator) {
        System.out.println();
        System.out.println(creator ? "=== Creator Menu ===" : "=== Viewer Menu ===");
        System.out.println("1. Browse Library");
        System.out.println("2. Search Media");
        System.out.println("3. Filter Media by Type");
        System.out.println("4. Play Media");
        System.out.println("5. Create Playlist");
        System.out.println("6. Add Media to Playlist");
        System.out.println("7. View Playlist Contents");
        System.out.println("8. Comment on Media");
        System.out.println("9. Rate Media");
        if (creator) {
            System.out.println("10. Upload Media");
            System.out.println("11. Edit My Media");
            System.out.println("12. Logout");
        } else {
            System.out.println("10. Logout");
        }
        return askInt("Choose option: ");
    }

    public int showAdminMenu() {
        System.out.println();
        System.out.println("=== Admin Menu ===");
        System.out.println("1. Browse Library");
        System.out.println("2. Search Media");
        System.out.println("3. Filter Media by Type");
        System.out.println("4. Delete Media");
        System.out.println("5. Manage Users");
        System.out.println("6. View Reports");
        System.out.println("7. Logout");
        return askInt("Choose option: ");
    }

    public int showManageUsersMenu() {
        System.out.println();
        System.out.println("--- Manage Users ---");
        System.out.println("1. List Users");
        System.out.println("2. Deactivate User");
        System.out.println("0. Back");
        return askInt("Choose option: ");
    }

    public String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int askInt(String prompt) {
        while (true) {
            String raw = ask(prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                showError("Enter a valid number.");
            }
        }
    }

    public long askLong(String prompt) {
        while (true) {
            String raw = ask(prompt);
            try {
                return Long.parseLong(raw);
            } catch (NumberFormatException ex) {
                showError("Enter a valid integer id.");
            }
        }
    }

    public Role askRegistrationRole() {
        while (true) {
            System.out.println("Select role:");
            System.out.println("1. Viewer");
            System.out.println("2. Creator");
            int choice = askInt("Choose option: ");
            if (choice == 1) {
                return Role.VIEWER;
            }
            if (choice == 2) {
                return Role.CREATOR;
            }
            showError("Invalid role selection.");
        }
    }

    public MediaType askMediaType() {
        while (true) {
            System.out.println("Select media type:");
            System.out.println("1. VIDEO");
            System.out.println("2. AUDIO");
            System.out.println("3. IMAGE");
            int choice = askInt("Choose option: ");
            if (choice == 1) {
                return MediaType.VIDEO;
            }
            if (choice == 2) {
                return MediaType.AUDIO;
            }
            if (choice == 3) {
                return MediaType.IMAGE;
            }
            showError("Invalid media type selection.");
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String message) {
        System.out.println("Error: " + message);
    }

    public void showMediaList(List<MediaItem> items, Map<Long, Double> avgRatings) {
        if (items == null || items.isEmpty()) {
            System.out.println("No media found.");
            return;
        }
        System.out.println();
        System.out.println("--- Media Library ---");
        for (MediaItem item : items) {
            double avg = avgRatings.getOrDefault(item.getId(), 0.0);
            System.out.printf("ID: %d | %s | %s | Path: %s | Tags: %s | Duration: %ds | Uploader: %d | Avg: %.2f%n",
                    item.getId(),
                    item.getTitle(),
                    item.getType().name(),
                    item.getFilePath(),
                    item.getTags(),
                    item.getDurationSeconds(),
                    item.getUploaderId(),
                    avg);
        }
    }

    public void showPlaylists(List<Playlist> playlists) {
        if (playlists == null || playlists.isEmpty()) {
            System.out.println("No playlists found.");
            return;
        }
        System.out.println("--- Your Playlists ---");
        for (Playlist playlist : playlists) {
            System.out.printf("ID: %d | Name: %s | Created: %s%n",
                    playlist.getId(), playlist.getName(), playlist.getCreatedAt());
        }
    }

    public void showUsers(List<User> users) {
        if (users == null || users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        System.out.println("--- Users ---");
        for (User user : users) {
            System.out.printf("ID: %d | Name: %s | Email: %s | Role: %s | Active: %s%n",
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name(),
                    user.isActive() ? "YES" : "NO");
        }
    }

    public void showComments(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            System.out.println("No comments yet for this media.");
            return;
        }
        System.out.println("--- Comments ---");
        for (Comment comment : comments) {
            System.out.printf("User %d | %s | %s%n",
                    comment.getUserId(),
                    comment.getCreatedAt(),
                    comment.getText());
        }
    }

    public void showReport(String title, List<String> rows) {
        System.out.println();
        System.out.println("--- " + title + " ---");
        if (rows == null || rows.isEmpty()) {
            System.out.println("No data.");
            return;
        }
        for (String row : rows) {
            System.out.println(row);
        }
    }
}
