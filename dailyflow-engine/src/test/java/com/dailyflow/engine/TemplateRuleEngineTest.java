package com.dailyflow.engine;

import com.dailyflow.core.domain.EngineType;
import com.dailyflow.core.domain.GenerationRequest;
import com.dailyflow.core.domain.GenerationResult;
import com.dailyflow.core.domain.ReportType;
import com.dailyflow.core.domain.RoleType;
import com.dailyflow.core.domain.StyleType;
import com.dailyflow.core.domain.ToneType;
import com.dailyflow.engine.lexicon.LexiconMatcher;
import com.dailyflow.engine.template.TemplateCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateRuleEngineTest {

    private TemplateRuleEngine engine;

    @BeforeEach
    void setUp() throws Exception {
        TemplateCatalog catalog = new TemplateCatalog();
        catalog.init();
        engine = new TemplateRuleEngine(new LexiconMatcher(), catalog);
    }

    @Test
    void generatesRdDailyReport() {
        GenerationRequest request = new GenerationRequest(
                RoleType.RD,
                ReportType.DAILY,
                List.of("修复支付bug", "联调订单接口"),
                ToneType.OBJECTIVE,
                StyleType.PROFESSIONAL,
                80,
                EngineType.RULE,
                false);

        GenerationResult result = engine.generate(request);

        assertThat(result.markdown()).contains("研发日报");
        assertThat(result.markdown()).contains("今日完成");
        assertThat(result.engineUsed()).isEqualTo(EngineType.RULE);
    }
}
