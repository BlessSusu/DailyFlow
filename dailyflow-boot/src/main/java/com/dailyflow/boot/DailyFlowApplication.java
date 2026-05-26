package com.dailyflow.boot;

import com.dailyflow.ai.AiConfiguration;
import com.dailyflow.engine.EngineConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({EngineConfiguration.class, AiConfiguration.class})
public class DailyFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(DailyFlowApplication.class, args);
    }
}
