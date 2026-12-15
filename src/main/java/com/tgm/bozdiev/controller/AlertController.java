package com.tgm.bozdiev.controller;

import com.tgm.bozdiev.model.AlertList;
import com.tgm.bozdiev.service.FloodMonitorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/alerts", produces = {"application/json", "application/xml"})
public class AlertController {

    private final FloodMonitorService service;

    public AlertController(FloodMonitorService service) { this.service = service; }

    @GetMapping
    public AlertList getAlerts(@RequestParam(required = false) String warningLevel,
                               @RequestParam(required = false) String river) {
        return new AlertList(service.findAlerts(RequestParams.parseWarningLevel(warningLevel), river));
    }
}