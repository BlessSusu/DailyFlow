package com.dailyflow.engine.lexicon;

import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.engine.config.LexiconData;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

@Component
public class LexiconMatcher {

    private final Map<RoleType, LexiconData> lexicons = new EnumMap<>(RoleType.class);

    public LexiconMatcher() {
        for (RoleType role : RoleType.values()) {
            lexicons.put(role, loadLexicon(role.name().toLowerCase()));
        }
    }

    public String polish(String text, RoleType role, StyleType style) {
        if (style == StyleType.FACTUAL) {
            return text.trim();
        }
        String result = text.trim();
        LexiconData lexicon = lexicons.get(role);
        if (lexicon == null) {
            return result;
        }
        for (LexiconData.ReplacementEntry entry : lexicon.getReplacements()) {
            if (entry.getFrom() != null && entry.getTo() != null) {
                result = result.replaceAll("(?i)" + java.util.regex.Pattern.quote(entry.getFrom()), entry.getTo());
            }
        }
        if (style == StyleType.PROFESSIONAL && !lexicon.getVerbs().isEmpty()) {
            String verb = lexicon.getVerbs().get(0);
            if (!result.startsWith(verb) && result.length() > 2) {
                result = verb + result;
            }
        }
        return result;
    }

    private LexiconData loadLexicon(String name) {
        ClassPathResource resource = new ClassPathResource("lexicon/" + name + ".yaml");
        Yaml yaml = new Yaml();
        try (InputStream in = resource.getInputStream()) {
            LexiconData data = yaml.loadAs(in, LexiconData.class);
            return data != null ? data : new LexiconData();
        } catch (IOException e) {
            return new LexiconData();
        }
    }
}
