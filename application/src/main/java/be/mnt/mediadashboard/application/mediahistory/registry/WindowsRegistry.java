package be.mnt.mediadashboard.application.mediahistory.registry;

import java.util.List;
import java.util.Map;

/**
 * Read-only view of the Windows registry.
 * <p>
 * Key paths start with the full hive name. Key and value names are case-insensitive.
 * A key that does not exist is treated as an empty key.
 */
public interface WindowsRegistry {

    /**
     * @return the names, not the full paths, of the direct subkeys
     */
    List<String> subKeys(String keyPath);

    /**
     * @return the values of the key by name: REG_SZ as {@link String}, REG_DWORD as {@link Integer}
     */
    Map<String, Object> values(String keyPath);
}
