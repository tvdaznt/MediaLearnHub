package medialearnhub.model;

public class PlaylistItem {

    private long id;
    private long playlistId;
    private long mediaId;
    private String addedAt;

    public PlaylistItem() {
    }

    public PlaylistItem(long id, long playlistId, long mediaId, String addedAt) {
        this.id = id;
        this.playlistId = playlistId;
        this.mediaId = mediaId;
        this.addedAt = addedAt;
    }

    public PlaylistItem(long playlistId, long mediaId) {
        this.playlistId = playlistId;
        this.mediaId = mediaId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(long playlistId) {
        this.playlistId = playlistId;
    }

    public long getMediaId() {
        return mediaId;
    }

    public void setMediaId(long mediaId) {
        this.mediaId = mediaId;
    }

    public String getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(String addedAt) {
        this.addedAt = addedAt;
    }
}
