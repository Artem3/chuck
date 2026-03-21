package com.trmnl.chuck;

import com.trmnl.chuck.exception.JokeReadException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class JokeServiceTest {

    @Autowired
    private JokeService jokeService;

    @MockitoBean
    private JokeRepository jokeRepository;

    @Test
    void nextJoke_throwsJokeReadException_onIOException() throws IOException {
        given(jokeRepository.nextJoke()).willThrow(new IOException("disk error"));

        assertThatThrownBy(() -> jokeService.nextJoke())
                .isInstanceOf(JokeReadException.class)
                .hasCauseInstanceOf(IOException.class);
    }
}