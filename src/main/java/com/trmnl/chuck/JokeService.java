package com.trmnl.chuck;

import com.trmnl.chuck.exception.JokeReadException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class JokeService {

    private final JokeRepository jokeRepository;

    public Joke nextJoke() {
        try {
            return jokeRepository.nextJoke();
        } catch (IOException e) {
            throw new JokeReadException("Failed to read next joke", e);
        }
    }
}