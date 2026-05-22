package com.example.route.controller;

import com.example.route.dto.RouteRequest;
import com.example.route.dto.RouteResponse;
import com.example.route.exception.RouteNotFoundException;
import com.example.route.service.RouteService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RouteController.class)
class RouteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RouteService routeService;

    private RouteResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = RouteResponse.builder()
                .id(1L)
                .name("Madrid-Barcelona")
                .origin("Madrid")
                .destination("Barcelona")
                .distanceKm(505.0)
                .estimatedDurationHours(6.31)
                .originLatitude(40.416775)
                .originLongitude(-3.703790)
                .destinationLatitude(41.385064)
                .destinationLongitude(2.173404)
                .status("ACTIVE")
                .build();
    }

    @Test
    void createRoute_ShouldReturnCreated_WhenRequestIsValid() throws Exception {
        RouteRequest request = RouteRequest.builder()
                .name("Madrid-Barcelona")
                .origin("Madrid")
                .destination("Barcelona")
                .build();

        when(routeService.createRoute(any(RouteRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Madrid-Barcelona"))
                .andExpect(jsonPath("$.distanceKm").value(505.0));
    }

    @Test
    void createRoute_ShouldReturnBadRequest_WhenNameIsTooShort() throws Exception {
        RouteRequest request = RouteRequest.builder()
                .name("MB")
                .origin("Madrid")
                .destination("Barcelona")
                .build();

        mockMvc.perform(post("/api/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void createRoute_ShouldReturnBadRequest_WhenOriginIsMissing() throws Exception {
        RouteRequest request = RouteRequest.builder()
                .name("Madrid-Barcelona")
                .destination("Barcelona")
                .build();

        mockMvc.perform(post("/api/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.origin").exists());
    }

    @Test
    void getAllRoutes_ShouldReturnRoutesList() throws Exception {
        when(routeService.getAllRoutes()).thenReturn(Collections.singletonList(sampleResponse));

        mockMvc.perform(get("/api/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Madrid-Barcelona"))
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void getRouteById_ShouldReturnRoute_WhenExists() throws Exception {
        when(routeService.getRouteById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/routes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Madrid-Barcelona"));
    }

    @Test
    void getRouteById_ShouldReturnNotFound_WhenDoesNotExist() throws Exception {
        when(routeService.getRouteById(2L)).thenThrow(new RouteNotFoundException("Route not found with ID: 2"));

        mockMvc.perform(get("/api/routes/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Route not found with ID: 2"));
    }

    @Test
    void deleteRoute_ShouldReturnNoContent_WhenExists() throws Exception {
        doNothing().when(routeService).deleteRoute(1L);

        mockMvc.perform(delete("/api/routes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteRoute_ShouldReturnNotFound_WhenDoesNotExist() throws Exception {
        doThrow(new RouteNotFoundException("Route not found with ID: 2")).when(routeService).deleteRoute(2L);

        mockMvc.perform(delete("/api/routes/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateRouteStatus_ShouldReturnUpdatedRoute() throws Exception {
        RouteResponse completedResponse = RouteResponse.builder()
                .id(1L)
                .name("Madrid-Barcelona")
                .origin("Madrid")
                .destination("Barcelona")
                .status("COMPLETED")
                .build();

        when(routeService.updateRouteStatus(eq(1L), eq("COMPLETED"))).thenReturn(completedResponse);

        mockMvc.perform(patch("/api/routes/1/status")
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
}
