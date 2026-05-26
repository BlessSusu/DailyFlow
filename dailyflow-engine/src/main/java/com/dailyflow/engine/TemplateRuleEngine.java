package com.dailyflow.engine;

import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import com.dailyflow.core.domain.EngineType;
import com.dailyflow.engine.lexicon.LexiconMatcher;
import com.dailyflow.engine.template.TemplateCatalog;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class TemplateRuleEngine {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LexiconMatcher lexiconMatcher;
    private final TemplateCatalog templateCatalog;

    public TemplateRuleEngine(LexiconMatcher lexiconMatcher, TemplateCatalog templateCatalog) {
        this.lexiconMatcher = lexiconMatcher;
        this.templateCatalog = templateCatalog;
    }

    public GenerationResult generate(GenerationRequest request) {
        long start = System.currentTimeMillis();
        String templateId = templateCatalog.resolveTemplateId(request.role(), request.reportType());
        String body = templateCatalog.getTemplateBody(templateId);
        if (body == null) {
            throw new IllegalStateException("Template not found: " + templateId);
        }

        List<String> polished = request.keywords().stream()
                .map(k -> lexiconMatcher.polish(k, request.role(), request.style()))
                .map(item -> formatBullet(item, request.tone(), request.busyLevel()))
                .toList();

        int splitIndex = Math.max(1, (int) Math.ceil(polished.size() * 0.7));
        if (request.regenerate()) {
            splitIndex = Math.max(1, polished.size() - splitIndex);
            if (splitIndex >= polished.size()) {
                splitIndex = Math.max(1, polished.size() - 1);
            }
        }

        List<String> completed = polished.subList(0, Math.min(splitIndex, polished.size()));
        List<String> inProgress = polished.subList(Math.min(splitIndex, polished.size()), polished.size());

        String completedItems = toBulletList(completed);
        String inProgressItems = inProgress.isEmpty()
                ? "- 持续推进在手事项"
                : toBulletList(inProgress);
        String riskSection = buildRiskSection(request.tone(), request.busyLevel());

        String title = templateCatalog.getTitle(templateId);
        String date = LocalDate.now().format(DATE_FMT);

        String markdown = body
                .replace("{{title}}", title)
                .replace("{{date}}", date)
                .replace("{{completedItems}}", completedItems)
                .replace("{{inProgressItems}}", inProgressItems)
                .replace("{{riskSection}}", riskSection);

        long duration = System.currentTimeMillis() - start;
        return new GenerationResult(markdown, stripMarkdown(markdown), EngineType.RULE, duration);
    }

    private String formatBullet(String item, ToneType tone, int busyLevel) {
        String prefix = switch (tone) {
            case POSITIVE -> busyLevel >= 60 ? "顺利推进：" : "积极推进：";
            case BLOCKED -> "需协助：";
            case OBJECTIVE -> "";
        };
        if (tone == ToneType.OBJECTIVE && busyLevel >= 80 && ThreadLocalRandom.current().nextBoolean()) {
            prefix = "已完成：";
        }
        return prefix + item;
    }

    private String buildRiskSection(ToneType tone, int busyLevel) {
        return switch (tone) {
            case BLOCKED -> "- 当前存在阻塞项，需协调资源/support 支持推进";
            case POSITIVE -> busyLevel >= 70
                    ? "- 整体进展顺利，暂无重大风险"
                    : "- 部分事项进度偏慢，明日将重点推进";
            case OBJECTIVE -> "- 暂无重大风险（请根据实际情况补充）";
        };
    }

    private String toBulletList(List<String> items) {
        if (items.isEmpty()) {
            return "- 暂无";
        }
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            sb.append("- ").append(item).append("\n");
        }
        return sb.toString().trim();
    }

    private String stripMarkdown(String markdown) {
        return markdown
                .replaceAll("^#+\\s*", "")
                .replaceAll("\\*\\*", "")
                .replaceAll("^---.*", "")
                .trim();
    }
}
