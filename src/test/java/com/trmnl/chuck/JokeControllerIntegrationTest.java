package com.trmnl.chuck;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JokeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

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
    void getJoke_returns200WithValidFields() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.merge_variables.joke").isNotEmpty())
                .andExpect(jsonPath("$.merge_variables.icon_url").exists())
                .andExpect(jsonPath("$.merge_variables.number").isNumber());
    }

    @Test
    void getJoke_consecutiveCallsReturnDifferentJokes() throws Exception {
        String firstJoke = mockMvc.perform(get("/"))
                .andReturn().getResponse().getContentAsString();

        String secondJoke = mockMvc.perform(get("/"))
                .andReturn().getResponse().getContentAsString();

        assertThat(firstJoke).isNotEqualTo(secondJoke);
    }

    @Test
    void getJoke_returns200WhenIndexFileCorrupted() throws Exception {
        Files.writeString(indexPath, "not_a_number");

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.merge_variables.joke").exists())
                .andExpect(jsonPath("$.merge_variables.number").exists())
                .andExpect(jsonPath("$.merge_variables.icon_url").exists());
    }
}