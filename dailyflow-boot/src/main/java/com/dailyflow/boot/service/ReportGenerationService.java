package com.dailyflow.boot.service;

import com.dailyflow.ai.PolishLlmAdapter;
import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.GenerateReportResponse;
import com.dailyflow.boot.history.HistoryService;
import com.dailyflow.boot.preference.UserPreferenceService;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import com.dailyflow.engine.TemplateRuleEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReportGenerationService {

    private static final Logger log = LoggerFactory.getLogger(ReportGenerationService.class);

    private final TemplateRuleEngine ruleEngine;
    private final PolishLlmAdapter llmAdapter;
    private final HistoryService historyService;
    private final UserPreferenceService userPreferenceService;

    public ReportGenerationService(
            TemplateRuleEngine ruleEngine,
            PolishLlmAdapter llmAdapter,
            HistoryService historyService,
            UserPreferenceService userPreferenceService) {
        this.ruleEngine = ruleEngine;
        this.llmAdapter = llmAdapter;
        this.historyService = historyService;
        this.userPreferenceService = userPreferenceService;
    }

    public GenerateReportResponse generate(GenerateReportRequest dto, boolean regenerate, String sessionId) {
        GenerateReportRequest enriched = userPreferenceService.applyDefaults(sessionId, dto);
        GenerationRequest request = toDomain(enriched, regenerate);
        EngineType requestedEngine = enriched.engine() != null ? enriched.engine() : EngineType.RULE;

        GenerationResult result;
        boolean fallbackFromLlm = false;

        if (requestedEngine == EngineType.RULE) {
            result = ruleEngine.generate(request);
        } else {
            var llmOutcome = generateWithLlm(request, requestedEngine);
            result = llmOutcome.result();
            fallbackFromLlm = llmOutcome.fallbackFromLlm();
        }

        userPreferenceService.saveFromRequest(sessionId, enriched);
        String historyId = historyService.save(sessionId, enriched, result);
        return new GenerateReportResponse(
                result.markdown(),
                result.plainText(),
                result.engineUsed(),
                result.durationMs(),
                historyId,
                fallbackFromLlm);
    }

    private LlmOutcome generateWithLlm(GenerationRequest request, EngineType engine) {
        GenerationResult ruleResult = ruleEngine.generate(request);
        if (!llmAdapter.isAvailable()) {
            log.info("LLM not available, falling back to RULE engine");
            return new LlmOutcome(
                    new GenerationResult(
                            ruleResult.markdown(),
                            ruleResult.plainText(),
                            EngineType.RULE,
                            ruleResult.durationMs()),
                    true);
        }
        try {
            GenerationResult llmResult = llmAdapter.polish(request, ruleResult.markdown());
            if (engine == EngineType.HYBRID) {
                return new LlmOutcome(
                        new GenerationResult(
                                llmResult.markdown(),
                                llmResult.plainText(),
                                EngineType.HYBRID,
                                ruleResult.durationMs() + llmResult.durationMs()),
                        false);
            }
            return new LlmOutcome(llmResult, false);
        } catch (Exception e) {
            log.warn("LLM generation failed, falling back to RULE: {}", e.getMessage());
            return new LlmOutcome(
                    new GenerationResult(
                            ruleResult.markdown(),
                            ruleResult.plainText(),
                            EngineType.RULE,
                            ruleResult.durationMs()),
                    true);
        }
    }

    private GenerationRequest toDomain(GenerateReportRequest dto, boolean regenerate) {
        return new GenerationRequest(
                dto.role(),
                dto.reportType(),
                dto.keywords(),
                dto.tone() != null ? dto.tone() : ToneType.OBJECTIVE,
                dto.style() != null ? dto.style() : StyleType.NEUTRAL,
                dto.busyLevel() != null ? dto.busyLevel() : 70,
                dto.engine() != null ? dto.engine() : EngineType.RULE,
                regenerate);
    }

    private record LlmOutcome(GenerationResult result, boolean fallbackFromLlm) {}
}
