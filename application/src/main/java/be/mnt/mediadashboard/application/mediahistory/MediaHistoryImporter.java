package be.mnt.mediadashboard.application.mediahistory;

/**
 * Copies the history of MPC-HC to the database.
 */
public class MediaHistoryImporter {

    private final MediaHistoryReader reader;
    private final PlayedMediaRepository repository;

    public MediaHistoryImporter(final MediaHistoryReader reader, final PlayedMediaRepository repository) {
        this.reader = reader;
        this.repository = repository;
    }

    /**
     * Adds new entries and updates known ones. Entries that MPC-HC no longer has are kept.
     */
    public void importHistory() {
        repository.saveAll(reader.read().stream().map(PlayedMedia::new).toList());
    }
}
