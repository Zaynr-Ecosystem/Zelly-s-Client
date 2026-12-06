package dev.zellys.zaynr;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class RetiredArtTest {
    // SHA-256 of the title logo and README banner withdrawn until Mojang grants permission.
    private static final Set<String> RETIRED = Set.of(
        "cac0e1172d3bcdeb181f3c17e2ed365fe70ac9ca85c3ffcdb500a7782dd525d9",
        "bc631560197955a34686520ad85258f3adc660c0c79e38b0e1a4cd9a1da18bac");

    @Test
    void noWithdrawnImageShips() throws IOException {
        try (Stream<Path> files = Stream.concat(Files.walk(Path.of("src")), Files.walk(Path.of("docs")))) {
            List<Path> hits = files
                .filter(p -> p.toString().endsWith(".png"))
                .filter(p -> RETIRED.contains(sha256(p)))
                .toList();
            assertTrue(hits.isEmpty(), "withdrawn image in " + hits);
        }
    }

    private static String sha256(Path file) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("cannot hash " + file, e);
        }
    }
}
