package com.example.route.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GeocodingClient {

    private final RestClient restClient;

    public GeocodingClient(@Value("${geocoding.api.base-url:https://api.geocoder.mock/v1}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public GeocodingResponse getCoordinates(String city) {
        try {
            return this.restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/geocode")
                            .queryParam("city", city)
                            .build())
                    .retrieve()
                    .body(GeocodingResponse.class);
        } catch (Exception e) {
            throw new GeocodingException("Failed to fetch coordinates for city: " + city, e);
        }
    }

    public static class GeocodingException extends RuntimeException {
        public GeocodingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
