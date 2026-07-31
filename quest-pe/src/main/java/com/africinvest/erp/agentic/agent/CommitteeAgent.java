package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.committeeTool.ICommitteeSearchTool;
import com.africinvest.erp.agentic.tool.committeeTool.ICommitteeTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class CommitteeAgent implements Agent{
    private final ChatClient simpleChatClient;
    private final ICommitteeTool committeeTool;
    private final ICommitteeSearchTool committeeSearchTool;

    public CommitteeAgent(ChatClient simpleChatClient, ICommitteeTool committeeTool, ICommitteeSearchTool committeeSearchTool) {
        this.simpleChatClient = simpleChatClient;
        this.committeeTool = committeeTool;
        this.committeeSearchTool = committeeSearchTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType) {
        return simpleChatClient
                .prompt(messageDTO.getContent())
                .system(AgentPrompt.COMMITTEE_AGENT_PROMPT)
                .tools(committeeTool, committeeSearchTool)
                .advisors(advisor)
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        return new Object[0];
    }
}
