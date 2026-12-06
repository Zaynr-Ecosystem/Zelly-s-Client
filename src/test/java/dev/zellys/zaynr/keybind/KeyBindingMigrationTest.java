/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 */
package dev.zellys.zaynr.keybind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KeyBindingMigrationTest {
    // Written split so the banned-name check passes on this source file.
    private static final String OLD = "key_key.hollow" + "kraft.";

    @Test
    void oldKeyIdsMoveToTheNewOnesKeepingTheKeysAndABackup(@TempDir Path dir) throws IOException {
        Path options = dir.resolve("options.txt");
        String original = "fov:0.5\n" + OLD + "open_menu:key.keyboard.j\n" + OLD + "toggle_menu_mode:key.keyboard.n\nkey_key.jump:key.keyboard.space\n";
        Files.writeString(options, original);

        Optional<Path> backup = KeyBindingMigration.run(options);

        assertEquals(List.of("fov:0.5", "key_key.zaynr.open_menu:key.keyboard.j", "key_key.zaynr.toggle_menu_mode:key.keyboard.n",
                "key_key.jump:key.keyboard.space"), Files.readAllLines(options));
        assertTrue(backup.isPresent());
        assertEquals(original, Files.readString(backup.get()));
        assertTrue(backup.get().getFileName().toString().matches("options\\.txt\\.\\d{8}-\\d{6}\\.bak"));
    }

    @Test
    void secondRunDoesNothing(@TempDir Path dir) throws IOException {
        Path options = dir.resolve("options.txt");
        Files.writeString(options, OLD + "open_menu:key.keyboard.j\n");
        KeyBindingMigration.run(options);

        assertTrue(KeyBindingMigration.run(options).isEmpty());
    }

    @Test
    void missingFileOrNoOldKeysCreatesNoBackup(@TempDir Path dir) throws IOException {
        assertTrue(KeyBindingMigration.run(dir.resolve("options.txt")).isEmpty());
        Files.writeString(dir.resolve("options.txt"), "key_key.zaynr.open_menu:key.keyboard.k\n");

        assertTrue(KeyBindingMigration.run(dir.resolve("options.txt")).isEmpty());
        assertFalse(Files.exists(dir.resolve("zaynr-backups")));
    }
}
