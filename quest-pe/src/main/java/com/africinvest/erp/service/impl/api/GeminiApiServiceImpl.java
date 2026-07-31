package com.africinvest.erp.service.impl.api;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.gemini.Content;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.gemini.Part;
import com.africinvest.erp.dto.ai.openAi.file.FileListDTO;
import com.africinvest.erp.dto.ai.openAi.response.ResponseDTO;
import com.africinvest.erp.dto.ai.openAi.vectorStore.*;
import com.africinvest.erp.service.api.IAiChatService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class GeminiApiServiceImpl extends BaseChatService implements IAiChatService<GeminiRequestDto> {

  private final AiClientProperties aiClientProperties;

  protected GeminiApiServiceImpl(RestTemplate restTemplate, AiClientProperties aiClientProperties) {
    super(restTemplate,aiClientProperties);
      this.aiClientProperties = aiClientProperties;
  }


  @Override
  public String sendRequest(GeminiRequestDto requestDto) {
  String apiUrl = aiClientProperties.getGemini().getUrl() + "/" + aiClientProperties.getGemini().getModel() + ":generateContent?key=" + aiClientProperties.getGemini().getApiKey();
  HttpHeaders headers = new HttpHeaders();
  headers.setContentType(MediaType.APPLICATION_JSON);

  HttpEntity<GeminiRequestDto> requestEntity = new HttpEntity<>(requestDto, headers);
  Map<String, Object> response = sendWithRetries(apiUrl, HttpMethod.POST,requestEntity, Map.class);

  try {
    List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
    List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
    return (String) parts.get(0).get("text");
  } catch (Exception e) {
    throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage(), e);
  }

  }

  @Override
  public GeminiRequestDto buildRequest(String systemPrompt, String userPrompt) {
    List<Part> parts = new ArrayList<>();
    if (systemPrompt != null && !systemPrompt.isEmpty()) parts.add(new Part(systemPrompt));
    if (userPrompt != null && !userPrompt.isEmpty()) parts.add(new Part(userPrompt));
    return new GeminiRequestDto(List.of(new Content(parts)));
  }

  @Override
  public String uploadAnalyseAndDeleteFile(byte[] fileData, String fileName, String systemPrompt, String userPrompt) {
    return "";
  }

  @Override
  public String uploadFile(byte[] fileData, String fileName) {
    return "";
  }


  @Override
  public DeletionResponseDTO deleteFile(String fileId) {
    return null;
  }

  @Override
  public String transcribeAudio(MultipartFile audio, String language) {
    return "";
  }

  @Override
  public VectorStoreDTO createVectorStore(String name, String description) {
    return null;
  }

  @Override
  public DeletionResponseDTO deleteVectorStore(String vectorStoreId) {
    return null;
  }

  @Override
  public VectorStoreFileDTO uploadFileToVectorStore(String vectorStoreId, String fileName, byte[] fileData) {
    return null;
  }

  @Override
  public DeletionResponseDTO deleteVectorStoreFile(String vectorStoreId, String fileId) {
    return null;
  }

  @Override
  public void deleteAllFilesInVectorStore(String vectorStoreId) {

  }

  @Override
  public VectorStoreFilesListResponseDTO listVectorStoreFiles(String vectorStoreId) {
    return null;
  }

  @Override
  public VectorStoreListResponseDTO listAllVectorStores(Integer limit, String order, String after, String before) {
    return null;
  }

  @Override
  public void deleteAllVectorStores() {

  }

  @Override
  public VectorStoreSearchPageDTO searchVectorStore(String vectorStoreId, String query, Map<String, Object> filters, Integer maxResults, Boolean rewriteQuery) {
    return null;
  }

  @Override
  public ResponseDTO askQuestionWithFileIdFiltering(List<String> fileIds, String vectorStoreId, String query) {
    return null;
  }

  @Override
  public boolean validateAndRepairFileId(String fileId, String vectorStoreId, String fileName) {
    return false;
  }

  @Override
  public boolean existsInAiProviderStorage(String fileId) {
    return false;
  }

  @Override
  public boolean existsInVectorStore(String vectorStoreId, String fileId) {
    return false;
  }

  @Override
  public FileListDTO listFiles() {
    return null;
  }

  @Override
  public void deleteAllFilesFromStorage() {

  }

  @Override
  public String analyzeFileByFileId(String fileId, String fileName, String systemPrompt, String userPrompt) {
    return "";
  }

}
