package com.africinvest.erp.agentic.agent;

import com.africinvest.erp.agentic.AgentPrompt;
import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.agentic.tool.documentTool.IDocumentSearchTool;
import com.africinvest.erp.agentic.tool.documentTool.IDocumentTool;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class DocumentAgent implements Agent {

    private final ChatClient simpleChatClient;
    private final IDocumentSearchTool documentSearchTool;
    private final IDocumentTool documentTool;

    public DocumentAgent(ChatClient simpleChatClient,
                         IDocumentSearchTool documentSearchTool,
                         IDocumentTool documentTool) {
        this.simpleChatClient = simpleChatClient;
        this.documentSearchTool = documentSearchTool;
        this.documentTool = documentTool;
    }

    @Override
    public String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String routingReasoning, QueryType queryType) {
        return simpleChatClient
                .prompt("Routing context: " + routingReasoning + "\n\nUser request: " + messageDTO.getContent())
                .system(AgentPrompt.DOCUMENT_AGENT_PROMPT)
                .advisors(advisor)
                .tools(resolveTools(queryType))
                .call()
                .content();
    }

    @Override
    public Object[] resolveTools(QueryType queryType) {
        // Always expose both tools. Orchestrator QueryType SEARCH/DETAIL was designed for
        // Deal/Fund listing vs detail, but for documents "search for mentions of X" is often
        // labeled SEARCH while needing searchDocumentContent (RAG). Restricting tools caused:
        // "attempted to call tool 'searchDocumentContent' which was not in request.tools"
        return new Object[]{documentSearchTool, documentTool};
    }
}
