package medialearnhub.model;

public class MediaItem {

    private long id;
    private String title;
    private MediaType type;
    private String filePath;
    private String tags;
    private int durationSeconds;
    private long uploaderId;
    private String createdAt;

    public MediaItem() {
    }

    public MediaItem(long id, String title, MediaType type, String filePath, String tags, int durationSeconds,
            long uploaderId, String createdAt) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.filePath = filePath;
        this.tags = tags;
        this.durationSeconds = durationSeconds;
        this.uploaderId = uploaderId;
        this.createdAt = createdAt;
    }

    public MediaItem(String title, MediaType type, String filePath, String tags, int durationSeconds, long uploaderId) {
        this.title = title;
        this.type = type;
        this.filePath = filePath;
        this.tags = tags;
        this.durationSeconds = durationSeconds;
        this.uploaderId = uploaderId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public MediaType getType() {
        return type;
    }

    public void setType(MediaType type) {
        this.type = type;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public long getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(long uploaderId) {
        this.uploaderId = uploaderId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
