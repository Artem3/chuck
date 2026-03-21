package com.trmnl.chuck;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Joke {
    private String id;
    private String url;
    private String value;
    @JsonProperty("icon_url")
    private String iconUrl;
    private int number;
}