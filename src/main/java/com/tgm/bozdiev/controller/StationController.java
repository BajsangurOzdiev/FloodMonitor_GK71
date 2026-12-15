package com.tgm.bozdiev.controller;

import com.tgm.bozdiev.model.*;
import com.tgm.bozdiev.service.FloodMonitorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/stations", produces = {"application/json", "application/xml"})
public class StationController {

    private final FloodMonitorService service;

    public StationController(FloodMonitorService service) { this.service = service; }

    @GetMapping
    public StationList getStations(@RequestParam(required = false) String river,
                                   @RequestParam(required = false) Boolean isActive,
                                   @RequestParam(required = false) String warningLevel) {
        return new StationList(service.findStations(
                river, isActive, RequestParams.parseWarningLevel(warningLevel)));
    }

    @GetMapping("/{stationId}")
    public Station getStation(@PathVariable String stationId) {
        return service.getStation(stationId);
    }
}