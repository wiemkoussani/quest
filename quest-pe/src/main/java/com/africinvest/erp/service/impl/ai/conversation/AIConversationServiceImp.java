package com.africinvest.erp.service.impl.ai.conversation;

import com.africinvest.erp.agentic.agent.VisualizationAnalyzerAgent;
import com.africinvest.erp.agentic.coordinator.ChunkWithIntent;
import com.africinvest.erp.agentic.rag.IRagQueryService;
import com.africinvest.erp.agentic.rag.model.RagAnswerDTO;
import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.domain.ai.chatbot.conversation.*;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessage;
import com.africinvest.erp.domain.ai.chatbot.message.AIMessageDTO;
import com.africinvest.erp.domain.ai.chatbot.message.MessageSender;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.openAi.response.OutputItem;
import com.africinvest.erp.dto.ai.openAi.response.ResponseDTO;
import com.africinvest.erp.dto.ai.openAi.vectorStore.VectorStoreFileDTO;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.exception.custom.ConversationNotFoundException;
import com.africinvest.erp.repository.ai.chatbot.AIConversationRepository;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.ai.conversation.IAIConversationService;
import com.africinvest.erp.service.ai.docment.IAiDocumentService;
import com.africinvest.erp.service.ai.message.IAIMessageService;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.document.IDocumentService;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.SignalType;

@Slf4j
@Service
public class AIConversationServiceImp implements IAIConversationService {

  private final AIConversationRepository conversationRepository;
    private final AIConversationMapper conversationMapper;
  private final AIConversationNamesMapper conversationNamesMapper;
  private final IAIMessageService aiMessageService;
    private final IDocumentService documentService;
  private final AiClientProperties aiClientProperties;
  private final IAiChatService<OpenAiTextRequestDto> openAiChatService;
  private final AIUserService userService;
  private final IQuestAiClient questAiClient;
  private final IAiDocumentService aiDocumentService;
  private final IRagQueryService ragQueryService;
  private final VisualizationAnalyzerAgent visualizationAnalyzerAgent;
  private final TokenCountEstimator tokenCountEstimator;

  public AIConversationServiceImp(
          AIConversationRepository conversationRepository,
          AIConversationMapper conversationMapper,
          AIConversationNamesMapper conversationNamesMapper,
          IAIMessageService aiMessageService,
          IDocumentService documentService, AiClientProperties aiClientProperties, IAiChatService<OpenAiTextRequestDto> openAiChatService, AIUserService userService, IQuestAiClient questAiClient, IAiDocumentService aiDocumentService,
          @org.springframework.beans.factory.annotation.Autowired(required = false) IRagQueryService ragQueryService,
          VisualizationAnalyzerAgent visualizationAnalyzerAgent) {
    this.conversationRepository = conversationRepository;
    this.conversationMapper = conversationMapper;
    this.conversationNamesMapper = conversationNamesMapper;
    this.aiMessageService = aiMessageService;
    this.documentService = documentService;
    this.aiClientProperties = aiClientProperties;
    this.openAiChatService = openAiChatService;
    this.userService = userService;
    this.questAiClient = questAiClient;
    this.aiDocumentService = aiDocumentService;
    this.ragQueryService = ragQueryService;
    this.visualizationAnalyzerAgent = visualizationAnalyzerAgent;
    this.tokenCountEstimator = new JTokkitTokenCountEstimator();
  }

  @Override
  public AIConversationDTO createSelectModeConversation(Principal principal) {
    return createConversationByMode(principal,null, ConversationMode.SELECT);
  }

  @Override
  public AIConversationDTO createAllModeConversation(Principal principal) {
    return createConversationByMode(principal,null, ConversationMode.ALL);
  }

  @Override
  public AIConversationDTO createUploadModeConversation(Principal principal, long documentId){

    AiProvider aiProvider = aiClientProperties.getAiProvider();
    switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
      case QUEST_AI -> uploadDocumentIntoQuestAi(documentId);
      case GEMINI -> throw new UnsupportedOperationException("Gemini transcription not yet implemented");
      case OPEN_AI -> validateAndUploadIntoOpenAi(documentId);
    }

    documentService.removeStagingTagFromDocument(documentId);
    return createConversationByMode(principal, documentId, ConversationMode.UPLOAD);
  }

  @Override
  public AIConversationDTO createAgentModeConversation(Principal principal) {
    return createConversationByMode(principal,null, ConversationMode.AGENT);
  }

  private AIConversationDTO createConversationByMode(Principal principal, Long documentId, ConversationMode conversationMode){
    AIUser user = userService.getUserByPrincipal(principal);
    LocalDateTime now = LocalDateTime.now();

    Document document = (documentId != null)
            ? documentService.getDocumentById(documentId)
            : null;

    AIConversation conversation = AIConversation.builder()
            .name("Conversation #" + LocalDateTime.now())
            .user(user)
            .startedAt(now)
            .lastSeenAt(now)
            .modifiedAt(now)
            .document(document)
            .conversationMode(conversationMode)
            .build();

    return mapToDto(saveConversation(conversation));
  }

  private void uploadDocumentIntoQuestAi(Long documentId) {
      aiDocumentService.uploadDocumentIntoQuestAi(documentId);
    }

  private String validateAndUploadIntoOpenAi(Long documentId) {
    String reference = documentService.getDocumentReferenceById(documentId);
    Document document = documentService.getDocumentById(documentId);

    if (reference != null && openAiChatService.validateAndRepairFileId(aiClientProperties.getOpenai().getVectorStoreId(), reference, document.getName())) {
      return reference;
    }

    VectorStoreFileDTO vectorStoreFileDTO = openAiChatService.uploadFileToVectorStore(aiClientProperties.getOpenai().getVectorStoreId(), document.getName(), document.getData());
    return documentService.updateDocumentReference(document,vectorStoreFileDTO.getId());
  }

  @Override
  public AIConversationDTO editName(Principal principal, long conversationId, String newName){
    AIConversation savedConversation = verifyConversationOwnership(principal, conversationId);
    savedConversation.setName(newName);
    savedConversation.setModifiedAt(LocalDateTime.now());
    savedConversation.setLastSeenAt(LocalDateTime.now());
    return mapToDto(saveConversation(savedConversation));
  }

  @Transactional
  @Override
  public void deleteConversationById(Principal principal, long conversationId){
    AIConversation conversation = verifyConversationOwnership(principal, conversationId);
    conversationRepository.delete(conversation);
  }

  @Transactional
  @Override
  public void updateTimeStamps(Long id, LocalDateTime modifiedAtTimestamp, LocalDateTime lastSeenAtTimestamp){
  conversationRepository.updateTimestamps(id, modifiedAtTimestamp, lastSeenAtTimestamp);
}


  //sorted by last seen date // here we delete all the invalid conversations
  @Transactional
  @Override
  public List<AIConversationNamesDto> getSortedRagConversations(Principal principal) {
    AIUser user = userService.getUserByPrincipal(principal);
    List<ConversationMode> conversationModes = List.of(ConversationMode.UPLOAD, ConversationMode.SELECT, ConversationMode.ALL);
    return conversationRepository.findByUserAndModesOrderByLastSeenAtDesc(user,conversationModes).stream().map(conversationNamesMapper).collect(Collectors.toList());
  }
  @Transactional
  @Override
  public List<AIConversationNamesDto> getSortedAgentConversations(Principal principal) {
    AIUser user = userService.getUserByPrincipal(principal);
    List<ConversationMode> conversationModes = List.of(ConversationMode.AGENT);
    return conversationRepository.findByUserAndModesOrderByLastSeenAtDesc(user,conversationModes).stream().map(conversationNamesMapper).collect(Collectors.toList());
  }

  // handling all exception are important
  //this methode must accept null in documentIds
  @Override
  public Flux<String> sendMessage(Principal principal, List<Long> documentIds, AIMessageDTO messageDTO){

    // Load the conversation **once** with messages
    AIConversation conversation = conversationRepository
            .findByIdWithLazyChildrenLoaded(messageDTO.getConversationId())
            .orElseThrow(() -> new ConversationNotFoundException(
                    "Conversation with id: " + messageDTO.getConversationId() + " not found"));

    AIMessage userMessage = aiMessageService.createMessageWithAttachedFileNames(messageDTO.getContent(),MessageSender.USER,conversation,messageDTO.getAttachedFiles() );
    addMessageToConversation(userMessage, conversation);
    StringBuilder fullResponse = new StringBuilder();
// not a stream response : mono
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    Flux<String> aiResponse = switch (aiProvider){
      case QUEST_AI -> sendMessageToQuestAi(documentIds, messageDTO);
      case GEMINI -> null;
      case OPEN_AI -> sendMessageToOpenAi(documentIds, messageDTO);
    };

    assert aiResponse != null;
    return aiResponse
            .doOnNext(fullResponse::append)
            .doFinally(signalType -> {
              if (signalType == SignalType.ON_COMPLETE) {
                persistBotResponse(messageDTO.getConversationId(), fullResponse.toString());
              }
            })
            .onErrorResume(error -> {
              log.error("AI streaming failed", error);

              saveBotMessage(
                      messageDTO.getConversationId(),
                      "Try Again Later"
              );

              return Flux.just("Try Again Later");
            });


  }

  private void persistBotResponse(Long conversationId, String response) {
    if (looksLikeFormattedContent(response)) {
      saveBotMessageAsync(conversationId, response);
    } else {
      saveBotMessage(conversationId, response);
    }
  }

  private static boolean looksLikeFormattedContent(String response) {
    if (response == null) {
      return false;
    }
    String trimmed = response.trim();
    return trimmed.startsWith("{")
            && trimmed.contains("\"sections\"")
            && trimmed.contains("[");
  }

//  @Override
//  public List<AIMessage> getUnSummarizedMessages(AIConversation conversation) {
//    // If summary is null or empty, return all messages
//    if (conversation.getSummary() == null || conversation.getSummary().isEmpty()) {
//      return conversation.getMessages();
//    } else {
//      // Only return messages after the last summarized timestamp
//      return aiMessageService.getMessagesAfterTime(
//              conversation.getId(),
//              conversation.getLastSummarizedMessageTimeStamp()
//      );
//    }
//  }
  // In getUnSummarizedMessages — fix the lazy path
  @Override
  public List<AIMessage> getUnSummarizedMessages(Long conversationId) {
    AIConversation conversation = getConversationById(conversationId);
    if (conversation.getSummary() == null || conversation.getSummary().isEmpty()) {

      return aiMessageService.getMessagesByConversationId(conversationId);
    } else {
      return aiMessageService.getMessagesAfterTime(
              conversationId,
              conversation.getLastSummarizedMessageTimeStamp()
      );
    }
  }


  @Override
  public int countToken(List<AIMessage> history) {
    return history.stream()
            .mapToInt(msg -> {
              String text = msg.getContent() != null ? msg.getContent() : "";
              return tokenCountEstimator.estimate(text);
            })
            .sum();
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  @Override
  public void saveBotMessageAsync(Long conversationId, String vizMetaJson) {
    log.info("Saving bot message for conversation: {}", conversationId);

    AIConversation conversation = conversationRepository
            .findById(conversationId)
            .orElseThrow();

    AIMessage botMessage = AIMessage.builder()
            .conversation(conversation)
            .formattedContent(vizMetaJson)
            .sender(MessageSender.BOT)
            .timestamp(LocalDateTime.now())
            .build();

    aiMessageService.saveMessage(botMessage);

    LocalDateTime timestamp = LocalDateTime.now();
    updateTimeStamps(conversationId, timestamp, timestamp);

    log.info("Bot message saved successfully for conversation: {}", conversationId);
  }

  @Transactional
  public void saveBotMessage(Long conversationId, String content) {

    AIConversation conversation = conversationRepository
            .findById(conversationId)
            .orElseThrow();

    AIMessage botMessage = new AIMessage();
    botMessage.setContent(content);
    botMessage.setSender(MessageSender.BOT);
    botMessage.setTimestamp(LocalDateTime.now());
    botMessage.setConversation(conversation);

    aiMessageService.saveMessage(botMessage);

    // update conversation metadata ONLY
    LocalDateTime now = LocalDateTime.now();
    conversation.setModifiedAt(now);
    conversation.setLastSeenAt(now);
  }

  private Flux<String> sendMessageToOpenAi(List<Long> documentIds, AIMessageDTO messageDTO) {
    List<String> documentsReferences = getReferencesFromOpenAi(documentIds);
    return getResponseFromOpenAi(documentsReferences,messageDTO.getContent());
  }

  private Flux<String> sendMessageToQuestAi(List<Long> documentIds, AIMessageDTO messageDTO) {
    if (ragQueryService != null) {
      return getResponseFromInternalRag(documentIds, messageDTO.getContent());
    }
    List<String> documentsReferences = getReferencesFromQuestAi(documentIds);
    if (documentsReferences == null || documentsReferences.isEmpty()){
      throw new AiServiceException("Failed to get references from questai");
    }
    return getResponseFromQuestAi(documentsReferences, messageDTO.getContent());
  }

  private Flux<String> getResponseFromInternalRag(List<Long> documentIds, String content) {
    RagAnswerDTO answer = ragQueryService.answerQuestion(content, documentIds);
    String plain = answer.answer() != null ? answer.answer().trim() : "";
    if (answer.sourceDocumentNames() != null && !answer.sourceDocumentNames().isEmpty()) {
      plain = plain
              + "\n\nSources:\n"
              + answer.sourceDocumentNames().stream()
              .filter(Objects::nonNull)
              .map(name -> "- " + name)
              .collect(Collectors.joining("\n"));
    }
    if (plain.isBlank()) {
      plain = "I could not find relevant information in the selected documents.";
    }

    // Same rich FormattedContent JSON path as Deal/Fund agents
    String formatted = visualizationAnalyzerAgent.analyze(
            List.of(new ChunkWithIntent("rag-1", plain, content, false, false)),
            content
    );
    return Flux.just(formatted);
  }

  private List<String> getReferencesFromQuestAi(List<Long> documentIds) {
      return documentService.getDocumentReferencesByIds(documentIds);
     //return aiDocumentService.validateAndUploadIntoQuestAi(documentIds);
  }

  private Flux<String> getResponseFromQuestAi(List<String> documentsReferences, String content) {
      String vectorStoreId = aiClientProperties.getQuestai().getVectorStoreId();
      String response = questAiClient.getAnswersByVectorStoreIdAndDocumentIds(vectorStoreId, documentsReferences, content).block();
      return Flux.fromArray(response.split("(?<=\\.)"))
            .map(String::trim)
            .filter(s -> !s.isEmpty());

  }

  @NotNull
  private List<String> getReferencesFromOpenAi(List<Long> documentIds) {
    List<String> documentsReferences = new ArrayList<>();
    for (Long documentId : documentIds) {
      String reference = validateAndUploadIntoOpenAi(documentId);
      documentsReferences.add(reference);

    }
    return documentsReferences;
  }

  @NotNull
  private Flux<String> getResponseFromOpenAi(List<String> documentsReferences, String content) {
    ResponseDTO response = openAiChatService.askQuestionWithFileIdFiltering(
            documentsReferences,
            aiClientProperties.getOpenai().getVectorStoreId(),
            content
    );

    List<OutputItem> outputs = response.getOutput();

    String text;

    if (outputs.size() > 1) {
      text = outputs.get(1).getContent().get(0).getText();
    } else if (outputs.size() == 1) {
      text = outputs.get(0).getContent().get(0).getText();
    }else {
      text = "Could you please clarify your question?";
    }

    return Flux.fromArray(text.split("(?<=\\.)"))
            .map(String::trim)
            .filter(s -> !s.isEmpty());
  }



  private void addMessageToConversation(AIMessage message, AIConversation conversation){
    conversation.getMessages().add(message);
    LocalDateTime now = LocalDateTime.now();
    conversation.setModifiedAt(now);
    conversation.setLastSeenAt(now);
    saveConversation(conversation);
  }


  @Override
  public AIConversation saveConversation(AIConversation conversation){
      return conversationRepository.saveAndFlush(conversation);
  }

  @Override
  public AIConversationDTO getConversationDTOById(Principal principal, long conversationId){
    AIConversation conversation = verifyConversationOwnership(principal, conversationId);
    conversation.setLastSeenAt(LocalDateTime.now());
    return mapToDto(saveConversation(conversation));
  }

  private AIConversationDTO mapToDto(AIConversation conversation) {
    return conversationMapper.apply(conversation);
  }


  @Override
  public AIConversation verifyConversationOwnership(Principal principal, long conversationId) {
    AIConversation conversation = getConversationById(conversationId);
    AIUser user = userService.getUserByPrincipal(principal);
    if (!conversation.getUser().getId().equals(user.getId())) {
      throw new ConversationNotFoundException(
              "Conversation not found or does not belong to current user"
      );
    }
    return conversation;
  }

  @Override
  public AIConversation getConversationById(long conversationId) {
    return conversationRepository.findById(conversationId)
            .orElseThrow(()-> new ConversationNotFoundException("Conversation Not Found With Id: " + conversationId));
  }

  @Override
  public List<Message> toSpringAiMessage(List<AIMessage> messages) {
    if (messages == null || messages.isEmpty()) {
      return Collections.emptyList();
    }

    return messages.stream()
            .map(this::toSpringAiMessage)
            .collect(Collectors.toList());
  }

  @Transactional
  public void updateSummary(Long id, String summary, LocalDateTime timestamp) {
    AIConversation conversation = conversationRepository.findById(id)
            .orElseThrow();

    conversation.setSummary(summary);
    conversation.setLastSummarizedMessageTimeStamp(timestamp);

    AIConversation conv = conversationRepository.saveAndFlush(conversation);
    log.info("expected timestamp "+timestamp +"\n with expected summary :"+ summary);

    log.info("saved conversation at "+conv.getLastSummarizedMessageTimeStamp() +"\n with summary :"+ conv.getSummary());
  }

  @Override
  public String getSummary(Long conversationId) {
    return getConversationById(conversationId).getSummary();
  }

  private Message toSpringAiMessage(AIMessage message) {
    Map<String, Object> metadata = new HashMap<>();
    metadata.put("timestamp", message.getTimestamp());

    return switch (message.getSender()) {
      case USER -> UserMessage.builder()
              .text(message.getContent())
              .metadata(metadata)
              .build();
      case BOT -> AssistantMessage.builder()
              .content(message.getContent())
              .properties(metadata)
              .build();
    };
  }

}
