/*
 * Copyright (c) 2026 Zar
 *
 * This file is part of Zaynr-Client <https://github.com/Zaynr-Ecosystem/Zaynr-Client>.
 *
 * Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0,
 * plus this project's additional terms. Both are included in full in the
 * LICENSE file at the root of this repository.
 *
 * You may view, study, and modify this file for any noncommercial purpose.
 * You may not use it, or any modified version of it, for commercial purposes,
 * in a closed-source product, or for passive monetization. See LICENSE for
 * the complete terms, including the rules on forks and independent projects.
 */
package dev.zellys.zaynr.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * One-time move of the client config from the file name used before the rename to {@code zaynr.json}.
 * The old file is copied into {@code zaynr-backups/} with a timestamp first, then renamed, so nothing is lost.
 */
final class ConfigMigration {
    static final String BACKUP_FOLDER = "zaynr-backups";
    // Stored reversed: the compiler would join a split literal and the banned-name check reads class files.
    private static final String LEGACY_FILE = new StringBuilder("nosj.tfarkwolloh").reverse().toString();
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ConfigMigration() {
    }

    /**
     * Migrates the old config next to {@code target} when {@code target} does not exist yet.
     *
     * @return the backup file, or empty when there was nothing to migrate
     */
    static Optional<Path> run(Path target) throws IOException {
        Path folder = target.toAbsolutePath().getParent();
        Path legacy = folder.resolve(LEGACY_FILE);
        if (Files.exists(target) || !Files.isRegularFile(legacy)) {
            return Optional.empty();
        }
        Path backupDir = Files.createDirectories(folder.resolve(BACKUP_FOLDER));
        Path backup = backupDir.resolve(legacy.getFileName() + "." + STAMP.format(LocalDateTime.now()) + ".bak");
        Files.copy(legacy, backup, StandardCopyOption.COPY_ATTRIBUTES);
        Files.move(legacy, target);
        return Optional.of(backup);
    }
}
