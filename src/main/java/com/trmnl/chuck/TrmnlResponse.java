package com.trmnl.chuck;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TrmnlResponse(@JsonProperty("merge_variables")
                            MergeVariables mergeVariables) {

    public record MergeVariables(String joke,
                                 @JsonProperty("icon_url")
                                 String iconUrl,
                                 int number) {
    }
}