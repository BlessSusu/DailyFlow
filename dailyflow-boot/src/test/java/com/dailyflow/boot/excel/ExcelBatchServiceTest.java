package com.dailyflow.boot.excel;

import com.dailyflow.ai.NoOpPolishLlmAdapter;
import com.dailyflow.api.dto.ExcelBatchOptions;
import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.boot.history.HistoryService;
import com.dailyflow.boot.preference.UserPreferenceService;
import com.dailyflow.boot.service.ReportGenerationService;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.GenerationResult;
import com.dailyflow.engine.TemplateRuleEngine;
import com.dailyflow.engine.lexicon.LexiconMatcher;
import com.dailyflow.engine.template.TemplateCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExcelBatchServiceTest {

    private ExcelBatchService excelBatchService;

    @BeforeEach
    void setUp() throws Exception {
        TemplateCatalog catalog = new TemplateCatalog();
        catalog.init();
        TemplateRuleEngine ruleEngine = new TemplateRuleEngine(new LexiconMatcher(), catalog);
        HistoryService historyService = mock(HistoryService.class);
        UserPreferenceService preferenceService = mock(UserPreferenceService.class);
        when(preferenceService.applyDefaults(anyString(), any(GenerateReportRequest.class)))
                .thenAnswer(inv -> inv.getArgument(1));
        when(historyService.save(anyString(), any(), any(GenerationResult.class))).thenReturn(null);
        ReportGenerationService generationService = new ReportGenerationService(
                ruleEngine, new NoOpPolishLlmAdapter(), historyService, preferenceService);
        excelBatchService = new ExcelBatchService(generationService);
    }

    @Test
    void createsTemplateWithHeaders() throws Exception {
        byte[] template = excelBatchService.createTemplate();
        assertThat(template).isNotEmpty();
    }

    @Test
    void processesUploadedExcel() throws Exception {
        byte[] template = excelBatchService.createTemplate();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "batch.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                template);
        ExcelBatchOptions options = new ExcelBatchOptions(null, null, null, null, null, EngineType.RULE);
        byte[] result = excelBatchService.processAndExport(file, options, "test-session");
        assertThat(result).isNotEmpty();
        assertThat(result.length).isGreaterThan(template.length);
    }
}
