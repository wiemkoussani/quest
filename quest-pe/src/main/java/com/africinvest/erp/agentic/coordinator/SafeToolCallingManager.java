package com.africinvest.erp.agentic.coordinator;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

public class SafeToolCallingManager implements ToolCallingManager {

    private final DefaultToolCallingManager delegate;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    public SafeToolCallingManager(ObservationRegistry observationRegistry,
                                  ToolCallbackResolver toolCallbackResolver,
                                  ToolExecutionExceptionProcessor toolExecutionExceptionProcessor,
                                  ObjectMapper objectMapper,
                                  PlatformTransactionManager transactionManager) {
        this.delegate = DefaultToolCallingManager.builder()
                .observationRegistry(observationRegistry)
                .toolCallbackResolver(toolCallbackResolver)
                .toolExecutionExceptionProcessor(toolExecutionExceptionProcessor)
                .build();
        this.objectMapper = objectMapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setReadOnly(true);
    }

    @Override
    public List<ToolDefinition> resolveToolDefinitions(ToolCallingChatOptions chatOptions) {
        return delegate.resolveToolDefinitions(chatOptions);
    }

    @Override
    public ToolExecutionResult executeToolCalls(Prompt prompt, ChatResponse chatResponse) {
        // Open a transaction so lazy collections can be initialized during serialization
        return transactionTemplate.execute(status -> delegate.executeToolCalls(prompt, chatResponse));
    }
}