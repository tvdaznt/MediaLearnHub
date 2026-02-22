package medialearnhub.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import medialearnhub.dao.CommentDao;
import medialearnhub.dao.MediaItemDao;
import medialearnhub.dao.PlaylistDao;
import medialearnhub.dao.PlaylistItemDao;
import medialearnhub.dao.RatingDao;
import medialearnhub.dao.UserDao;
import medialearnhub.model.Comment;
import medialearnhub.model.MediaItem;
import medialearnhub.model.MediaType;
import medialearnhub.model.Playlist;
import medialearnhub.model.Role;
import medialearnhub.model.User;
import medialearnhub.service.AdminService;
import medialearnhub.service.AuthService;
import medialearnhub.service.InteractionService;
import medialearnhub.service.MediaService;
import medialearnhub.service.PlaylistService;
import medialearnhub.view.ConsoleView;

public class MainController {

    private final ConsoleView view;
    private final AuthService authService;
    private final MediaService mediaService;
    private final PlaylistService playlistService;
    private final InteractionService interactionService;
    private final AdminService adminService;

    private User currentUser;

    public MainController(ConsoleView view) {
        this.view = view;

        UserDao userDao = new UserDao();
        MediaItemDao mediaItemDao = new MediaItemDao();
        PlaylistDao playlistDao = new PlaylistDao();
        PlaylistItemDao playlistItemDao = new PlaylistItemDao();
        CommentDao commentDao = new CommentDao();
        RatingDao ratingDao = new RatingDao();

        this.authService = new AuthService(userDao);
        this.mediaService = new MediaService(mediaItemDao);
        this.playlistService = new PlaylistService(playlistDao, playlistItemDao, mediaItemDao);
        this.interactionService = new InteractionService(commentDao, ratingDao, mediaItemDao);
        this.adminService = new AdminService(userDao, mediaItemDao);
    }

    public void start() {
        authService.ensureDefaultAdmin();
        view.showMessage("Default admin ready: admin@medialearn.com / Admin123");

        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = handleGuestMenu();
                } else if (currentUser.getRole() == Role.ADMIN) {
                    handleAdminMenu();
                } else {
                    handleViewerCreatorMenu();
                }
            } catch (RuntimeException ex) {
                view.showError(ex.getMessage());
            }
        }
        view.showMessage("Goodbye.");
    }

    private boolean handleGuestMenu() {
        int choice = view.showGuestMenu();
        switch (choice) {
            case 1 -> registerFlow();
            case 2 -> loginFlow();
            case 3 -> {
                return false;
            }
            default -> view.showError("Invalid option.");
        }
        return true;
    }

    private void registerFlow() {
        String name = view.ask("Name: ");
        String email = view.ask("Email: ");
        String password = view.ask("Password: ");
        Role role = view.askRegistrationRole();
        authService.register(name, email, password, role);
        view.showMessage("Registration successful. You can now login.");
    }

    private void loginFlow() {
        String email = view.ask("Email: ");
        String password = view.ask("Password: ");
        Optional<User> userOpt = authService.login(email, password);
        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            view.showMessage("Welcome, " + currentUser.getName() + " (" + currentUser.getRole().name() + ")");
        } else {
            view.showError("Invalid email or password.");
        }
    }

    private void handleViewerCreatorMenu() {
        boolean creator = currentUser.getRole() == Role.CREATOR;
        int choice = view.showUserMenu(creator);

        if (!creator) {
            handleViewerChoice(choice);
            return;
        }
        handleCreatorChoice(choice);
    }

    private void handleViewerChoice(int choice) {
        switch (choice) {
            case 1 -> browseFlow();
            case 2 -> searchFlow();
            case 3 -> filterFlow();
            case 4 -> playFlow();
            case 5 -> createPlaylistFlow();
            case 6 -> addToPlaylistFlow();
            case 7 -> viewPlaylistFlow();
            case 8 -> commentFlow();
            case 9 -> rateFlow();
            case 10 -> logout();
            default -> view.showError("Invalid option.");
        }
    }

    private void handleCreatorChoice(int choice) {
        switch (choice) {
            case 1 -> browseFlow();
            case 2 -> searchFlow();
            case 3 -> filterFlow();
            case 4 -> playFlow();
            case 5 -> createPlaylistFlow();
            case 6 -> addToPlaylistFlow();
            case 7 -> viewPlaylistFlow();
            case 8 -> commentFlow();
            case 9 -> rateFlow();
            case 10 -> uploadFlow();
            case 11 -> editOwnMediaFlow();
            case 12 -> logout();
            default -> view.showError("Invalid option.");
        }
    }

    private void handleAdminMenu() {
        int choice = view.showAdminMenu();
        switch (choice) {
            case 1 -> browseFlow();
            case 2 -> searchFlow();
            case 3 -> filterFlow();
            case 4 -> deleteMediaFlow();
            case 5 -> manageUsersFlow();
            case 6 -> reportFlow();
            case 7 -> logout();
            default -> view.showError("Invalid option.");
        }
    }

    private void browseFlow() {
        List<MediaItem> media = mediaService.browseLibrary();
        Map<Long, Double> averages = interactionService.getAverageRatingsForAllMedia();
        view.showMediaList(media, averages);
    }

    private void searchFlow() {
        String keyword = view.ask("Search keyword (title/tags): ");
        List<MediaItem> result = mediaService.searchMedia(keyword);
        Map<Long, Double> averages = interactionService.getAverageRatingsForAllMedia();
        view.showMediaList(result, averages);
    }

    private void filterFlow() {
        MediaType type = view.askMediaType();
        List<MediaItem> result = mediaService.filterByType(type);
        Map<Long, Double> averages = interactionService.getAverageRatingsForAllMedia();
        view.showMediaList(result, averages);
    }

    private void playFlow() {
        long mediaId = view.askLong("Media ID to play: ");
        Optional<MediaItem> mediaOpt = mediaService.getMediaById(mediaId);
        if (mediaOpt.isEmpty()) {
            view.showError("Media not found.");
            return;
        }
        MediaItem media = mediaOpt.get();
        view.showMessage("Playing [" + media.getTitle() + "] from [" + media.getFilePath() + "]");
        List<Comment> comments = interactionService.getCommentsForMedia(mediaId);
        view.showComments(comments);
    }

    private void uploadFlow() {
        String title = view.ask("Title: ");
        MediaType type = view.askMediaType();
        String filePath = view.ask("File path: ");
        String tags = view.ask("Tags (comma-separated): ");
        int duration = view.askInt("Duration in seconds: ");
        long mediaId = mediaService.uploadMedia(currentUser, title, type, filePath, tags, duration);
        view.showMessage("Media uploaded successfully with ID: " + mediaId);
    }

    private void editOwnMediaFlow() {
        long mediaId = view.askLong("Media ID to edit: ");
        String title = view.ask("New title: ");
        MediaType type = view.askMediaType();
        String filePath = view.ask("New file path: ");
        String tags = view.ask("New tags: ");
        int duration = view.askInt("New duration in seconds: ");
        boolean updated = mediaService.editOwnMedia(currentUser, mediaId, title, type, filePath, tags, duration);
        if (updated) {
            view.showMessage("Media updated successfully.");
        } else {
            view.showError("No media updated.");
        }
    }

    private void deleteMediaFlow() {
        long mediaId = view.askLong("Media ID to delete: ");
        boolean deleted = mediaService.deleteMedia(currentUser, mediaId);
        if (deleted) {
            view.showMessage("Media deleted successfully.");
        } else {
            view.showError("Media not found.");
        }
    }

    private void createPlaylistFlow() {
        String name = view.ask("Playlist name: ");
        long playlistId = playlistService.createPlaylist(currentUser, name);
        view.showMessage("Playlist created with ID: " + playlistId);
    }

    private void addToPlaylistFlow() {
        List<Playlist> playlists = playlistService.getUserPlaylists(currentUser);
        view.showPlaylists(playlists);
        long playlistId = view.askLong("Playlist ID: ");
        long mediaId = view.askLong("Media ID to add: ");
        playlistService.addMediaToPlaylist(currentUser, playlistId, mediaId);
        view.showMessage("Media added to playlist.");
    }

    private void viewPlaylistFlow() {
        List<Playlist> playlists = playlistService.getUserPlaylists(currentUser);
        view.showPlaylists(playlists);
        long playlistId = view.askLong("Playlist ID to view: ");
        List<MediaItem> media = playlistService.getPlaylistContents(currentUser, playlistId);
        Map<Long, Double> averages = interactionService.getAverageRatingsForAllMedia();
        view.showMediaList(media, averages);

        String removeChoice = view.ask("Remove media from this playlist? (y/n): ");
        if ("y".equalsIgnoreCase(removeChoice)) {
            long mediaId = view.askLong("Media ID to remove: ");
            playlistService.removeMediaFromPlaylist(currentUser, playlistId, mediaId);
            view.showMessage("Media removed from playlist.");
        }
    }

    private void commentFlow() {
        long mediaId = view.askLong("Media ID: ");
        String text = view.ask("Comment text: ");
        interactionService.addComment(currentUser, mediaId, text);
        view.showMessage("Comment added.");
    }

    private void rateFlow() {
        long mediaId = view.askLong("Media ID: ");
        int value = view.askInt("Rating (1..5): ");
        interactionService.rateMedia(currentUser, mediaId, value);
        double avg = interactionService.getAverageRating(mediaId);
        view.showMessage(String.format("Rating saved. New average: %.2f", avg));
    }

    private void manageUsersFlow() {
        while (true) {
            int choice = view.showManageUsersMenu();
            switch (choice) {
                case 1 -> {
                    List<User> users = adminService.listUsers(currentUser);
                    view.showUsers(users);
                }
                case 2 -> {
                    long userId = view.askLong("User ID to deactivate: ");
                    boolean updated = adminService.deactivateUser(currentUser, userId);
                    if (updated) {
                        view.showMessage("User deactivated.");
                    } else {
                        view.showError("User not found or cannot be deactivated.");
                    }
                }
                case 0 -> {
                    return;
                }
                default -> view.showError("Invalid option.");
            }
        }
    }

    private void reportFlow() {
        view.showReport("Top Rated Media", adminService.getTopRatedMediaReport(currentUser));
        view.showReport("Most Commented Media", adminService.getMostCommentedMediaReport(currentUser));
        view.showReport("Media Count Per Creator", adminService.getMediaCountPerCreatorReport(currentUser));
    }

    private void logout() {
        view.showMessage("Logged out: " + currentUser.getEmail());
        currentUser = null;
    }
}
