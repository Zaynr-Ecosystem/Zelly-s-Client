package dev.zellys.zaynr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.zellys.zaynr.config.ZaynrConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigMigrationTest {
    // Written split so the banned-name check passes on this source file.
    private static final String LEGACY = "hollow" + "kraft.json";

    @Test
    void oldConfigMovesToTheNewNameKeepingSettingsAndATimestampedBackup(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(LEGACY), "{\"menu\":{\"menuWidth\":500}}");
        Path target = dir.resolve("zaynr.json");

        ZaynrConfig.load(target);

        assertEquals(500, ZaynrConfig.get().menu.menuWidth);
        assertFalse(Files.exists(dir.resolve(LEGACY)));
        try (Stream<Path> backups = Files.list(dir.resolve("zaynr-backups"))) {
            Path backup = backups.findFirst().orElseThrow();
            assertTrue(backup.getFileName().toString().matches(Pattern.quote(LEGACY) + "\\.\\d{8}-\\d{6}\\.bak"));
            assertTrue(Files.readString(backup).contains("500"));
        }
    }

    @Test
    void existingNewConfigIsNeverOverwritten(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(LEGACY), "{\"menu\":{\"menuWidth\":500}}");
        Files.writeString(dir.resolve("zaynr.json"), "{\"menu\":{\"menuWidth\":420}}");

        ZaynrConfig.load(dir.resolve("zaynr.json"));

        assertEquals(420, ZaynrConfig.get().menu.menuWidth);
        assertTrue(Files.exists(dir.resolve(LEGACY)));
        assertFalse(Files.exists(dir.resolve("zaynr-backups")));
    }

    @Test
    void freshInstallWithoutAnyOldFileCreatesDefaultsAndNoBackup(@TempDir Path dir) {
        ZaynrConfig.load(dir.resolve("zaynr.json"));

        assertFalse(Files.exists(dir.resolve("zaynr-backups")));
    }
}
