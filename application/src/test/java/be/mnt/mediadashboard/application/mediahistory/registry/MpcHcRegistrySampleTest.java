package be.mnt.mediadashboard.application.mediahistory.registry;

import org.junit.jupiter.api.Test;

import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.EPISODE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MEDIA_HISTORY;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.MOVIE;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.OTHER_DVD;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.STREAM;
import static be.mnt.mediadashboard.application.mediahistory.registry.MpcHcRegistrySample.WITHOUT_FILENAME;
import static org.assertj.core.api.Assertions.assertThat;

class MpcHcRegistrySampleTest {

    private final WindowsRegistry registry = MpcHcRegistrySample.registry();

    @Test
    void holdsSampleEntriesAtTheMediaHistoryLocation() {
        assertThat(registry.subKeys("HKEY_CURRENT_USER\\SOFTWARE\\MPC-HC\\MPC-HC\\MediaHistory"))
                .containsExactlyInAnyOrder(MOVIE, EPISODE, STREAM, DVD, OTHER_DVD, WITHOUT_FILENAME);
    }

    @Test
    void holdsTheValuesOfAnEntry() {
        assertThat(registry.values(MEDIA_HISTORY + "\\" + MOVIE))
                .containsEntry("Title", "Big Buck Bunny")
                .containsEntry("FilePosition", 312_500)
                .containsEntry("LastOpened", "2026-12-28T19:15:30.123Z");
    }
}
