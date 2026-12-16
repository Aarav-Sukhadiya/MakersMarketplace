package edu.sst.independentmakersmarketplace.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "Independent Makers Marketplace backend is LIVE and HEALTHY!!!";
    }
}
