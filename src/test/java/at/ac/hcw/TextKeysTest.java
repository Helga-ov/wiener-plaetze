package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class TextKeysTest {

    private static final Pattern LITERAL_KEY = Pattern.compile("get\\(\"([a-zA-Z0-9.]+)\"\\s*[,)]");

    @Test
    void everyLiteralKeyInTheCodeExistsInTheGermanBundle() throws IOException {
        Set<String> keys = Texts.keys(Locale.GERMAN);
        List<String> missing = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher m = LITERAL_KEY.matcher(Files.readString(file));
                while (m.find()) {
                    if (m.group(1).contains(".") && !keys.contains(m.group(1))) {
                        missing.add(file.getFileName() + ": " + m.group(1));
                    }
                }
            }
        }
        for (int step = 1; step <= 3; step++) {
            for (String part : List.of(".title", ".text")) {
                if (!keys.contains("welcome.step" + step + part)) {
                    missing.add("welcome.step" + step + part);
                }
            }
        }
        assertTrue(missing.isEmpty(), "Fehlende Schlüssel: " + missing);
    }
}
