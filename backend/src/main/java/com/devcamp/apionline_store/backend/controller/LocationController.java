package com.devcamp.apionline_store.backend.controller;

import com.devcamp.apionline_store.backend.dto.common.LocationDto;
import com.devcamp.apionline_store.backend.service.LocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/provinces")
    public ResponseEntity<List<LocationDto>> provinces() {
        return ResponseEntity.ok(locationService.getProvinces());
    }

    @GetMapping("/provinces/{code}/districts")
    public ResponseEntity<List<LocationDto>> districts(@PathVariable Long code) {
        return ResponseEntity.ok(locationService.getDistricts(code));
    }

    @GetMapping("/districts/{code}/wards")
    public ResponseEntity<List<LocationDto>> wards(@PathVariable Long code) {
        return ResponseEntity.ok(locationService.getWards(code));
    }
}
