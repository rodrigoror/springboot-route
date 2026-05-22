package com.example.route.service;

import com.example.route.client.GeocodingClient;
import com.example.route.client.GeocodingResponse;
import com.example.route.dto.RouteRequest;
import com.example.route.dto.RouteResponse;
import com.example.route.exception.RouteNotFoundException;
import com.example.route.model.Route;
import com.example.route.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final GeocodingClient geocodingClient;

    private static final double AVERAGE_SPEED_KMH = 80.0;

    @Transactional
    public RouteResponse createRoute(RouteRequest request) {
        log.info("Creating route from {} to {}", request.getOrigin(), request.getDestination());

        // 1. Fetch coordinates from external geocoding service
        GeocodingResponse originCoords = geocodingClient.getCoordinates(request.getOrigin());
        GeocodingResponse destCoords = geocodingClient.getCoordinates(request.getDestination());

        // 2. Calculate distance using the Haversine formula
        double distanceKm = calculateHaversineDistance(
                originCoords.getLatitude(), originCoords.getLongitude(),
                destCoords.getLatitude(), destCoords.getLongitude()
        );

        // 3. Estimate duration
        double durationHours = distanceKm / AVERAGE_SPEED_KMH;

        // 4. Save route
        Route route = Route.builder()
                .name(request.getName())
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .originLatitude(originCoords.getLatitude())
                .originLongitude(originCoords.getLongitude())
                .destinationLatitude(destCoords.getLatitude())
                .destinationLongitude(destCoords.getLongitude())
                .distanceKm(round(distanceKm, 2))
                .estimatedDurationHours(round(durationHours, 2))
                .status("ACTIVE")
                .build();

        Route savedRoute = routeRepository.save(route);
        log.info("Successfully created route with ID: {}", savedRoute.getId());

        return mapToResponse(savedRoute);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> getAllRoutes() {
        log.info("Retrieving all routes");
        return routeRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RouteResponse getRouteById(Long id) {
        log.info("Retrieving route with ID: {}", id);
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + id));
        return mapToResponse(route);
    }

    @Transactional
    public void deleteRoute(Long id) {
        log.info("Deleting route with ID: {}", id);
        if (!routeRepository.existsById(id)) {
            throw new RouteNotFoundException("Route not found with ID: " + id);
        }
        routeRepository.deleteById(id);
    }

    @Transactional
    public RouteResponse updateRouteStatus(Long id, String status) {
        log.info("Updating status of route {} to {}", id, status);
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RouteNotFoundException("Route not found with ID: " + id));
        route.setStatus(status.toUpperCase());
        Route updatedRoute = routeRepository.save(route);
        return mapToResponse(updatedRoute);
    }

    // --- Helper Methods ---

    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }

    private RouteResponse mapToResponse(Route route) {
        return RouteResponse.builder()
                .id(route.getId())
                .name(route.getName())
                .origin(route.getOrigin())
                .destination(route.getDestination())
                .distanceKm(route.getDistanceKm())
                .estimatedDurationHours(route.getEstimatedDurationHours())
                .originLatitude(route.getOriginLatitude())
                .originLongitude(route.getOriginLongitude())
                .destinationLatitude(route.getDestinationLatitude())
                .destinationLongitude(route.getDestinationLongitude())
                .status(route.getStatus())
                .build();
    }
}
