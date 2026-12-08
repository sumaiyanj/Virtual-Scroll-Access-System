package vsas.model;

/**
 * US-22: one entry in the activity log (who did what, to which scroll, and when).
 * Stored as JSON in data/activity_log.json, like users and scrolls.
 */
public class ActivityEvent {
    private String timestamp;   // e.g. 2026-10-29 13:05:12
    private ActivityType type;
    private String username;
    private String scrollId;    // null for login/logout events
    private String scrollName;  // null for login/logout events
    private String details;

    private ActivityEvent() { } // needed by Gson when loading from file

    public ActivityEvent(String timestamp, ActivityType type, String username,
                         String scrollId, String scrollName, String details) {
        this.timestamp = timestamp;
        this.type = type;
        this.username = username;
        this.scrollId = scrollId;
        this.scrollName = scrollName;
        this.details = details;
    }

    public String getTimestamp() { return timestamp; }
    public ActivityType getType() { return type; }
    public String getUsername() { return username; }
    public String getScrollId() { return scrollId; }
    public String getScrollName() { return scrollName; }
    public String getDetails() { return details; }

    /** One readable line for the admin's activity log screen. */
    public String describe() {
        StringBuilder line = new StringBuilder();
        line.append(timestamp).append("  ")
            .append(String.format("%-12s", type)).append("  ")
            .append(username == null || username.isBlank() ? "(unknown)" : username);
        if (scrollId != null) {
            line.append("  ").append(scrollId);
            if (scrollName != null) {
                line.append(" \"").append(scrollName).append("\"");
            }
        }
        if (details != null && !details.isBlank()) {
            line.append("  - ").append(details);
        }
        return line.toString();
    }
}
