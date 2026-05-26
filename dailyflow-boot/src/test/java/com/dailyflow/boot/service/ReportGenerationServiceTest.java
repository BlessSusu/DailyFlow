package com.dailyflow.boot.service;

import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.GenerateReportResponse;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ReportGenerationServiceTest {

    @Autowired
    private ReportGenerationService reportGenerationService;

    @Test
    void generatesRdDailyWithRuleEngine() {
        GenerateReportRequest request = new GenerateReportRequest(
                RoleType.RD,
                ReportType.DAILY,
                List.of("修复支付bug", "联调订单接口"),
                ToneType.OBJECTIVE,
                StyleType.PROFESSIONAL,
                80,
                EngineType.RULE);

        GenerateReportResponse response = reportGenerationService.generate(
                request, false, UUID.randomUUID().toString());

        assertThat(response.markdown()).contains("研发");
        assertThat(response.engineUsed()).isEqualTo(EngineType.RULE);
        assertThat(response.durationMs()).isGreaterThanOrEqualTo(0);
    }
}
