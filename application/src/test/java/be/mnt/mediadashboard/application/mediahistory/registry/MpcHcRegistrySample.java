package be.mnt.mediadashboard.application.mediahistory.registry;

import java.util.Map;

/**
 * A registry with the media history of MPC-HC, in the format written by
 * CRecentFileListWithMoreInfo::WriteMediaHistoryEntry in AppSettings.cpp of clsid2/mpc-hc.
 * <p>
 * There is one subkey per media item, named after the first 12 characters of the Base64 SHA-1 of the lower case file
 * name, or "DVD" and the disc id. LastOpened is in UTC, FilePosition in milliseconds. Only Filename is required.
 */
public final class MpcHcRegistrySample {

    public static final String MEDIA_HISTORY = "HKEY_CURRENT_USER\\SOFTWARE\\MPC-HC\\MPC-HC\\MediaHistory";

    public static final String MOVIE = "FeeTYHHLev74";
    public static final String EPISODE = "p/gHiVP5nh3q";
    public static final String STREAM = "xztkMdTV/eyA";
    public static final String DVD = "DVD1234567890123456789";
    public static final String OTHER_DVD = "DVD987654321098765432";
    public static final String WITHOUT_FILENAME = "AAAAAAAAAAAA";

    private MpcHcRegistrySample() {
    }

    public static FakeWindowsRegistry registry() {
        return new FakeWindowsRegistry()
                .withKey(MEDIA_HISTORY, Map.of("LastAdded", 1798574462))
                .withKey(MEDIA_HISTORY + "\\" + MOVIE, Map.of(
                        "Filename", "D:\\Movies\\Big Buck Bunny (2008).mkv",
                        "Title", "Big Buck Bunny",
                        "FilePosition", 312_500,
                        "AudioTrackIndex", 0,
                        "SubtitleTrackIndex", 1,
                        "LastOpened", "2026-12-28T19:15:30.123Z"))
                // network path, accents, external subtitle and no title
                .withKey(MEDIA_HISTORY + "\\" + EPISODE, Map.of(
                        "Filename", "\\\\nas\\Series\\Café Zoë\\S01E01.mkv",
                        "Sub001", "\\\\nas\\Series\\Café Zoë\\S01E01.srt",
                        "FilePosition", 0,
                        "AudioTrackIndex", 0,
                        "LastOpened", "2026-12-29T20:01:02.003Z"))
                .withKey(MEDIA_HISTORY + "\\" + STREAM, Map.of(
                        "Filename", "https://example.com/streams/sample.m3u8",
                        "Title", "Sample stream",
                        "FilePosition", 0,
                        "AudioTrackIndex", 0,
                        "LastOpened", "2026-12-27T10:00:00.000Z"))
                // DVDs have a DVDPosition instead of a FilePosition, and all share the same Filename: only the key differs
                .withKey(MEDIA_HISTORY + "\\" + DVD, Map.of(
                        "Filename", "E:\\VIDEO_TS",
                        "DVDPosition", "1581e97df410221101000000002a0a00",
                        "AudioTrackIndex", 0,
                        "LastOpened", "2026-12-20T21:30:00.500Z"))
                .withKey(MEDIA_HISTORY + "\\" + OTHER_DVD, Map.of(
                        "Filename", "E:\\VIDEO_TS",
                        "DVDPosition", "78b4f8495fdab40d07000000010d2616",
                        "AudioTrackIndex", 0,
                        "LastOpened", "2026-12-12T15:00:00.250Z"))
                // MPC-HC itself skips entries without a file name
                .withKey(MEDIA_HISTORY + "\\" + WITHOUT_FILENAME, Map.of(
                        "FilePosition", 1_000,
                        "LastOpened", "2026-12-01T08:00:00.000Z"));
    }
}
