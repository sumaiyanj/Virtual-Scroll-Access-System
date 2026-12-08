package vsas.model;

public class Scroll {
    private String scrollId;
    private String name;
    private String uploaderId;
    private String uploadDate; // ISO format, e.g. 2026-10-14
    private String filePath;
    private int downloadCount;
    // US-16: 1 for the first upload, +1 each time the owner replaces the file.
    // Starts at 1 so scrolls saved before this field existed still load with 1 upload.
    private int uploadCount = 1;

    private Scroll() { } // needed by Gson when loading from file

    public Scroll(String scrollId, String name, String uploaderId,
                  String uploadDate, String filePath) {
        this.scrollId = scrollId;
        this.name = name;
        this.uploaderId = uploaderId;
        this.uploadDate = uploadDate;
        this.filePath = filePath;
        this.downloadCount = 0;
        this.uploadCount = 1;
    }

    public String getScrollId() { return scrollId; }
    public String getName() { return name; }
    public void setName(String name) {this.name = name;}
    public String getUploaderId() { return uploaderId; }
    public String getUploadDate() { return uploadDate; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) {this.filePath = filePath;}
    public int getDownloadCount() { return downloadCount; }
    public void incrementDownloadCount() {downloadCount++;}
    public int getUploadCount() { return uploadCount; }
    public void incrementUploadCount() { uploadCount++; }
}