package com.claims.service.dashboard;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;


    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary(

            @RequestParam(required = false)
            String market) {

        return dashboardService.getSummary(market);
    }


    @GetMapping("/workload")
    public List<OfficerWorkloadResponse> getWorkload(

            @RequestParam(required = false)
            String market) {

        return dashboardService.getWorkload(market);
    }


    @GetMapping("/liability")
    public List<LiabilityResponse> getLiability(

            @RequestParam(required = false)
            String market) {

        return dashboardService.getLiability(market);
    }
}