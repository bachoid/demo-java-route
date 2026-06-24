package com.eras.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.eras.demo.utils.CountryGraphService;

@RestController
@RequestMapping("/routing")
public class RoutingController {

    private final CountryGraphService graphService;

    public RoutingController(CountryGraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<?> route(
            @PathVariable String origin,
            @PathVariable String destination) {

        List<String> path = graphService.findRoute(origin, destination);

        if (path == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "No land route found")
            );
        }

        return ResponseEntity.ok(Map.of("route", path));
    }
}
