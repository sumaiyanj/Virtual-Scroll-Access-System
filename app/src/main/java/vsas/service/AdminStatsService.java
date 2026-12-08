package vsas.service;

import vsas.model.ActivityEvent;
import vsas.model.ActivityType;
import vsas.model.Scroll;
import vsas.storage.ScrollRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * US-16: upload and download counts for every scroll that has ever passed through VSAS.
 * Current scrolls use the counters stored on Scroll. Deleted scrolls are rebuilt from the
 * activity log (US-22), so their history is not lost when the owner deletes them.
 */
public class AdminStatsService {

    private final ScrollRepository scrollRepository;
    private final ActivityLogService activityLog; // may be null: then only current scrolls are shown

    public AdminStatsService(ScrollRepository scrollRepository) {
        this(scrollRepository, null);
    }

    /** US-22: with the activity log, deleted scrolls are included too. */
    public AdminStatsService(ScrollRepository scrollRepository, ActivityLogService activityLog) {
        this.scrollRepository = scrollRepository;
        this.activityLog = activityLog;
    }

    /** Stats for every scroll, most downloaded first. */
    public List<ScrollStats> getScrollStats() {
        List<ScrollStats> stats = new ArrayList<>();
        Set<String> currentIds = new LinkedHashSet<>();

        for (Scroll s : scrollRepository.findAll()) {
            currentIds.add(s.getScrollId());
            stats.add(new ScrollStats(s.getScrollId(), s.getName(),
                    s.getUploadCount(), s.getDownloadCount(), false));
        }
        stats.addAll(deletedScrollStats(currentIds));

        stats.sort(Comparator.comparingInt(ScrollStats::downloads).reversed()
                .thenComparing(Comparator.comparingInt(ScrollStats::uploads).reversed())
                .thenComparing(st -> st.name() == null ? "" : st.name().toLowerCase()));
        return stats;
    }

    public int getTotalUploads() {
        return getScrollStats().stream().mapToInt(ScrollStats::uploads).sum();
    }

    public int getTotalDownloads() {
        return getScrollStats().stream().mapToInt(ScrollStats::downloads).sum();
    }

    /** The scroll with the most downloads, if any scroll has been downloaded. */
    public Optional<ScrollStats> getMostDownloaded() {
        return getScrollStats().stream().filter(st -> st.downloads() > 0).findFirst();
    }

    private List<ScrollStats> deletedScrollStats(Set<String> currentIds) {
        List<ScrollStats> deleted = new ArrayList<>();
        if (activityLog == null) {
            return deleted;
        }
        Set<String> goneIds = new LinkedHashSet<>();
        for (ActivityEvent e : activityLog.getAll()) {
            if (e.getScrollId() != null && !currentIds.contains(e.getScrollId())) {
                goneIds.add(e.getScrollId());
            }
        }
        for (String id : goneIds) {
            int uploads = 0;
            int downloads = 0;
            String name = null;
            for (ActivityEvent e : activityLog.forScroll(id)) {
                if (e.getType() == ActivityType.UPLOAD) {
                    uploads++;
                } else if (e.getType() == ActivityType.DOWNLOAD) {
                    downloads++;
                }
                if (e.getScrollName() != null) {
                    name = e.getScrollName(); // keep the latest known name
                }
            }
            deleted.add(new ScrollStats(id, name, uploads, downloads, true));
        }
        return deleted;
    }
}
