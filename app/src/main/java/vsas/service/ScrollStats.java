package vsas.service;

/** US-16: upload and download totals for one scroll, as shown on the admin stats screen. */
public record ScrollStats(String scrollId, String name, int uploads, int downloads, boolean deleted) {
}
