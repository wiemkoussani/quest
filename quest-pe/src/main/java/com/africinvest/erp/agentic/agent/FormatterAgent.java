package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class FormatterAgent {
    private final ChatClient formatterChatClient;

    public FormatterAgent(@Qualifier("formatterChatClient") ChatClient formatterChatClient) {
        this.formatterChatClient = formatterChatClient;
    }

    public String format(String combinedResponse) {
        if (combinedResponse == null || combinedResponse.isBlank()) {
            return "<div style=\"text-align:center;color:#6b7280;font-style:italic;padding:32px\">No response available.</div>";
        }
        return formatterChatClient
                .prompt()
                .system(AgentPrompt.FORMATTER_AGENT_PROMPT_BASIC)
                .user(combinedResponse)
                .call()
                .content();
    }
}
