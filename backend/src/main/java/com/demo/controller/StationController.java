package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Station;
import com.demo.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stations")
public class StationController {

    @Autowired
    private StationService stationService;

    @GetMapping
    public Result<List<Station>> getAllStations() {
        try {
            List<Station> stations = stationService.getAllStations();
            return Result.success(stations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Station> createStation(@RequestBody Station station) {
        try {
            Station newStation = stationService.createStation(station);
            return Result.success(newStation);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Station> updateStation(@PathVariable Long id, @RequestBody Station station) {
        try {
            station.setStationId(id);
            Station updated = stationService.updateStation(station);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteStation(@PathVariable Long id) {
        try {
            stationService.deleteStation(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
