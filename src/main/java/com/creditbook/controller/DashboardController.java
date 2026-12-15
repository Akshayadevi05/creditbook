
package com.creditbook.controller;

import com.creditbook.dto.DashboardOverview;
import com.creditbook.dto.DashboardSummary;
import com.creditbook.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return dashboardService.summary();
    }

    @GetMapping("/overview")
    public DashboardOverview overview() {
        return dashboardService.overview();
    }
}
