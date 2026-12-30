package be.mnt.mediadashboard.application.mediahistory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * The stored form of a {@link MediaHistoryEntry}. It is kept when MPC-HC removes the entry from its own history.
 */
@Entity
public class PlayedMedia {

    @Id
    @Column(name = "media_key")
    private String key;
    private String fileName;
    private String title;
    private Long positionMillis;
    private Integer audioTrackIndex;
    private Integer subtitleTrackIndex;
    private Instant lastOpened;

    protected PlayedMedia() {
    }

    public PlayedMedia(final MediaHistoryEntry entry) {
        this.key = entry.key();
        this.fileName = entry.fileName();
        this.title = entry.title().orElse(null);
        this.positionMillis = entry.position().map(Duration::toMillis).orElse(null);
        this.audioTrackIndex = entry.audioTrackIndex().orElse(null);
        this.subtitleTrackIndex = entry.subtitleTrackIndex().orElse(null);
        this.lastOpened = entry.lastOpened();
    }

    public String getKey() {
        return key;
    }

    public String getFileName() {
        return fileName;
    }

    public Optional<String> getTitle() {
        return Optional.ofNullable(title);
    }

    public Optional<Duration> getPosition() {
        return Optional.ofNullable(positionMillis).map(Duration::ofMillis);
    }

    public Optional<Integer> getAudioTrackIndex() {
        return Optional.ofNullable(audioTrackIndex);
    }

    public Optional<Integer> getSubtitleTrackIndex() {
        return Optional.ofNullable(subtitleTrackIndex);
    }

    public Instant getLastOpened() {
        return lastOpened;
    }
}
