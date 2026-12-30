package be.mnt.mediadashboard.application.mediahistory;

import be.mnt.mediadashboard.application.mediahistory.registry.FakeWindowsRegistry;
import be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.EPISODE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MEDIA_HISTORY;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MOVIE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.OTHER_DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.STREAM;
import static org.assertj.core.api.Assertions.assertThat;

class MediaHistoryReaderTest {

    private final FakeWindowsRegistry registry = MpcHcRegistrySample.registry();
    private final MediaHistoryReader reader = new MediaHistoryReader(registry);

    @Test
    void readsAllValuesOfAnEntry() {
        assertThat(read(MOVIE)).isEqualTo(new MediaHistoryEntry(
                MOVIE,
                "D:\\Movies\\Big Buck Bunny (2008).mkv",
                Optional.of("Big Buck Bunny"),
                Optional.of(Duration.ofMillis(312_500)),
                Optional.of(0),
                Optional.of(1),
                Instant.parse("2026-12-28T19:15:30.123Z")));
    }

    @Test
    void readsEntryWithoutTitle() {
        final MediaHistoryEntry episode = read(EPISODE);

        assertThat(episode.fileName()).isEqualTo("\\\\nas\\Series\\Café Zoë\\S01E01.mkv");
        assertThat(episode.title()).isEmpty();
    }

    @Test
    void readsEntryWithoutTrackIndexes() {
        registry.withKey(MEDIA_HISTORY + "\\no-tracks", Map.of(
                "Filename", "D:\\no-tracks.mkv",
                "LastOpened", "2026-12-30T10:00:00.000Z"));

        assertThat(read("no-tracks").audioTrackIndex()).isEmpty();
        assertThat(read("no-tracks").subtitleTrackIndex()).isEmpty();
    }

    @Test
    void readsDvdsWithTheSameFileNameAsSeparateEntriesWithoutPosition() {
        assertThat(List.of(read(DVD), read(OTHER_DVD))).allSatisfy(dvd -> {
            assertThat(dvd.fileName()).isEqualTo("E:\\VIDEO_TS");
            assertThat(dvd.position()).isEmpty();
        });
    }

    @Test
    void returnsNewestFirstAndSkipsEntryWithoutFileName() {
        assertThat(reader.read()).extracting(MediaHistoryEntry::key)
                .containsExactly(EPISODE, MOVIE, STREAM, DVD, OTHER_DVD);
    }

    @Test
    void skipsEntriesWithoutValidLastOpened() {
        registry.withKey(MEDIA_HISTORY + "\\missing", Map.of("Filename", "D:\\missing.mkv"))
                .withKey(MEDIA_HISTORY + "\\invalid", Map.of("Filename", "D:\\invalid.mkv", "LastOpened", "yesterday"));

        assertThat(reader.read()).hasSize(5).extracting(MediaHistoryEntry::key).doesNotContain("missing", "invalid");
    }

    @Test
    void returnsNothingWhenMpcHcHasNoHistory() {
        assertThat(new MediaHistoryReader(new FakeWindowsRegistry()).read()).isEmpty();
    }

    private MediaHistoryEntry read(final String key) {
        return reader.read().stream().filter(entry -> entry.key().equals(key)).findFirst().orElseThrow();
    }
}
