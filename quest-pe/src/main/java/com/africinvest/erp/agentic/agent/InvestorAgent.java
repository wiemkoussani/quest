package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.investorTool.InvestorSearchTool;
import com.africinvest.erp.agentic.tool.investorTool.InvestorTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class InvestorAgent implements Agent {
        private final ChatClient fastChatClient;
        private final InvestorTool investorTool;
        private final InvestorSearchTool investorSearchTool ;

        public InvestorAgent(ChatClient fastChatClient, InvestorTool investorTool , InvestorSearchTool investorSearchTool) {
            this.fastChatClient = fastChatClient;
            this.investorTool = investorTool;
            this.investorSearchTool = investorSearchTool ;
        }

        @Override
        public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
            return fastChatClient
                    .prompt(messageDTO.getContent())
                    .system(AgentPrompt.INVESTOR_AGENT_PROMPT_V1)
                    .advisors(advisor)
                    .tools(investorTool , investorSearchTool)
                    .call()
                    .content();
        }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}


