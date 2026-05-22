package com.example.routing.repository;

import com.example.routing.model.Country;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Loads the country graph from the JSON file bundled in the resources.
 * The file is placed under {@code src/main/resources/data/countries.json} by the Maven dependency‑plugin.
 */
@Repository
@Slf4j
public class CountryRepository {

    private final Map<String, Country> countryMap;

    public CountryRepository() {
        this.countryMap = loadCountries(new ObjectMapper());
    }

    private Map<String, Country> loadCountries(ObjectMapper objectMapper) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("data/countries.json")) {
            if (is == null) {
                log.error("countries.json not found in classpath");
                return Collections.emptyMap();
            }
            // The JSON is an array of country objects
            var countries = objectMapper.readValue(is, new TypeReference<java.util.List<Country>>() {});
            return countries.stream()
                    .filter(c -> c.getCca3() != null)
                    .collect(Collectors.toMap(Country::getCca3, c -> c));
        } catch (IOException e) {
            log.error("Failed to load countries.json", e);
            return Collections.emptyMap();
        }
    }

    /**
     * Retrieves a Country by its ISO‑3 code.
     * @throws IllegalArgumentException if the code is not present.
     */
    public Country findByCode(String cca3) {
        var country = countryMap.get(cca3);
        if (country == null) {
            throw new IllegalArgumentException("Unknown country code: " + cca3);
        }
        return country;
    }
}
