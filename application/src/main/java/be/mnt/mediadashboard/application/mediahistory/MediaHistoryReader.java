package be.mnt.mediadashboard.application.mediahistory;

import be.mnt.mediadashboard.application.mediahistory.registry.WindowsRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the recently played media of MPC-HC from the Windows registry.
 */
public class MediaHistoryReader {

    private static final Logger LOG = LoggerFactory.getLogger(MediaHistoryReader.class);
    private static final String MEDIA_HISTORY = "HKEY_CURRENT_USER\\SOFTWARE\\MPC-HC\\MPC-HC\\MediaHistory";

    private final WindowsRegistry registry;

    public MediaHistoryReader(final WindowsRegistry registry) {
        this.registry = registry;
    }

    /**
     * @return the valid entries, most recently opened first
     */
    public List<MediaHistoryEntry> read() {
        return registry.subKeys(MEDIA_HISTORY).stream()
                .map(this::readEntry)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(MediaHistoryEntry::lastOpened).reversed())
                .toList();
    }

    private Optional<MediaHistoryEntry> readEntry(final String key) {
        final Map<String, Object> values = registry.values(MEDIA_HISTORY + "\\" + key);
        final Optional<String> fileName = value(values, "Filename", String.class);
        final Optional<Instant> lastOpened = value(values, "LastOpened", String.class).flatMap(MediaHistoryReader::parse);

        if (fileName.isEmpty() || lastOpened.isEmpty()) {
            LOG.warn("Skipping media history entry {}: no file name or no valid last opened time", key);
            return Optional.empty();
        }
        return Optional.of(new MediaHistoryEntry(
                key,
                fileName.get(),
                value(values, "Title", String.class),
                value(values, "FilePosition", Integer.class).map(Duration::ofMillis),
                value(values, "AudioTrackIndex", Integer.class),
                value(values, "SubtitleTrackIndex", Integer.class),
                lastOpened.get()));
    }

    private static <T> Optional<T> value(final Map<String, Object> values, final String name, final Class<T> type) {
        return Optional.ofNullable(values.get(name)).filter(type::isInstance).map(type::cast);
    }

    private static Optional<Instant> parse(final String timestamp) {
        try {
            return Optional.of(Instant.parse(timestamp));
        } catch (final DateTimeParseException _) {
            return Optional.empty();
        }
    }
}
