package com.shadowforge.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Garde-fou d'architecture : la logique du jeu ne doit dépendre d'aucune
 * bibliothèque graphique, pour rester testable sans ouvrir de fenêtre.
 */
class ArchitectureTest {

    private static final String[] PURE_PACKAGES = {"model", "application"};

    @Test
    void gameLogicShouldNotImportLibGdx() throws IOException {
        Path sources = findSources();
        List<String> offenders = new ArrayList<>();

        for (String name : PURE_PACKAGES) {
            Path folder = sources.resolve(name);
            assertTrue(Files.isDirectory(folder), "Missing package folder: " + folder);

            try (Stream<Path> files = Files.walk(folder)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                    String code = Files.readString(file, StandardCharsets.UTF_8);

                    if (code.contains("import com.badlogic") || code.contains("import javafx")) {
                        offenders.add(sources.relativize(file).toString());
                    }
                }
            }
        }

        assertTrue(offenders.isEmpty(), "Graphic library imported in: " + offenders);
    }

    private Path findSources() {
        Path fromModule = Paths.get("src", "main", "java", "com", "shadowforge");
        Path fromRoot = Paths.get("core").resolve(fromModule);

        return Files.isDirectory(fromModule) ? fromModule : fromRoot;
    }
}
