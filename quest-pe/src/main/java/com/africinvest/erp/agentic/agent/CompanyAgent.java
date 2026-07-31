package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.companyTool.CompanyToolImpl;
import com.africinvest.erp.agentic.tool.companyTool.ICompanySearchTool;
import com.africinvest.erp.agentic.tool.companyTool.ICompanyTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class CompanyAgent implements Agent {

    private final ChatClient simpleChatClient;
    private final ICompanyTool companyTool;
    private final ICompanySearchTool companySearchTool ;

    public CompanyAgent(ChatClient simpleChatClient, ICompanyTool companyTool , ICompanySearchTool companySearchTool) {
        this.simpleChatClient = simpleChatClient;
        this.companyTool = companyTool;
        this.companySearchTool = companySearchTool ;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
        return simpleChatClient
                .prompt(messageDTO.getContent())
                .system(AgentPrompt.COMPANY_AGENT_PROMPT)
                .tools(companyTool , companySearchTool)
                .advisors(advisor)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
