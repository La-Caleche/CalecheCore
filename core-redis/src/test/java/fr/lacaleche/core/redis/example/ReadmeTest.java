package fr.lacaleche.core.redis.example;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every example of the README is copied from a file that the tests compile. */
class ReadmeTest {

    private static final Pattern EXAMPLE = Pattern.compile("```java\\R(.*?)```", Pattern.DOTALL);

    @Test
    void showsOnlyCodeThatIsInTheTests() throws IOException {
        List<String> examples = EXAMPLE.matcher(Files.readString(Path.of("README.md"))).results().map(example -> example.group(1)).toList();
        String code = readAll(Path.of("src/test/java/fr/lacaleche/core/redis/example"));

        assertFalse(examples.isEmpty());
        for (String example : examples) {
            assertTrue(code.contains(withoutMargins(example)), () -> "Not in the tests any more:\n" + example);
        }
    }

    private static String readAll(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            StringBuilder all = new StringBuilder();
            for (Path file : files.toList()) {
                all.append(withoutMargins(Files.readString(file)));
            }
            return all.toString();
        }
    }

    private static String withoutMargins(String text) {
        return text.lines().map(String::strip).collect(Collectors.joining("\n", "", "\n"));
    }
}
