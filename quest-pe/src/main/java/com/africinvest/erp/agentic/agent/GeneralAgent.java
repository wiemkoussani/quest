package com.africinvest.erp.agentic.agent;


import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.generalTool.IGeneralTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class GeneralAgent implements Agent {
    private final ChatClient simpleChatClient;
    private final IGeneralTool generalTool;

    public GeneralAgent(ChatClient simpleChatClient, IGeneralTool generalTool) {
        this.simpleChatClient = simpleChatClient;
        this.generalTool = generalTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
        return simpleChatClient
                .prompt("Routing context: " + RoutingReasoning + "\n\nUser request: " + messageDTO.getContent())
            .system(AgentPrompt.GENERAL_AGENT_PROMPT)
            .advisors(advisor)
            .tools(generalTool)
            .call()
            .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
