package com.trmnl.chuck;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Slf4j
@Getter
@Component
@RequiredArgsConstructor
public class AppAssets {

    private static final String JOKES_CLASSPATH = "classpath:static/jokes.json";

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    private List<String> iconBase64List;
    private Path currentIndexPath;
    private JsonNode jokesNode;
    private Path staticDir;

    @PostConstruct
    public void init() throws IOException {
        staticDir = resolveStaticDir();
        jokesNode = loadJokes();
        iconBase64List = loadIcons();
        currentIndexPath = staticDir.resolve("current_index.txt");

        if (Files.notExists(currentIndexPath)) {
            log.warn("Index file not found, creating with default value 0");
            Files.writeString(currentIndexPath, "0");
        }

        log.info("AppAssets initialized: {} jokes, {} icons loaded, current index: {}", jokesNode.size(), iconBase64List.size(), Files.readString(currentIndexPath).trim());
    }

    private Path resolveStaticDir() {
        try {
            return Path.of(Objects.requireNonNull(getClass().getClassLoader().getResource("static/jokes.json"), "jokes.json not found in classpath").toURI()).getParent();
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Cannot resolve static directory", e);
        }
    }

    private JsonNode loadJokes() throws IOException {
        return objectMapper.readTree(resourceLoader.getResource(JOKES_CLASSPATH).getInputStream());
    }

    private List<String> loadIcons() throws IOException {
        Path iconsDir = staticDir.resolve("icons");
        try (var stream = Files.list(iconsDir)) {
            return stream
                    .sorted()
                    .map(p -> {
                        try {
                            return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(p));
                        } catch (IOException e) {
                            throw new IllegalStateException("Cannot read icon: " + p, e);
                        }
                    }).toList();
        }
    }
}