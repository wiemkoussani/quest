package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;

import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.fundTool.IFundSearchTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;

import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FundAgent implements Agent {
    private final ChatClient simpleChatClient;
    private final IFundTool fundTool;
    private final IFundSearchTool fundSearchTool;

    public FundAgent(ChatClient simpleChatClient, IFundTool fundTool, IFundSearchTool fundSearchTool) {
        this.simpleChatClient = simpleChatClient;
        this.fundTool = fundTool;
        this.fundSearchTool = fundSearchTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {

        return simpleChatClient
                .prompt("Routing context: " + RoutingReasoning + "\n\nUser request: " + messageDTO.getContent())
                .system(AgentPrompt.FUND_AGENT_PROMPT_NEW)
                .advisors(advisor)
                .tools(resolveTools(queryType))
                .call()
                .content();
    }


    public Object[] resolveTools(QueryType queryType) {
        if (queryType == null) {
            log.warn("[FUND AGENT] queryType is null, falling back to full tool set");
            return new Object[]{fundSearchTool, fundTool};
        }
        return switch (queryType) {
            case SEARCH -> new Object[]{fundSearchTool};
            case DETAIL -> new Object[]{fundTool};
            default -> new Object[]{fundSearchTool, fundTool};
        };
    }
}
