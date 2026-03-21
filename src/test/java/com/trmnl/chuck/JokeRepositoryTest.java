package com.trmnl.chuck;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class JokeRepositoryTest {

    @Autowired
    private JokeRepository jokeRepository;

    private Path indexPath;

    @BeforeEach
    void resetIndex() throws Exception {
        indexPath = Path.of(getClass().getClassLoader()
                .getResource("static/current_index.txt").toURI());
        Files.writeString(indexPath, "0");
    }

    @AfterEach
    void restoreIndex() throws Exception {
        Files.writeString(indexPath, "0");
    }

    @Test
    void nextJoke_returnsValidJoke() throws IOException {
        Joke joke = jokeRepository.nextJoke();

        assertThat(joke.getId()).isNotBlank();
        assertThat(joke.getValue()).isNotBlank();
        assertThat(joke.getNumber()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void nextJoke_incrementsIndex() throws IOException {
        jokeRepository.nextJoke();

        String index = Files.readString(indexPath).trim();
        assertThat(index).isEqualTo("1");
    }

    @Test
    void nextJoke_resetsIndexWhenEndReached() throws IOException {
        jokeRepository.nextJoke();
        jokeRepository.nextJoke();
        jokeRepository.nextJoke();

        String index = Files.readString(indexPath).trim();
        assertThat(index).isEqualTo("0");
    }

    @Test
    void nextJoke_throwsWhenIndexFileCorrupted() throws Exception {
        Files.writeString(indexPath, "not_a_number");

        assertThatThrownBy(() -> jokeRepository.nextJoke())
                .isInstanceOf(NumberFormatException.class);
    }
}