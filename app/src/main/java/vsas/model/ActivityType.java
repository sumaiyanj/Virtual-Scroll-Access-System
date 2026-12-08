package vsas.model;

/** US-22: the kinds of activity recorded in the admin activity log. */
public enum ActivityType {
    LOGIN,
    LOGIN_FAILED,
    LOGOUT,
    UPLOAD,
    DOWNLOAD,
    EDIT,
    DELETE
}
