package com.trmnl.chuck;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

@Slf4j
@Repository
@RequiredArgsConstructor
public class JokeRepository {

    private static final String JOKES_CLASSPATH = "classpath:static/jokes.json";

    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    private JsonNode jokesNode;
    private Path currentIndexPath;

    @PostConstruct
    public void init() throws IOException {
        jokesNode = objectMapper.readTree(resourceLoader.getResource(JOKES_CLASSPATH).getInputStream());

        try {
            Path jokesPath = Path.of(Objects.requireNonNull(getClass().getClassLoader().getResource("static/jokes.json"), "jokes.json not found in classpath").toURI());
            currentIndexPath = jokesPath.getParent().resolve("current_index.txt");
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Cannot resolve joke storage path", e);
        }

        if (Files.notExists(currentIndexPath)) {
            log.warn("Index file not found, creating with default value 0");
            Files.writeString(currentIndexPath, "0");
        }

        log.info("JokeRepository initialized: {} jokes loaded, current index: {}", jokesNode.size(), readCurrentIndex());
    }

    public Joke nextJoke() throws IOException {
        int currentIndex = readCurrentIndex();
        log.info("Serving joke #{}", currentIndex);

        Joke joke = findJokeByIndex(currentIndex);
        writeCurrentIndex((currentIndex + 1) % jokesNode.size());
        return joke;
    }

    private Joke findJokeByIndex(int index) {
        return objectMapper.treeToValue(jokesNode.get(index), Joke.class);
    }

    private int readCurrentIndex() throws IOException {
        return Integer.parseInt(Files.readString(currentIndexPath).trim());
    }

    private void writeCurrentIndex(int index) throws IOException {
        Files.writeString(currentIndexPath, String.valueOf(index));
    }
}