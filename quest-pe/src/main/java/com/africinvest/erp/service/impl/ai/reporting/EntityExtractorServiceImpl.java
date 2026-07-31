package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.archetype.PeReportArchetype;
import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.prompt.ReportingPrompt;
import com.africinvest.erp.service.ai.reporting.IEntityExtractorService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EntityExtractorServiceImpl implements IEntityExtractorService {

    private final ChatClient simpleChatClient;
    private final IPromptBuilderService promptBuilderService;

    public EntityExtractorServiceImpl(@Qualifier("simpleChatClient") ChatClient simpleChatClient,
                                      IPromptBuilderService promptBuilderService) {
        this.simpleChatClient = simpleChatClient;
        this.promptBuilderService = promptBuilderService;
    }

    @Override
    public ExtractedEntities extract(String subject) {
        if (subject == null || subject.isBlank()) {
            return chitchatFallback(null);
        }

        String raw;
        try {
            raw = simpleChatClient.prompt()
                    .system(String.format(ReportingPrompt.ENTITY_EXTRACTION_PROMPT,
                            PeReportArchetype.keysGroupedByFamily()))
                    .user(subject.trim())
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Entity extraction LLM call failed", e);
            return chitchatFallback(null);
        }

        if (raw == null || raw.isBlank()) {
            return chitchatFallback(null);
        }

        try {
            String json = promptBuilderService.extractJsonObject(raw);
            return promptBuilderService.parseJsonToEntity(stripTrailingCommas(json), ExtractedEntities.class);
        } catch (Exception e) {
            // Model produced prose instead of JSON — treat raw text as conversational reply.
            log.warn("Entity extraction JSON parse failed; treating as chitchat. Raw: {}", raw, e);
            return chitchatFallback(raw.trim());
        }
    }

    /** The model occasionally emits a trailing comma before a closing brace/bracket
     *  ("reportType": "X",\n}) — valid to it, fatal to strict Jackson. Losing the parse here
     *  silently downgrades the request to chitchat and drops the extracted reportType, so strip
     *  the commas rather than rely on downstream subject recovery. */
    private static String stripTrailingCommas(String json) {
        return json.replaceAll(",\\s*([}\\]])", "$1");
    }

    private static ExtractedEntities chitchatFallback(String reply) {
        return new ExtractedEntities(
                ExtractedEntities.INTENT_CHITCHAT,
                reply,
                null, null, null, null, null, null, null, null, null
        );
    }
}
