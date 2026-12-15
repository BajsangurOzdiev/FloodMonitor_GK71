package com.tgm.bozdiev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // aktiviert @Scheduled -> SimulationService.tick()
public class FloodMonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(FloodMonitorApplication.class, args);
    }
}