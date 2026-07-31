package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.portfolioTool.IPortfolioSearchTool;
import com.africinvest.erp.agentic.tool.portfolioTool.IPortfolioTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class PortfolioAgent implements Agent {

    private final ChatClient fastChatClient;
    private final IPortfolioTool portfolioTool;
    private final IPortfolioSearchTool portfolioSearchTool;

    public PortfolioAgent(ChatClient fastChatClient, IPortfolioTool portfolioTool , IPortfolioSearchTool portfolioSearchTool ) {
        this.fastChatClient = fastChatClient;
        this.portfolioTool = portfolioTool;
        this.portfolioSearchTool = portfolioSearchTool ;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
        return fastChatClient
                .prompt(messageDTO.getContent())
                .system(AgentPrompt.PORTFOLIO_AGENT_PROMPT)
                .advisors(advisor)
                .tools(portfolioTool , portfolioSearchTool)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
