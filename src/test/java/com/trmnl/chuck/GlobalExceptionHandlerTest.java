package com.trmnl.chuck;

import com.trmnl.chuck.exception.JokeReadException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JokeService jokeService;

    @Test
    void returns500_onJokeReadException() throws Exception {
        given(jokeService.nextJoke()).willThrow(new JokeReadException("test", new IOException()));

        mockMvc.perform(get("/"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Failed to read joke from storage"));
    }

    @Test
    void returns500_onIllegalStateException() throws Exception {
        given(jokeService.nextJoke()).willThrow(new IllegalStateException("test"));

        mockMvc.perform(get("/"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Joke repository initialization failed"));
    }

    @Test
    void returns500_onUnexpectedException() throws Exception {
        given(jokeService.nextJoke()).willThrow(new RuntimeException("test"));

        mockMvc.perform(get("/"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Unexpected error occurred"));
    }
}