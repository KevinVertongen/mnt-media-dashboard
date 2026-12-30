package be.mnt.mediadashboard.application.mediahistory.registry;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * In-memory registry, so that tests run on any operating system.
 */
public final class FakeWindowsRegistry implements WindowsRegistry {

    private final Key root = new Key();

    /**
     * Creates the key, including missing parent keys, and adds the values to it.
     */
    public FakeWindowsRegistry withKey(final String keyPath, final Map<String, Object> values) {
        Key key = root;
        for (final String name : keyPath.split("\\\\")) {
            key = key.subKeys.computeIfAbsent(name, _ -> new Key());
        }
        key.values.putAll(values);
        return this;
    }

    @Override
    public List<String> subKeys(final String keyPath) {
        return List.copyOf(find(keyPath).subKeys.keySet());
    }

    @Override
    public Map<String, Object> values(final String keyPath) {
        return Collections.unmodifiableMap(find(keyPath).values);
    }

    private Key find(final String keyPath) {
        Key key = root;
        for (final String name : keyPath.split("\\\\")) {
            key = key.subKeys.getOrDefault(name, new Key());
        }
        return key;
    }

    private static final class Key {
        private final Map<String, Key> subKeys = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        private final Map<String, Object> values = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    }
}
