package dev.zellys.zaynr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

class NeutralNameTest {
    // Written split so this file passes its own check.
    private static final Pattern BANNED = Pattern.compile("h" + "k4|hollow" + "kraft", Pattern.CASE_INSENSITIVE);
    private static final Set<String> SKIP = Set.of("build", "run", "logs", "config", ".gradle", ".git");
    private static final List<String> TEXT = List.of(".java", ".json", ".md", ".yml", ".gradle", ".properties", ".txt");

    @Test
    void sourcesResourcesAndDocsCarryNoRetiredName() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("."))) {
            List<Path> hits = files
                .filter(p -> StreamSupport.stream(p.spliterator(), false).noneMatch(n -> SKIP.contains(n.toString())))
                .filter(Files::isRegularFile)
                .filter(p -> BANNED.matcher(p.toString()).find() || (isText(p) && containsBanned(p)))
                .toList();
            assertTrue(hits.isEmpty(), "retired name in " + hits);
        }
    }

    @Test
    void modIdIsZaynr() throws IOException {
        var json = JsonParser.parseString(Files.readString(Path.of("src/main/resources/fabric.mod.json"))).getAsJsonObject();
        assertEquals("zaynr", json.get("id").getAsString());
        assertEquals("Zaynr Client", json.get("name").getAsString());
    }

    private static boolean isText(Path p) {
        String name = p.getFileName().toString();
        return TEXT.stream().anyMatch(name::endsWith);
    }

    private static boolean containsBanned(Path p) {
        try {
            return BANNED.matcher(Files.readString(p)).find();
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + p, e);
        }
    }
}
