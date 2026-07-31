package com.africinvest.erp.agentic.agent;


import com.africinvest.erp.agentic.model.routing.QueryType;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.impl.ai.conversation.ConversationCompactingAdvisor;

public interface Agent {
    String handle(AIMessageDTO messageDTO, ConversationCompactingAdvisor advisor, String RoutingReasoning, QueryType queryType);
    Object[] resolveTools(QueryType queryType);

    }
