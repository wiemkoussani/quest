package com.africinvest.erp.agentic.coordinator;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ToolCallingConfig {

    @Bean
    @Primary
    public ToolCallingManager safeToolCallingManager(
            ObservationRegistry observationRegistry,
            ToolCallbackResolver toolCallbackResolver,
            ToolExecutionExceptionProcessor toolExecutionExceptionProcessor,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager) {

        return new SafeToolCallingManager(
                observationRegistry,
                toolCallbackResolver,
                toolExecutionExceptionProcessor,
                objectMapper,
                transactionManager
        );
    }
}
