package com.dailyflow.boot.service;

import com.dailyflow.ai.PolishLlmAdapter;
import com.dailyflow.api.dto.GenerateReportRequest;
import com.dailyflow.api.dto.GenerateReportResponse;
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

    public ReportGenerationService(TemplateRuleEngine ruleEngine, PolishLlmAdapter llmAdapter) {
        this.ruleEngine = ruleEngine;
        this.llmAdapter = llmAdapter;
    }

    public GenerateReportResponse generate(GenerateReportRequest dto, boolean regenerate) {
        GenerationRequest request = toDomain(dto, regenerate);
        EngineType engine = dto.engine() != null ? dto.engine() : EngineType.RULE;

        GenerationResult result = switch (engine) {
            case RULE -> ruleEngine.generate(request);
            case LLM, HYBRID -> generateWithLlm(request, engine);
        };

        return new GenerateReportResponse(
                result.markdown(),
                result.plainText(),
                result.engineUsed(),
                result.durationMs());
    }

    private GenerationResult generateWithLlm(GenerationRequest request, EngineType engine) {
        GenerationResult ruleResult = ruleEngine.generate(request);
        if (!llmAdapter.isAvailable()) {
            log.info("LLM not available, falling back to RULE engine");
            return new GenerationResult(
                    ruleResult.markdown(),
                    ruleResult.plainText(),
                    EngineType.RULE,
                    ruleResult.durationMs());
        }
        try {
            GenerationResult llmResult = llmAdapter.polish(request, ruleResult.markdown());
            if (engine == EngineType.HYBRID) {
                return new GenerationResult(
                        llmResult.markdown(),
                        llmResult.plainText(),
                        EngineType.HYBRID,
                        ruleResult.durationMs() + llmResult.durationMs());
            }
            return llmResult;
        } catch (Exception e) {
            log.warn("LLM generation failed, falling back to RULE: {}", e.getMessage());
            return new GenerationResult(
                    ruleResult.markdown(),
                    ruleResult.plainText(),
                    EngineType.RULE,
                    ruleResult.durationMs());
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
}
