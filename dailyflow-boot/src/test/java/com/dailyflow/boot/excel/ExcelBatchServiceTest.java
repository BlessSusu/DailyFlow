package com.dailyflow.boot.excel;

import com.dailyflow.ai.NoOpPolishLlmAdapter;
import com.dailyflow.api.dto.ExcelBatchOptions;
import com.dailyflow.boot.service.ReportGenerationService;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.engine.TemplateRuleEngine;
import com.dailyflow.engine.lexicon.LexiconMatcher;
import com.dailyflow.engine.template.TemplateCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;

class ExcelBatchServiceTest {

    private ExcelBatchService excelBatchService;

    @BeforeEach
    void setUp() throws Exception {
        TemplateCatalog catalog = new TemplateCatalog();
        catalog.init();
        TemplateRuleEngine ruleEngine = new TemplateRuleEngine(new LexiconMatcher(), catalog);
        ReportGenerationService generationService = new ReportGenerationService(ruleEngine, new NoOpPolishLlmAdapter());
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
        byte[] result = excelBatchService.processAndExport(file, options);
        assertThat(result).isNotEmpty();
        assertThat(result.length).isGreaterThan(template.length);
    }
}
