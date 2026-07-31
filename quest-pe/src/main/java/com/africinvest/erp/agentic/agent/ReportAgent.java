package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.domain.ai.chatbot.message.MessageSender;
import com.africinvest.erp.service.ai.message.IAIMessageService;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportAgent implements Agent {

    private final ChatClient           fastChatClient;
    private final IAIMessageService    aiMessageService;

    @Override
    public String handle(AIMessageDTO messageDTO,
                         ConversationCompactingAdvisor advisor,
                         String routingReasoning, QueryType queryType) {

        List<AIMessage> messages = aiMessageService
                .getMessagesByConversationId(messageDTO.getConversationId());

        StringBuilder transcript = new StringBuilder();
        for (AIMessage msg : messages) {
            if (msg.getSender() == MessageSender.USER) {
                if (msg.getContent() == null || msg.getContent().isBlank()) continue;
                transcript.append("User: ").append(msg.getContent().strip()).append("\n\n");
            } else {
                if (msg.getFormattedContent() == null || msg.getFormattedContent().isBlank()) continue;
                transcript.append("Assistant: ").append(msg.getFormattedContent().strip()).append("\n\n");
            }
        }

        return fastChatClient
                .prompt()
                .system(AgentPrompt.REPORT_AGENT_PROMPT)
                .user("Generate a report from this conversation:\n\n" + transcript)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}