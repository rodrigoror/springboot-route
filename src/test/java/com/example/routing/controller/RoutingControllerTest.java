package com.example.routing.controller;

import com.example.routing.exception.RoutingException;
import com.example.routing.service.RoutingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutingController.class)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoutingService routingService;

    @Test
    @DisplayName("GET /routing/CZE/ITA → 200 with route [CZE, AUT, ITA]")
    void shouldReturnRoute_WhenPathExists() throws Exception {
        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(List.of("CZE", "AUT", "ITA"));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"))
                .andExpect(jsonPath("$.route.length()").value(3));
    }

    @Test
    @DisplayName("GET /routing/USA/AUS → 400 when no land crossing")
    void shouldReturn400_WhenNoLandCrossing() throws Exception {
        when(routingService.findRoute("USA", "AUS"))
                .thenThrow(new RoutingException("No land crossing found"));

        mockMvc.perform(get("/routing/USA/AUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No land crossing found"));
    }

    @Test
    @DisplayName("GET /routing/XYZ/FRA → 400 when unknown country code")
    void shouldReturn400_WhenUnknownCountryCode() throws Exception {
        when(routingService.findRoute("XYZ", "FRA"))
                .thenThrow(new RoutingException("Unknown country code: XYZ"));

        mockMvc.perform(get("/routing/XYZ/FRA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unknown country code: XYZ"));
    }

    @Test
    @DisplayName("GET /routing/FRA/FRA → 200 with single-element route")
    void shouldReturnSingleElement_WhenOriginEqualsDestination() throws Exception {
        when(routingService.findRoute("FRA", "FRA"))
                .thenReturn(List.of("FRA"));

        mockMvc.perform(get("/routing/FRA/FRA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("FRA"))
                .andExpect(jsonPath("$.route.length()").value(1));
    }
}
