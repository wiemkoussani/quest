package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.tool.dealTool.IDealSearchTool;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DealAgent implements Agent {

    private final ChatClient simpleChatClient;
    private final IDealTool dealTool;
    private final IDealSearchTool dealSearchTool;
    private final ICommonService commonService;

    public DealAgent(ChatClient simpleChatClient, IDealTool dealTool , IDealSearchTool dealSearchTool, ICommonService commonService) {
        this.simpleChatClient = simpleChatClient;
        this.dealTool = dealTool;
        this.dealSearchTool = dealSearchTool;
        this.commonService = commonService;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {

        return simpleChatClient
                .prompt("Routing context: " + RoutingReasoning + "\n\nUser request: " + messageDTO.getContent())
                .system(AgentPrompt.DEAL_AGENT_PROMPT_NEW)
                .advisors(advisor)
                .tools(resolveTools(queryType))
                .call()
                .content();
    }

    public Object[] resolveTools(QueryType queryType) {
        if (queryType == null) {
            log.warn("[DEAL AGENT] queryType is null, falling back to full tool set");
            return new Object[]{dealSearchTool, commonService, dealTool};
        }
        return switch (queryType) {
            case SEARCH -> new Object[]{dealSearchTool, commonService};
            case DETAIL -> new Object[]{dealTool, commonService};
            default -> new Object[]{dealSearchTool, commonService, dealTool};
        };
    }
}
