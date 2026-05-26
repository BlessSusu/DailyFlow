package com.dailyflow.engine.template;

import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleInfo;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.TemplateInfo;
import com.dailyflow.engine.config.TemplatesConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class TemplateCatalog {

    private final Map<String, TemplatesConfig.TemplateEntry> templatesById = new ConcurrentHashMap<>();
    private final Map<String, String> templateBodies = new ConcurrentHashMap<>();
    private List<RoleInfo> roles = List.of();
    private List<TemplateInfo> templateInfos = List.of();

    @PostConstruct
    public void init() throws IOException {
        templatesById.clear();
        templateBodies.clear();
        ClassPathResource configResource = new ClassPathResource("templates-config.yaml");
        TemplatesConfig config;
        try (InputStream in = configResource.getInputStream()) {
            config = new Yaml().loadAs(in, TemplatesConfig.class);
        }
        if (config == null) {
            throw new IllegalStateException("templates-config.yaml is missing");
        }

        roles = config.getRoles().stream()
                .map(r -> new RoleInfo(
                        RoleType.valueOf(r.getCode()),
                        r.getLabel(),
                        r.getDefaultTemplateId()))
                .collect(Collectors.toList());

        for (TemplatesConfig.TemplateEntry entry : config.getTemplates()) {
            templatesById.put(entry.getId(), entry);
            ClassPathResource bodyResource = new ClassPathResource(entry.getFile());
            String body = new String(bodyResource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            templateBodies.put(entry.getId(), body);
        }

        templateInfos = config.getTemplates().stream()
                .map(e -> new TemplateInfo(
                        e.getId(),
                        RoleType.valueOf(e.getRole()),
                        ReportType.valueOf(e.getReportType()),
                        e.getTitle(),
                        List.copyOf(e.getQuickPhrases())))
                .collect(Collectors.toList());
    }

    public void reload() throws IOException {
        init();
    }

    public List<RoleInfo> listRoles() {
        return roles;
    }

    public List<TemplateInfo> listTemplates(RoleType role, ReportType reportType) {
        return templateInfos.stream()
                .filter(t -> t.role() == role && t.reportType() == reportType)
                .collect(Collectors.toList());
    }

    public Optional<TemplateInfo> findTemplate(RoleType role, ReportType reportType) {
        return templateInfos.stream()
                .filter(t -> t.role() == role && t.reportType() == reportType)
                .findFirst();
    }

    public String getTemplateBody(String templateId) {
        return templateBodies.get(templateId);
    }

    public String resolveTemplateId(RoleType role, ReportType reportType) {
        return findTemplate(role, reportType)
                .map(TemplateInfo::id)
                .orElse(role.name().toLowerCase() + "-" + reportType.name().toLowerCase());
    }

    public String getTitle(String templateId) {
        TemplatesConfig.TemplateEntry entry = templatesById.get(templateId);
        return entry != null ? entry.getTitle() : "工作汇报";
    }
}
