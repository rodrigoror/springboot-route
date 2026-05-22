package com.example.routing.service;

import com.example.routing.exception.RoutingException;
import com.example.routing.model.Country;
import com.example.routing.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service that computes the shortest land‑border route between two countries using BFS.
 */
@Service
@RequiredArgsConstructor
public class RoutingService {

    private final CountryRepository countryRepository;

    /**
     * Returns the ordered list of ISO‑3 codes representing the shortest path.
     * @param origin      origin country code (case‑insensitive)
     * @param destination destination country code (case‑insensitive)
     * @return list of country codes from origin to destination inclusive
     * @throws RoutingException if either code is unknown or no path exists
     */
    public List<String> findRoute(String origin, String destination) {
        String o = origin.toUpperCase();
        String d = destination.toUpperCase();
        if (o.equals(d)) {
            // Validate existence of the country
            countryRepository.findByCode(o);
            return List.of(o);
        }
        Country originCountry = safeFind(o);
        Country destCountry = safeFind(d);

        // BFS
        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> predecessor = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(o);
        visited.add(o);
        boolean found = false;
        while (!queue.isEmpty()) {
            String current = queue.poll();
            Country curCountry = safeFind(current);
            List<String> neighbours = curCountry.getBorders() == null ? Collections.emptyList() : curCountry.getBorders();
            for (String nb : neighbours) {
                String nbUpper = nb.toUpperCase();
                if (!visited.contains(nbUpper)) {
                    visited.add(nbUpper);
                    predecessor.put(nbUpper, current);
                    if (nbUpper.equals(d)) {
                        found = true;
                        queue.clear();
                        break;
                    }
                    queue.add(nbUpper);
                }
            }
        }
        if (!found) {
            throw new RoutingException("No land crossing found");
        }
        // reconstruct path
        LinkedList<String> path = new LinkedList<>();
        String step = d;
        while (step != null) {
            path.addFirst(step);
            step = predecessor.get(step);
        }
        return path;
    }

    private Country safeFind(String code) {
        try {
            return countryRepository.findByCode(code);
        } catch (IllegalArgumentException e) {
            throw new RoutingException(e.getMessage());
        }
    }
}
