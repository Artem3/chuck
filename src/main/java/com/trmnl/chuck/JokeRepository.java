package com.trmnl.chuck;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;

@Slf4j
@Repository
@RequiredArgsConstructor
public class JokeRepository {

    private final AppAssets appAssets;
    private final ObjectMapper objectMapper;

    public Joke nextJoke() throws IOException {
        int currentIndex = readCurrentIndex();
        Joke joke = findJokeByIndex(currentIndex);
        joke.setIconUrl(appAssets.getIconBase64List().get(currentIndex % appAssets.getIconBase64List().size()));
        writeCurrentIndex((currentIndex + 1) % appAssets.getJokesNode().size());
        return joke;
    }

    private Joke findJokeByIndex(int index) {
        return objectMapper.treeToValue(appAssets.getJokesNode().get(index), Joke.class);
    }

    private int readCurrentIndex() throws IOException {
        return Integer.parseInt(Files.readString(appAssets.getCurrentIndexPath()).trim());
    }

    private void writeCurrentIndex(int index) throws IOException {
        Files.writeString(appAssets.getCurrentIndexPath(), String.valueOf(index));
    }
}