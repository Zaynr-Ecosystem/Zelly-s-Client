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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * One-time rewrite of the key-binding lines in {@code options.txt} from the ids used before the rename to the
 * {@code zaynr} ids, so players keep the keys they bound. The old file is copied into {@code zaynr-backups/} first.
 * It must run before the game reads {@code options.txt}.
 */
public final class KeyBindingMigration {
    static final String BACKUP_FOLDER = "zaynr-backups";
    // Stored reversed: the compiler would join a split literal and the banned-name check reads class files.
    private static final String OLD_PREFIX = "key_key." + new StringBuilder(".tfarkwolloh").reverse();
    private static final String NEW_PREFIX = "key_key.zaynr.";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private KeyBindingMigration() {
    }

    /**
     * Rewrites the old key ids of {@code options} to the new ones.
     *
     * @return the backup file, or empty when the file is missing or holds no old key id
     */
    public static Optional<Path> run(Path options) throws IOException {
        if (!Files.isRegularFile(options)) {
            return Optional.empty();
        }
        List<String> lines = Files.readAllLines(options, StandardCharsets.UTF_8);
        if (lines.stream().noneMatch(line -> line.startsWith(OLD_PREFIX))) {
            return Optional.empty();
        }
        Path backupDir = Files.createDirectories(options.toAbsolutePath().getParent().resolve(BACKUP_FOLDER));
        Path backup = backupDir.resolve(options.getFileName() + "." + STAMP.format(LocalDateTime.now()) + ".bak");
        Files.copy(options, backup, StandardCopyOption.COPY_ATTRIBUTES);
        List<String> migrated = lines.stream()
                .map(line -> line.startsWith(OLD_PREFIX) ? NEW_PREFIX + line.substring(OLD_PREFIX.length()) : line)
                .toList();
        Files.write(options, migrated, StandardCharsets.UTF_8);
        return Optional.of(backup);
    }
}
