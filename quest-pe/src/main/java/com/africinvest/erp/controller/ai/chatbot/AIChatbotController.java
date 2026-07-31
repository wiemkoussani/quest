package com.africinvest.erp.controller.ai.chatbot;

import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversationDTO;
import com.africinvest.erp.domain.ai.chatbot.conversation.AIConversationNamesDto;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.service.ai.conversation.IAIConversationMessagingService;
import com.africinvest.erp.service.ai.conversation.IAIConversationService;
import com.africinvest.erp.service.ai.message.IAIMessageService;
import jakarta.validation.constraints.NotNull;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;


@Slf4j
@RequestMapping("/erp/ai/chatbot")
@RestController
public class AIChatbotController {

  private final IAIConversationService conversationService;
  private final IAIConversationMessagingService conversationMessagingService;
  private final IAIMessageService aiMessageService;

  public AIChatbotController(
          IAIConversationService conversationService, IAIConversationMessagingService conversationMessagingService , IAIMessageService aiMessageService) {
    this.conversationService = conversationService;
    this.conversationMessagingService = conversationMessagingService;
    this.aiMessageService = aiMessageService;
  }


  @PostMapping("/upload")
  public ResponseEntity<Long> createUploadModeConversation(
      Principal principal,
      @RequestParam(name = "documentId") Long documentId
  ) {
      return new ResponseEntity<>(conversationService.createUploadModeConversation(principal, documentId).getId(), HttpStatus.OK);
  }

  @PostMapping("/select")
  public ResponseEntity<Long> createSelectModeConversation(
      Principal principal
  ){
    return new ResponseEntity<>(conversationService.createSelectModeConversation(principal).getId(), HttpStatus.OK);
  }

  @PostMapping("/all")
  public ResponseEntity<Long> createAllModeConversation(Principal principal){
    return ResponseEntity.ok(conversationService.createAllModeConversation(principal).getId());
  }

  @PostMapping("/agent")
  public ResponseEntity<Long> createAgentModeConversation(Principal principal){
    return ResponseEntity.ok(conversationService.createAgentModeConversation(principal).getId());
  }

  @GetMapping("/rag")
  public List<AIConversationNamesDto> getSortedRagConversations(Principal principal){
    return conversationService.getSortedRagConversations(principal);
  }
  @GetMapping("/agent")
  public List<AIConversationNamesDto> getSortedAgentConversations(Principal principal){
    return conversationService.getSortedAgentConversations(principal);
  }

  @GetMapping(value = "/{conversationId}")
  public ResponseEntity<AIConversationDTO> getConversationById(
      Principal principal,
      @PathVariable("conversationId") long conversationId) {

    return ResponseEntity.ok(conversationService.getConversationDTOById(principal, conversationId));
  }

  @PutMapping("/{conversationId}/name")
  public ResponseEntity<AIConversationDTO> editConversationName(
          Principal principal,
          @PathVariable long conversationId,
          @RequestParam String newName
  ) {
      return ResponseEntity.ok( conversationService.editName(principal, conversationId, newName));
  }

  @DeleteMapping("/{conversationId}")
  public ResponseEntity<Void> deleteConversationById(Principal principal, @PathVariable long conversationId) {
    conversationService.deleteConversationById(principal, conversationId);
    return ResponseEntity.noContent().build();
  }


  @PostMapping(value = "/messages", produces = "text/event-stream;charset=UTF-8")
  public Flux<byte[]> sendMessage(
          Principal principal,
          @NotNull @RequestParam("documentIds") List<Long> documentIds,
          @RequestBody AIMessageDTO messageDto) {

    log.info("asking for query {}", messageDto.getContent());

    // Convert the Flux<String> from service into UTF-8 bytes
    return conversationService.sendMessage(principal, documentIds, messageDto)
            .map(s -> (s + "\n").getBytes(StandardCharsets.UTF_8));
  }

  @PostMapping(value = "/assistant")
  public ResponseEntity<String> askAssistant(
          Principal principal,
          @RequestBody AIMessageDTO messageDto) {

    log.info("Assistant request for conversation: {}", messageDto.getConversationId());
    String vizMetaJson = conversationMessagingService.sendMessageWithTool(principal, messageDto);
    log.info("Assistant response ready for conversation: {}", messageDto.getConversationId());
    return ResponseEntity.ok(vizMetaJson);
  }

  @PutMapping("/messages/{id}")
  public ResponseEntity<AIMessageDTO> updateMessage(
          @PathVariable Long id,
          @RequestBody AIMessageDTO messageDTO) {
    return ResponseEntity.ok(aiMessageService.updateMessage(id, messageDTO));
  }


}
