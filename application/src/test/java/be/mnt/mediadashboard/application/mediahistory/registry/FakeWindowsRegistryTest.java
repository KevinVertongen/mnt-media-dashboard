package be.mnt.mediadashboard.application.mediahistory.registry;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FakeWindowsRegistryTest {

    private final WindowsRegistry registry = new FakeWindowsRegistry()
            .withKey("HKEY_CURRENT_USER\\SOFTWARE\\Vendor\\First", Map.of("Name", "one", "Count", 1))
            .withKey("HKEY_CURRENT_USER\\SOFTWARE\\Vendor\\a/b+c", Map.of());

    @Test
    void listsOnlyDirectSubKeysByName() {
        assertThat(registry.subKeys("HKEY_CURRENT_USER\\SOFTWARE\\Vendor")).containsExactlyInAnyOrder("First", "a/b+c");
        assertThat(registry.subKeys("HKEY_CURRENT_USER\\SOFTWARE")).containsExactly("Vendor");
    }

    @Test
    void returnsValuesWithTheirType() {
        assertThat(registry.values("HKEY_CURRENT_USER\\SOFTWARE\\Vendor\\First"))
                .containsOnly(Map.entry("Name", "one"), Map.entry("Count", 1));
    }

    @Test
    void ignoresCaseLikeWindows() {
        assertThat(registry.subKeys("hkey_current_user\\software\\VENDOR")).hasSize(2);
        assertThat(registry.values("hkey_current_user\\software\\vendor\\first").get("NAME")).isEqualTo("one");
    }

    @Test
    void treatsMissingKeyAsEmpty() {
        assertThat(registry.subKeys("HKEY_CURRENT_USER\\SOFTWARE\\Missing")).isEmpty();
        assertThat(registry.values("HKEY_CURRENT_USER\\SOFTWARE\\Missing")).isEmpty();
    }
}
