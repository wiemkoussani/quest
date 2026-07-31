package com.africinvest.erp.service.ai.conversation;

import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import reactor.core.publisher.Flux;

import java.security.Principal;
import java.util.List;

public interface IAIConversationMessagingService {
    Flux<String> sendMessage(Principal principal, List<Long> documentIds, AIMessageDTO messageDTO);
    String sendMessageWithTool(Principal principal, AIMessageDTO messageDTO);
}
