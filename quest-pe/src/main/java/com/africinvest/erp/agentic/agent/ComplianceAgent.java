package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.compliance.ComplianceTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ComplianceAgent implements Agent {
    private final ChatClient fastChatClient;
    private final ComplianceTool complianceTool  ;

    public ComplianceAgent(ChatClient fastChatClient, ComplianceTool complianceTool) {
        this.fastChatClient = fastChatClient;
        this.complianceTool = complianceTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning , QueryType queryType) {
        return fastChatClient
                .prompt(messageDTO.getContent())
                .system(AgentPrompt.COMPLIANCE_AGENT_PROMPT)
                .advisors(advisor)
                .tools(complianceTool)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }

}
