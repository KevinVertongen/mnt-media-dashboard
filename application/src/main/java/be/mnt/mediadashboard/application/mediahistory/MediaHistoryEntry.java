package be.mnt.mediadashboard.application.mediahistory;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * A media item that was played in MPC-HC.
 *
 * @param key                unique id given by MPC-HC; the file name is not unique, because all DVDs in a drive share the same one
 * @param fileName           path or URL
 * @param title              only known for some files
 * @param position           where playback stopped; not available for DVDs
 * @param audioTrackIndex    selected audio track, 0 is the first; empty when MPC-HC stored none
 * @param subtitleTrackIndex selected subtitle track, 0 is the first; empty when MPC-HC stored none
 */
public record MediaHistoryEntry(
        String key,
        String fileName,
        Optional<String> title,
        Optional<Duration> position,
        Optional<Integer> audioTrackIndex,
        Optional<Integer> subtitleTrackIndex,
        Instant lastOpened) {
}
