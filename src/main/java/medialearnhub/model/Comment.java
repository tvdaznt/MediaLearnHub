package medialearnhub.model;

public class Comment {

    private long id;
    private long userId;
    private long mediaId;
    private String text;
    private String createdAt;

    public Comment() {
    }

    public Comment(long id, long userId, long mediaId, String text, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.mediaId = mediaId;
        this.text = text;
        this.createdAt = createdAt;
    }

    public Comment(long userId, long mediaId, String text) {
        this.userId = userId;
        this.mediaId = mediaId;
        this.text = text;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getMediaId() {
        return mediaId;
    }

    public void setMediaId(long mediaId) {
        this.mediaId = mediaId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
