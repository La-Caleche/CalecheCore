package fr.lacaleche.core.example;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every example of the README is copied from a file that the tests compile or read. */
class ReadmeTest {

    private static final Pattern EXAMPLE = Pattern.compile("```(\\w+)\\R(.*?)```", Pattern.DOTALL);

    @Test
    void showsOnlyCodeThatIsInTheTests() throws IOException {
        List<MatchResult> examples = EXAMPLE.matcher(Files.readString(Path.of("README.md"))).results().toList();
        String code = readAll(Path.of("src/test/java/fr/lacaleche/core/example"), ".java");
        String files = readAll(Path.of("src/test/resources"), ".yml");

        for (MatchResult example : examples) {
            String source = example.group(1).equals("java") ? code : files;
            assertTrue(source.contains(withoutMargins(example.group(2))), () -> "Not in the tests any more:\n" + example.group(2));
        }
        assertEquals(List.of("java", "yaml"), examples.stream().map(example -> example.group(1)).distinct().sorted().toList());
    }

    private static String readAll(Path folder, String extension) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            StringBuilder all = new StringBuilder();
            for (Path file : files.filter(path -> path.toString().endsWith(extension)).toList()) {
                all.append(withoutMargins(Files.readString(file)));
            }
            return all.toString();
        }
    }

    private static String withoutMargins(String text) {
        return text.lines().map(String::strip).collect(Collectors.joining("\n", "", "\n"));
    }
}
