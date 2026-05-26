package com.dailyflow.boot.web;

import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.GenerateReportResponse;
import com.dailyflow.boot.service.ReportGenerationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportGenerationService reportGenerationService;

    public ReportController(ReportGenerationService reportGenerationService) {
        this.reportGenerationService = reportGenerationService;
    }

    @PostMapping("/generate")
    public GenerateReportResponse generate(
            @Valid @RequestBody GenerateReportRequest request, HttpServletRequest httpRequest) {
        return reportGenerationService.generate(request, false, SessionIds.from(httpRequest));
    }

    @PostMapping("/regenerate")
    public GenerateReportResponse regenerate(
            @Valid @RequestBody GenerateReportRequest request, HttpServletRequest httpRequest) {
        return reportGenerationService.generate(request, true, SessionIds.from(httpRequest));
    }
}
