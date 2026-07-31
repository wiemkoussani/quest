package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;

import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.fundRaisingTool.IFundRaisingTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;

import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FundRaisingAgent implements Agent {
    private final ChatClient simpleChatClient;
    private final IFundRaisingTool fundRaisingTool;

    public FundRaisingAgent(ChatClient simpleChatClient, IFundRaisingTool fundRaisingTool) {
        this.simpleChatClient = simpleChatClient;
        this.fundRaisingTool = fundRaisingTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
        try {
            log.debug("FundRaisingAgent handling request: {}", messageDTO.getContent());

            String content = this.simpleChatClient.prompt(messageDTO.getContent())
                    .system(AgentPrompt.FUNDRAISING_AGENT_PROMPT)
                    .advisors(advisor)
                    .tools(fundRaisingTool)
                    .call()
                    .content();

            log.debug("FundRaisingAgent response: {}", content);

            if (content == null || content.trim().isEmpty()) {
                return "Sorry, I couldn't retrieve fund raising information at this time.";
            }
            
            return content;
        } catch (Exception e) {
            log.error("Error while processing fund raising agent request", e);
            return "Sorry, something went wrong while retrieving fund raising information.";
        }
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
