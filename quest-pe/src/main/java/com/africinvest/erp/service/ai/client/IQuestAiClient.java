package com.africinvest.erp.service.ai.client;

import com.africinvest.erp.domain.ai.chatbot.conversation.IdReferenceDTO;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import edu.umd.cs.findbugs.annotations.Nullable;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.springframework.core.io.Resource;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Deprecated
public interface IQuestAiClient {

  Mono<String> uploadAndAttachDocument(String vectorStoreId, Resource resource);

  Mono<Boolean> existsInQuestAi(String documentId);


  Mono<String> uploadFileIntoQuestAi(Resource resource);

  Mono<String> deleteDocument(List<Long> documentIds);

  Mono<String> transcribeAudio(MultipartFile audioFile, @Nullable String language) throws IOException;

  Mono<QuestAiResponse> generateTextResponse(QuestAiRequest request);

  <T> Mono<T> generateStructuredResponse(QuestAiRequest request, Class<T> entityClass);

  Mono<QuestAiResponse> processDocument(String documentId, QuestAiRequest request);

  Mono<List<String>> getNonExistingDocumentsBatch(Set<String> documentIds);

  Flux<String> streamAnswersByVectorStoreIdAndDocumentIds(@NotNull String vectorStoreId, @NotNull List<String> documentIds,
      @NotNull String query);

  Mono<String> getAnswersByVectorStoreIdAndDocumentIds(String vectorStoreId, List<String> documentIds, String query);

  Mono<List<IdReferenceDTO>> uploadAndAttachBatch(
      String vectorStoreId,
      MultiValueMap<String, Resource> files
  );

  void cleanUpVectorStore(String vectorStoreId, List<String> documentIds);

  @Deprecated
  Mono<QuestAiResponse> askAssistant(String userJwt, QuestAiRequest request);
}
