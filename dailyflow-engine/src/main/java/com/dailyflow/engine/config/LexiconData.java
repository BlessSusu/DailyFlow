package com.dailyflow.engine.config;

import java.util.ArrayList;
import java.util.List;

public class LexiconData {

    private List<ReplacementEntry> replacements = new ArrayList<>();
    private List<String> verbs = new ArrayList<>();

    public List<ReplacementEntry> getReplacements() {
        return replacements;
    }

    public void setReplacements(List<ReplacementEntry> replacements) {
        this.replacements = replacements != null ? replacements : new ArrayList<>();
    }

    public List<String> getVerbs() {
        return verbs;
    }

    public void setVerbs(List<String> verbs) {
        this.verbs = verbs != null ? verbs : new ArrayList<>();
    }

    public static class ReplacementEntry {
        private String from;
        private String to;

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }
    }
}
