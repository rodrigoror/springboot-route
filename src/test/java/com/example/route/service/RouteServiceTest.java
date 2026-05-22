package com.example.route.service;

import com.example.route.client.GeocodingClient;
import com.example.route.client.GeocodingClient.GeocodingException;
import com.example.route.client.GeocodingResponse;
import com.example.route.dto.RouteRequest;
import com.example.route.dto.RouteResponse;
import com.example.route.exception.RouteNotFoundException;
import com.example.route.model.Route;
import com.example.route.repository.RouteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private GeocodingClient geocodingClient;

    @InjectMocks
    private RouteService routeService;

    private RouteRequest sampleRequest;
    private GeocodingResponse originCoords;
    private GeocodingResponse destCoords;
    private Route savedRoute;

    @BeforeEach
    void setUp() {
        sampleRequest = RouteRequest.builder()
                .name("Madrid-Barcelona")
                .origin("Madrid")
                .destination("Barcelona")
                .build();

        originCoords = GeocodingResponse.builder()
                .latitude(40.416775)
                .longitude(-3.703790)
                .build();

        destCoords = GeocodingResponse.builder()
                .latitude(41.385064)
                .longitude(2.173404)
                .build();

        savedRoute = Route.builder()
                .id(1L)
                .name("Madrid-Barcelona")
                .origin("Madrid")
                .destination("Barcelona")
                .originLatitude(40.416775)
                .originLongitude(-3.703790)
                .destinationLatitude(41.385064)
                .destinationLongitude(2.173404)
                .distanceKm(505.0)
                .estimatedDurationHours(6.31)
                .status("ACTIVE")
                .build();
    }

    @Test
    void createRoute_ShouldSuccess_WhenInputsAreValid() {
        // Arrange
        when(geocodingClient.getCoordinates("Madrid")).thenReturn(originCoords);
        when(geocodingClient.getCoordinates("Barcelona")).thenReturn(destCoords);
        when(routeRepository.save(any(Route.class))).thenReturn(savedRoute);

        // Act
        RouteResponse result = routeService.createRoute(sampleRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Madrid-Barcelona");
        assertThat(result.getDistanceKm()).isGreaterThan(0.0);
        assertThat(result.getEstimatedDurationHours()).isGreaterThan(0.0);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");

        verify(geocodingClient, times(2)).getCoordinates(any(String.class));
        verify(routeRepository, times(1)).save(any(Route.class));
    }

    @Test
    void createRoute_ShouldThrowException_WhenGeocodingFails() {
        // Arrange
        when(geocodingClient.getCoordinates("Madrid")).thenThrow(new GeocodingException("Service Unavailable", null));

        // Act & Assert
        assertThatThrownBy(() -> routeService.createRoute(sampleRequest))
                .isInstanceOf(GeocodingException.class)
                .hasMessageContaining("Service Unavailable");

        verify(routeRepository, times(0)).save(any(Route.class));
    }

    @Test
    void getAllRoutes_ShouldReturnList() {
        // Arrange
        when(routeRepository.findAll()).thenReturn(Collections.singletonList(savedRoute));

        // Act
        List<RouteResponse> results = routeService.getAllRoutes();

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Madrid-Barcelona");
        verify(routeRepository, times(1)).findAll();
    }

    @Test
    void getRouteById_ShouldReturnRoute_WhenIdExists() {
        // Arrange
        when(routeRepository.findById(1L)).thenReturn(Optional.of(savedRoute));

        // Act
        RouteResponse result = routeService.getRouteById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Madrid-Barcelona");
        verify(routeRepository, times(1)).findById(1L);
    }

    @Test
    void getRouteById_ShouldThrowRouteNotFoundException_WhenIdDoesNotExist() {
        // Arrange
        when(routeRepository.findById(2L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> routeService.getRouteById(2L))
                .isInstanceOf(RouteNotFoundException.class)
                .hasMessageContaining("Route not found with ID: 2");
    }

    @Test
    void deleteRoute_ShouldDelete_WhenIdExists() {
        // Arrange
        when(routeRepository.existsById(1L)).thenReturn(true);

        // Act
        routeService.deleteRoute(1L);

        // Assert
        verify(routeRepository, times(1)).existsById(1L);
        verify(routeRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteRoute_ShouldThrowRouteNotFoundException_WhenIdDoesNotExist() {
        // Arrange
        when(routeRepository.existsById(2L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> routeService.deleteRoute(2L))
                .isInstanceOf(RouteNotFoundException.class)
                .hasMessageContaining("Route not found with ID: 2");

        verify(routeRepository, times(0)).deleteById(any());
    }

    @Test
    void updateRouteStatus_ShouldUpdate_WhenIdExists() {
        // Arrange
        when(routeRepository.findById(1L)).thenReturn(Optional.of(savedRoute));
        Route updatedRoute = Route.builder()
                .id(1L)
                .status("COMPLETED")
                .build();
        when(routeRepository.save(any(Route.class))).thenReturn(updatedRoute);

        // Act
        RouteResponse result = routeService.updateRouteStatus(1L, "COMPLETED");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("COMPLETED");
        verify(routeRepository, times(1)).findById(1L);
        verify(routeRepository, times(1)).save(any(Route.class));
    }
}
