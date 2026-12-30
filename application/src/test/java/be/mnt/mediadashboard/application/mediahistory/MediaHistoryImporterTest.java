package be.mnt.mediadashboard.application.mediahistory;

import be.mnt.mediadashboard.application.mediahistory.registry.FakeWindowsRegistry;
import be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.EPISODE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MEDIA_HISTORY;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MOVIE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.OTHER_DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.STREAM;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class MediaHistoryImporterTest {

    @Autowired
    private PlayedMediaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private final FakeWindowsRegistry registry = MpcHcRegistrySample.registry();

    @BeforeEach
    void importSample() {
        importFrom(registry);
    }

    @Test
    void storesAllValuesOfAnEntry() {
        final PlayedMedia movie = repository.findById(MOVIE).orElseThrow();

        assertThat(movie.getFileName()).isEqualTo("D:\\Movies\\Big Buck Bunny (2008).mkv");
        assertThat(movie.getTitle()).contains("Big Buck Bunny");
        assertThat(movie.getPosition()).contains(Duration.ofMillis(312_500));
        assertThat(movie.getAudioTrackIndex()).contains(0);
        assertThat(movie.getSubtitleTrackIndex()).contains(1);
        assertThat(movie.getLastOpened()).isEqualTo(Instant.parse("2026-12-28T19:15:30.123Z"));
    }

    @Test
    void storesMissingValuesAsEmpty() {
        assertThat(repository.findById(EPISODE).orElseThrow().getTitle()).isEmpty();
        assertThat(repository.findById(DVD).orElseThrow().getPosition()).isEmpty();
        assertThat(repository.findById(DVD).orElseThrow().getSubtitleTrackIndex()).isEmpty();
    }

    @Test
    void listsMostRecentlyOpenedFirst() {
        assertThat(repository.findAllByOrderByLastOpenedDesc()).extracting(PlayedMedia::getKey)
                .containsExactly(EPISODE, MOVIE, STREAM, DVD, OTHER_DVD);
    }

    @Test
    void updatesKnownEntryInsteadOfAddingItAgain() {
        registry.withKey(MEDIA_HISTORY + "\\" + MOVIE, Map.of(
                "FilePosition", 400_000,
                "LastOpened", "2026-12-30T18:00:00.000Z"));

        importFrom(registry);

        assertThat(repository.count()).isEqualTo(5);
        final PlayedMedia movie = repository.findById(MOVIE).orElseThrow();
        assertThat(movie.getPosition()).contains(Duration.ofMillis(400_000));
        assertThat(movie.getLastOpened()).isEqualTo(Instant.parse("2026-12-30T18:00:00.000Z"));
    }

    @Test
    void keepsEntriesThatMpcHcRemoved() {
        importFrom(new FakeWindowsRegistry());

        assertThat(repository.count()).isEqualTo(5);
    }

    private void importFrom(final FakeWindowsRegistry source) {
        new MediaHistoryImporter(new MediaHistoryReader(source), repository).importHistory();
        // read back from the database instead of the persistence context
        entityManager.flush();
        entityManager.clear();
    }
}
