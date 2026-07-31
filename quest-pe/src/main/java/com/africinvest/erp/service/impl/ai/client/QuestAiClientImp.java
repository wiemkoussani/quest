package com.africinvest.erp.service.impl.ai.client;

import com.africinvest.erp.domain.ai.chatbot.conversation.IdReferenceDTO;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import com.africinvest.erp.exception.custom.AiDocumentProcessingException;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.exception.utility.ApiError;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import edu.umd.cs.findbugs.annotations.Nullable;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class QuestAiClientImp implements IQuestAiClient {

  private static final String CHAT_URL = "/api/v1/chat";
  private final WebClient webClient;

  public QuestAiClientImp(@Qualifier("aiWebClient") WebClient webClient) {
    this.webClient = webClient;
  }

  @Override
  public Mono<String> uploadAndAttachDocument(String vectorStoreId, Resource resource) {
    MultipartBodyBuilder builder = new MultipartBodyBuilder();

    // The parameter name should match your controller's @RequestParam
    builder.part("file", resource)
        .contentType(MediaType.APPLICATION_OCTET_STREAM);

    return webClient
        .post()
        .uri("/api/v1/document/{vectorStoreId}", vectorStoreId)
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(builder.build()))
        .exchangeToMono(response -> {
          HttpStatus status = HttpStatus.valueOf(response.statusCode().value());

          if (status.is2xxSuccessful()) {
            return response.bodyToMono(String.class);
          }

          return response.bodyToMono(ApiError.class)
              .flatMap(apiError -> {
                if (status == HttpStatus.NOT_FOUND || status == HttpStatus.BAD_REQUEST) {
                  return Mono.error(new AiDocumentProcessingException(apiError.getMessage() + " With Errors : " + apiError.getErrors()));
                }
                return Mono.error(new AiServiceException(apiError.getMessage() + " With Errors : " + apiError.getErrors()));
              });
        });
  }

  @Override
  public Mono<Boolean> existsInQuestAi(String documentId) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/app-documents/exists")
            .queryParam("id", documentId)
            .build())
        .retrieve()
        .bodyToMono(Boolean.class)
        .doOnError(error ->
            log.error("Error checking document existence: " + error.getMessage()));
  }

  @Override
  public Mono<String> uploadFileIntoQuestAi(Resource resource) {
    MultipartBodyBuilder builder = new MultipartBodyBuilder();
    builder
        .part("file", resource)
        .contentType(MediaType.APPLICATION_OCTET_STREAM);

    return webClient
        .post()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/document/upload")
            .build())
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(builder.build()))
        .retrieve()
        .bodyToMono(String.class)
        .doOnError(e -> System.err.println("Error uploading file: " + e.getMessage()));
  }


  @Override
  public Mono<String> deleteDocument(List<Long> documentIds) {
    return webClient.delete()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/document/delete")
            .queryParam("documentsIds", documentIds.toArray())
            .build())
        .retrieve()
        .bodyToMono(String.class);
  }


  @Override
  public Mono<String> transcribeAudio(MultipartFile audioFile, @Nullable String language) throws IOException {
    MultipartBodyBuilder builder = new MultipartBodyBuilder();

    // Convert MultipartFile to ByteArrayResource
    builder.part("audio", new ByteArrayResource(audioFile.getBytes()) {
      @Override
      public String getFilename() {
        return audioFile.getOriginalFilename();
      }
    });

    if (language != null && !language.isBlank()) {
      builder.part("language", language);
    }

    return webClient
        .post()
        .uri("/api/v1/transcriptions")
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(builder.build()))
        .retrieve()
        .bodyToMono(String.class);
  }

  @Override
  public Mono<QuestAiResponse> generateTextResponse(QuestAiRequest request) {
    return webClient.post()
        .uri(CHAT_URL + "/text")
        .bodyValue(request)
        .retrieve()
        .bodyToMono(QuestAiResponse.class)
        .onErrorMap(e -> new RuntimeException("Failed to call QuestAI", e));

  }

  @Override
  public <T> Mono<T> generateStructuredResponse(QuestAiRequest request, Class<T> entityClass) {
    return webClient.post()
        .uri(CHAT_URL + "/structured")
        .bodyValue(request)
        .retrieve()
        .bodyToMono(entityClass)
        .onErrorMap(e -> new AiServiceException(
            "Error while calling QuestAI.. ", e));
  }

  @Override
  public Mono<QuestAiResponse> processDocument(String documentReference, QuestAiRequest request) {
    return webClient.post()
        .uri("/api/v1/document/processs/{documentId}", documentReference)
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .retrieve()
        .bodyToMono(QuestAiResponse.class)
        .doOnError(error -> log.error("Error calling processDocument: {}", error.getMessage(), error));
  }

  @Override
  public Mono<List<String>> getNonExistingDocumentsBatch(Set<String> documentIds) {
    if (documentIds == null || documentIds.isEmpty()) {
      return Mono.just(Collections.emptyList());
    }

    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/app-documents/non-existing-batch") // matches your controller
            .queryParam("documentIds", documentIds.toArray())
            .build())
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<List<String>>() {
        })
        .onErrorMap(error -> new AiServiceException("Failed to fetch non-existing documents", error));
  }

  @Override
  public Flux<String> streamAnswersByVectorStoreIdAndDocumentIds(@NotNull String vectorStoreId, @NotNull List<String> documentIds,
      @NotNull String query) {
    if (documentIds.isEmpty() || vectorStoreId == null || query.isBlank()) {
      return Flux.empty();
    }

    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/rag/stream")
            .queryParam("vectorStoreId", vectorStoreId)
            .queryParam("documentIds", documentIds.toArray())
            .queryParam("query", query)
            .build())
        .accept(MediaType.TEXT_EVENT_STREAM)
        .retrieve()
        .bodyToFlux(String.class)
        .doOnError(e -> log.error("Error streaming answers from QUEST AI ", e));

  }

  @Override
  public Mono<String> getAnswersByVectorStoreIdAndDocumentIds(String vectorStoreId, List<String> documentIds, String query) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/rag")
            .queryParam("vectorStoreId", vectorStoreId)
            .queryParam("query", query)
            // append multiple documentIds
            .queryParam("documentIds", String.join(",", documentIds))
            .build())
        .accept(MediaType.TEXT_PLAIN) // or MediaType.TEXT_PLAIN
        .retrieve()
        .bodyToMono(String.class)
        .doOnError(e -> log.error("Error fetching answers", e));
  }

  @Override
  public Mono<List<IdReferenceDTO>> uploadAndAttachBatch(
      String vectorStoreId,
      MultiValueMap<String, Resource> files
  ) {
    return webClient.post()
        .uri("/api/v1/document/batch/{vectorStoreId}", vectorStoreId)
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(BodyInserters.fromMultipartData(files))
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<List<IdReferenceDTO>>() {
        })
        .doOnError(e -> log.error("Error fetching answers", e));

  }

  @Override
  public void cleanUpVectorStore(String vectorStoreId, List<String> documentIds) {

    if (documentIds == null || documentIds.isEmpty()) {
      return;
    }

    webClient.delete()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/document")
            .queryParam("documentIds", documentIds)
            .queryParam("vectorStoreId", vectorStoreId)
            .build())
        .retrieve()
        .bodyToMono(Void.class)
        .block();


  }

  @Override
  public Mono<QuestAiResponse> askAssistant(String userJwt, QuestAiRequest request) {

    return webClient.post()
        .uri(CHAT_URL + "/quest-assistant")
        .header("X-USER-JWT", userJwt)
        .bodyValue(request)
        .retrieve()
        .bodyToMono(QuestAiResponse.class)
        .onErrorMap(e -> new AiServiceException("Failed to call QuestAI", e));
  }

}
