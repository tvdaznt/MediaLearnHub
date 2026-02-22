package medialearnhub.model;

public class Rating {

    private long id;
    private long userId;
    private long mediaId;
    private int value;
    private String createdAt;

    public Rating() {
    }

    public Rating(long id, long userId, long mediaId, int value, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.mediaId = mediaId;
        this.value = value;
        this.createdAt = createdAt;
    }

    public Rating(long userId, long mediaId, int value) {
        this.userId = userId;
        this.mediaId = mediaId;
        this.value = value;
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

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
