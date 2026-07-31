package com.africinvest.erp.service.api;

import com.africinvest.erp.dto.ai.openAi.file.FileListDTO;
import com.africinvest.erp.dto.ai.openAi.response.ResponseDTO;
import com.africinvest.erp.dto.ai.openAi.vectorStore.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Interface for a generic AI chat service that handles sending requests
 * and building request objects for an AI model.
 *
 * @param <T> The type of the Data Transfer Object (DTO) used for the AI request.
 */
public interface IAiChatService<T> {
  /**
   * Sends a request to the underlying AI model and returns the response
   * as a String.
   *
   * @param requestDto The Data Transfer Object (DTO) containing all the
   * necessary information for the AI request (e.g., prompts,
   * model configuration).
   * @return The AI model's response as a String.
   */
  String sendRequest(T requestDto);

  /**
   * Constructs a request Data Transfer Object (DTO) from a system prompt
   * and a user prompt.
   * <p>
   * This is a utility method to easily create the request object
   * that can be passed to the {@link #sendRequest(T)} method.
   *
   * @param systemPrompt The prompt that defines the AI model's persona or instructions.
   * @param userPrompt The user's specific query or message.
   * @return A fully constructed request DTO of type T.
   */
  T buildRequest(String systemPrompt, String userPrompt);

  /**
   * Analyzes a document or image file using a configured AI model.
   *
   * @param fileData     the content of the file as a byte array
   * @param fileName     the name of the file, used to determine its type
   * @param reference    the user query or task to perform on the file
   * @param systemPrompt context or instructions for the AI model
   * @param userPrompt   the user query or task to perform on the file
   * @return the AI model's response as text
   * @throws RuntimeException if the analysis fails for any reason
   */
  String uploadAnalyseAndDeleteFile(byte[] fileData, String fileName, String systemPrompt, String userPrompt);

  String uploadFile(byte[] fileData, String fileName);

  DeletionResponseDTO deleteFile(String fileId);

  String transcribeAudio(MultipartFile audio, String language);

  // this part is for RETRIAVAL AUGMENTED GENERATION

  VectorStoreDTO createVectorStore(String name, String description);

  DeletionResponseDTO deleteVectorStore(String vectorStoreId);



  VectorStoreFileDTO uploadFileToVectorStore(String vectorStoreId, String fileName, byte[] fileData);

  DeletionResponseDTO deleteVectorStoreFile(String vectorStoreId, String fileId);

  void deleteAllFilesInVectorStore(String vectorStoreId);

  VectorStoreFilesListResponseDTO listVectorStoreFiles(String vectorStoreId);

  VectorStoreListResponseDTO listAllVectorStores(Integer limit, String order, String after, String before);

  void deleteAllVectorStores();

  VectorStoreSearchPageDTO searchVectorStore(String vectorStoreId, String query,
                                             Map<String, Object> filters,
                                             Integer maxResults, Boolean rewriteQuery);


  ResponseDTO askQuestionWithFileIdFiltering(List<String> fileIds, String vectorStoreId, String query);

  boolean validateAndRepairFileId(String vectorStoreId, String fileId, String fileName);

  boolean existsInAiProviderStorage(String fileId);

  boolean existsInVectorStore(String vectorStoreId, String fileId);

  FileListDTO listFiles();

  void deleteAllFilesFromStorage();

  String analyzeFileByFileId(String fileId, String fileName, String systemPrompt, String userPrompt);
}
