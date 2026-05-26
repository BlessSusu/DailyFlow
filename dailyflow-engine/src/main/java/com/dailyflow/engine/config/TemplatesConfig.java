package com.dailyflow.engine.config;

import java.util.ArrayList;
import java.util.List;

public class TemplatesConfig {

    private List<RoleEntry> roles = new ArrayList<>();
    private List<TemplateEntry> templates = new ArrayList<>();

    public List<RoleEntry> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleEntry> roles) {
        this.roles = roles != null ? roles : new ArrayList<>();
    }

    public List<TemplateEntry> getTemplates() {
        return templates;
    }

    public void setTemplates(List<TemplateEntry> templates) {
        this.templates = templates != null ? templates : new ArrayList<>();
    }

    public static class RoleEntry {
        private String code;
        private String label;
        private String defaultTemplateId;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getDefaultTemplateId() {
            return defaultTemplateId;
        }

        public void setDefaultTemplateId(String defaultTemplateId) {
            this.defaultTemplateId = defaultTemplateId;
        }
    }

    public static class TemplateEntry {
        private String id;
        private String role;
        private String reportType;
        private String title;
        private String file;
        private List<String> quickPhrases = new ArrayList<>();

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getReportType() {
            return reportType;
        }

        public void setReportType(String reportType) {
            this.reportType = reportType;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getFile() {
            return file;
        }

        public void setFile(String file) {
            this.file = file;
        }

        public List<String> getQuickPhrases() {
            return quickPhrases;
        }

        public void setQuickPhrases(List<String> quickPhrases) {
            this.quickPhrases = quickPhrases != null ? quickPhrases : new ArrayList<>();
        }
    }
}
