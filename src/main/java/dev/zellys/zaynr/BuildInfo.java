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

package dev.zellys.zaynr;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public record BuildInfo(String version, String compiled, String published) {
    private static final String RESOURCE = "/build-info.properties";

    public static BuildInfo load() {
        Properties properties = new Properties();
        try (InputStream in = BuildInfo.class.getResourceAsStream(RESOURCE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            return new BuildInfo("0", "0", "0");
        }
        return new BuildInfo(
            properties.getProperty("version", "0"),
            properties.getProperty("compiled", "0"),
            properties.getProperty("published", "0")
        );
    }
}
