package com.dailyflow.boot.admin;

import com.dailyflow.engine.template.TemplateCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TemplateReloadService {

    private static final Logger log = LoggerFactory.getLogger(TemplateReloadService.class);

    private final TemplateCatalog templateCatalog;

    public TemplateReloadService(TemplateCatalog templateCatalog) {
        this.templateCatalog = templateCatalog;
    }

    public void reload() {
        try {
            templateCatalog.reload();
            log.info("Templates and lexicon reloaded");
        } catch (Exception e) {
            throw new IllegalStateException("热更新失败: " + e.getMessage(), e);
        }
    }
}
