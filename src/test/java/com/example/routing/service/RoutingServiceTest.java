package com.example.routing.service;

import com.example.routing.exception.RoutingException;
import com.example.routing.model.Country;
import com.example.routing.repository.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoutingServiceTest {

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private RoutingService routingService;

    private Country cze;
    private Country aut;
    private Country ita;
    private Country usa;
    private Country aus;

    @BeforeEach
    void setUp() {
        cze = Country.builder().cca3("CZE").borders(Collections.singletonList("AUT")).build();
        aut = Country.builder().cca3("AUT").borders(Arrays.asList("CZE", "ITA")).build();
        ita = Country.builder().cca3("ITA").borders(Collections.singletonList("AUT")).build();
        usa = Country.builder().cca3("USA").borders(Collections.emptyList()).build();
        aus = Country.builder().cca3("AUS").borders(Collections.emptyList()).build();
    }

    @Nested
    @DisplayName("Success cases")
    class SuccessCases {
        @Test
        void findDirectPath() {
            when(countryRepository.findByCode("CZE")).thenReturn(cze);
            when(countryRepository.findByCode("AUT")).thenReturn(aut);
            when(countryRepository.findByCode("ITA")).thenReturn(ita);

            List<String> route = routingService.findRoute("CZE", "ITA");
            assertEquals(List.of("CZE", "AUT", "ITA"), route);
        }

        @Test
        void sameOriginAndDestination() {
            when(countryRepository.findByCode("FRA")).thenReturn(Country.builder().cca3("FRA").borders(Collections.emptyList()).build());
            List<String> route = routingService.findRoute("FRA", "FRA");
            assertEquals(List.of("FRA"), route);
        }
    }

    @Nested
    @DisplayName("Failure cases")
    class FailureCases {
        @Test
        void unknownOrigin() {
            when(countryRepository.findByCode("XYZ")).thenThrow(new IllegalArgumentException("Unknown country code: XYZ"));
            RoutingException ex = assertThrows(RoutingException.class, () -> routingService.findRoute("XYZ", "FRA"));
            assertEquals("Unknown country code: XYZ", ex.getMessage());
        }

        @Test
        void unknownDestination() {
            when(countryRepository.findByCode("FRA")).thenReturn(Country.builder().cca3("FRA").borders(Collections.emptyList()).build());
            when(countryRepository.findByCode("ABC")).thenThrow(new IllegalArgumentException("Unknown country code: ABC"));
            RoutingException ex = assertThrows(RoutingException.class, () -> routingService.findRoute("FRA", "ABC"));
            assertEquals("Unknown country code: ABC", ex.getMessage());
        }

        @Test
        void noPathExists() {
            when(countryRepository.findByCode("USA")).thenReturn(usa);
            when(countryRepository.findByCode("AUS")).thenReturn(aus);
            RoutingException ex = assertThrows(RoutingException.class, () -> routingService.findRoute("USA", "AUS"));
            assertEquals("No land crossing found", ex.getMessage());
        }
    }
}
