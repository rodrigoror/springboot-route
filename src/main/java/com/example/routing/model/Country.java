package com.example.routing.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Minimal representation of a country needed for the routing algorithm.
 * The JSON source provides many fields; we map only the ones we require.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {

    /** ISO 3166‑3 alpha‑3 code (e.g., "ESP") */
    @JsonProperty("cca3")
    private String cca3;

    /** List of neighbour country codes */
    @JsonProperty("borders")
    private List<String> borders;

    /** Common name for readability – not used by the algorithm but handy for debugging */
    @JsonProperty("name")
    private Name name;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Name {
        @JsonProperty("common")
        private String common;
    }
}
