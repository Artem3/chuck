package com.trmnl.chuck;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class JokeController {

    private final JokeService jokeService;

    @GetMapping("/")
    public TrmnlResponse getJoke() {

        Joke joke = jokeService.nextJoke();

        return new TrmnlResponse(
                new TrmnlResponse.MergeVariables(
                        joke.getValue(), joke.getIconUrl(), joke.getNumber())
        );
    }
}