package com.dailyflow.boot.web;

import com.dailyflow.api.dto.TemplateResponse;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.TemplateInfo;
import com.dailyflow.engine.template.TemplateCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/templates")
public class TemplateController {

    private final TemplateCatalog templateCatalog;

    public TemplateController(TemplateCatalog templateCatalog) {
        this.templateCatalog = templateCatalog;
    }

    @GetMapping
    public List<TemplateResponse> listTemplates(
            @RequestParam RoleType role,
            @RequestParam ReportType type) {
        return templateCatalog.listTemplates(role, type).stream()
                .map(this::toResponse)
                .toList();
    }

    private TemplateResponse toResponse(TemplateInfo info) {
        return new TemplateResponse(
                info.id(),
                info.role(),
                info.reportType(),
                info.title(),
                info.quickPhrases());
    }
}
