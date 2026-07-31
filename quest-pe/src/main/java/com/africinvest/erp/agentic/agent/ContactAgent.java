package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.tool.contactTool.IContactSearchTool;
import com.africinvest.erp.agentic.tool.contactTool.IContactTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ContactAgent implements Agent {
    private final ChatClient simpleChatClient;
    private final IContactTool contactTool;
    private final IContactSearchTool contactSearchTool;
    private final ICommonService communService;

    public ContactAgent(ChatClient simpleChatClient, IContactTool contactTool, IContactSearchTool contactSearchTool, ICommonService communService) {
        this.simpleChatClient = simpleChatClient;
        this.contactTool = contactTool;
        this.contactSearchTool = contactSearchTool;
        this.communService = communService;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {

        return simpleChatClient
                .prompt(messageDTO.getContent())
                .system(AgentPrompt.CONTACT_AGENT_PROMPT)
                .advisors(advisor)
                .tools(contactSearchTool, contactTool, communService)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
