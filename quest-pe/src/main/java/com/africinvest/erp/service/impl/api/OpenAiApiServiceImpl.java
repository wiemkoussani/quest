package com.africinvest.erp.service.impl.api;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.openAi.*;
import com.africinvest.erp.dto.ai.openAi.file.FileDTO;
import com.africinvest.erp.dto.ai.openAi.file.FileListDTO;
import com.africinvest.erp.dto.ai.openAi.response.OutputItem;
import com.africinvest.erp.dto.ai.openAi.response.ResponseDTO;
import com.africinvest.erp.dto.ai.openAi.vectorStore.*;
import com.africinvest.erp.exception.custom.*;
import com.africinvest.erp.service.api.IAiChatService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class OpenAiApiServiceImpl extends BaseChatService implements IAiChatService<OpenAiTextRequestDto> {

  private final AiClientProperties aiClientProperties;

  public OpenAiApiServiceImpl(RestTemplate restTemplate, AiClientProperties aiClientProperties) {
    super(restTemplate, aiClientProperties);
    this.aiClientProperties = aiClientProperties;
  }

  /**
   * Sends a text-based request to the OpenAI API and returns the model's response as a string.
   *
   * @param requestDto the DTO containing the model and messages to send
   * @return the textual content of the first choice returned by the model
   * @throws RuntimeException if no choices are returned, message content is empty, or parsing fails
   */
  @Override
  public String sendRequest(OpenAiTextRequestDto requestDto) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<OpenAiTextRequestDto> requestEntity = new HttpEntity<>(requestDto, headers);

    OpenAiResponseDto response = sendWithRetries(aiClientProperties.getOpenai().getChatEndpoint(),HttpMethod.POST, requestEntity, OpenAiResponseDto.class,1);

    return Optional.ofNullable(response.getChoices())
            .filter(c -> !c.isEmpty())
            .map(c -> c.get(0))
            .map(ChoiceDto::getMessage)
            .map(ResponseMessageDto::getContent)
            .filter(content -> !content.isEmpty())
            .orElseThrow(() -> new AiBadResponseException("Invalid or empty OpenAI response"));

  }

  /**
   * Builds a text request DTO for the OpenAI API using system and user prompts.
   *
   * @param systemPrompt the system-level instruction for the model
   * @param userPrompt the user-level query or instruction
   * @return an {@link OpenAiTextRequestDto} ready to send to the API
   */
  @Override
  public OpenAiTextRequestDto buildRequest(String systemPrompt, String userPrompt) {
    List<MessageDto> messages = new ArrayList<>();
    messages.add(MessageDto.createMessageDtoForText("system", systemPrompt));
    messages.add(MessageDto.createMessageDtoForText("user", userPrompt));
    return new OpenAiTextRequestDto(aiClientProperties.getOpenai().getTextModel(), messages);
  }

  /**
   * Analyzes a document by determining its type, uploading it to the appropriate endpoint,
   * performing AI-based analysis, and cleaning up afterward.
   *
   * <p>For image files (e.g., PNG, JPEG, WEBP, GIF), the method uploads the file for vision analysis.
   * For textual files (e.g., PDF, TXT, CSV), it ensures the content is in PDF format before uploading
   * and analyzing it as a standard document.</p>
   *
   * @param fileData     the binary content of the file to analyze
   * @param fileName     the original file name, used to determine the extension and upload name
   * @param reference    the user-provided instruction or query
   * @param systemPrompt the system-level AI instruction or context
   * @param userPrompt   the user-provided instruction or query
   * @return the AI-generated analysis result as a string
   * @throws RuntimeException if the upload, conversion, or analysis process fails
   */
  @Override
  public String uploadAnalyseAndDeleteFile(byte[] fileData, String fileName, String systemPrompt, String userPrompt) {

    String extension = getFileExtension(fileName).toLowerCase();

    if (isImage(extension)) {
      return uploadAndAnalyseFile(fileData, fileName, "vision", systemPrompt, userPrompt, "image");
    }
    else if (isTextual(extension)) {
      byte[] pdfData = preparePdf(fileData, extension);
      String finalFileName = ensurePdfExtension(fileName, extension);

      return uploadAndAnalyseFile(pdfData, finalFileName, "user_data", systemPrompt, userPrompt, "file");
    } else {
      throw new UnsupportedFileTypeException("Unsupported file type: " + extension);
    }
  }

  private String uploadAndAnalyseFile(byte[] fileData, String fileName, String purpose, String systemPrompt, String userPrompt, String type) {
    String fileId = uploadFileByPurpose(fileData, fileName, purpose).getId();
    try {
      return analyzeFileByType(fileId, systemPrompt, userPrompt, type);
    } finally {
      deleteFile(fileId);
    }
  }
// this methode upload file to openai depending on the file extension we identify the purpose of upload
  @Override
  public String uploadFile(byte[] fileData, String fileName) {
    String extension = getFileExtension(fileName).toLowerCase();

    if (isImage(extension)) {
      return uploadFileByPurpose(fileData, fileName,"vision").getId();
    }
    else if (isTextual(extension)) {
      byte[] pdfData = preparePdf(fileData, extension);
      String finalFileName = ensurePdfExtension(fileName, extension);

      return uploadFileByPurpose(pdfData, finalFileName,"user_data").getId();
    } else {
      throw new UnsupportedFileTypeException("Unsupported file type: " + extension);
    }
  }

  private String ensurePdfExtension(String fileName, String extension) {
    return "pdf".equals(extension) ? fileName : fileName.replaceAll("\\.[^.]+$", "") + ".pdf";

  }

  private byte[] preparePdf(byte[] fileData, String extension) {
    if ("pdf".equals(extension)) {
      return fileData;
    }
    String textContent = new String(fileData, StandardCharsets.UTF_8);
    return convertTextToPdf(textContent);
  }



  // this methode analyse the file denpending on its type : file or image by file id
  @Override
  public String analyzeFileByFileId(String fileId, String fileName, String systemPrompt, String userPrompt) {
    String extension = getFileExtension(fileName).toLowerCase();

    if (isImage(extension)) {
      return analyzeFileByType(fileId, systemPrompt, userPrompt,"image");
    }
    else if (isTextual(extension)) {
      return analyzeFileByType(fileId, systemPrompt, userPrompt,"file");
    } else {
      throw new UnsupportedFileTypeException("Unsupported file type: " + extension);
    }
  }
  /**
   * Extracts the file extension from a given file name.
   *
   * @param fileName the name of the file
   * @return the file extension without the dot, or an empty string if no extension is found
   */
  private String getFileExtension(String fileName) {
    int dotIndex = fileName.lastIndexOf('.');
    return (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1);
  }

  /**
   * Checks if the given file extension corresponds to a supported image format.
   *
   * @param ext the file extension (without the dot)
   * @return true if the extension is one of the supported image formats; false otherwise
   */
  private boolean isImage(String ext) {
    return List.of("png", "jpg", "jpeg", "webp", "gif").contains(ext);
  }

  /**
   * Checks if the given file extension corresponds to a supported textual format.
   *
   * @param ext the file extension (without the dot)
   * @return true if the extension is one of the supported textual formats; false otherwise
   */
  private boolean isTextual(String ext) {
    return List.of("pdf", "csv", "txt").contains(ext);
  }

  /**
   * Converts a plain text string into a PDF document.
   * <p>
   * Each line in the text is rendered on a new line in the PDF using Helvetica font, size 12,
   * starting from the top of an A4 page and moving downwards. The resulting PDF is returned as a byte array.
   * </p>
   *
   * @param textContent the plain text content to convert into a PDF
   * @return a byte array representing the generated PDF file
   * @throws Exception if an error occurs while creating or writing the PDF
   */
  private byte[] convertTextToPdf(String textContent){

    try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      PDPage page = new PDPage(PDRectangle.A4);
      doc.addPage(page);

      try (PDPageContentStream contentStream = new PDPageContentStream(doc, page)) {
        contentStream.setFont(PDType1Font.HELVETICA, 12);
        String[] lines = textContent.split("\n");
        float y = page.getMediaBox().getHeight() - 50;
        for (String line : lines) {
          contentStream.beginText();
          contentStream.newLineAtOffset(50, y);
          contentStream.showText(line);
          contentStream.endText();
          y -= 15;
        }
      }

      doc.save(out);
      return out.toByteArray();
    }catch (Exception e) {
      throw new FileConversionException("Failed to convert text to PDF: " + e.getMessage(), e);
    }
  }

  /**
   * Uploads a file to the OpenAI API using the specified purpose.
   * <p>
   * The file is sent as a multipart/form-data request to the /v1/files endpoint.
   * The purpose determines how the file will be used by the API (e.g., "vision" for images, "user_data" for documents).
   * </p>
   *
   * @param fileData the raw bytes of the file to upload
   * @param fileName the original name of the file; used for the uploaded file's name
   * @param purpose  the purpose of the file upload (e.g., "vision", "user_data")
   * @return the uploaded file dto as returned by the OpenAI API
   */
  private FileDTO uploadFileByPurpose(byte[] fileData, String fileName, String purpose) {

    final String finalFileName = fileName;
    ByteArrayResource resource = new ByteArrayResource(fileData) {
      @Override
      public String getFilename() {
        return finalFileName;
      }
    };

    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", resource);
    body.add("purpose", purpose);

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    return sendWithRetries(aiClientProperties.getOpenai().getFileEndpoint(), HttpMethod.POST, requestEntity, FileDTO.class, 1);

  }

  /**
   * Sends a file (image or document) to the model for analysis and returns the model's response.
   *
   * @param fileId the ID of the uploaded file
   * @param systemPrompt the system-level instruction for the model
   * @param userPrompt the user-level query or instruction
   * @param type either "file" for documents or "image" for images
   * @return the textual output from the model
   * @throws RuntimeException if the model response is empty or the analysis fails
   */
  public String analyzeFileByType(String fileId, String systemPrompt, String userPrompt, String type) {
    try {
      System.out.println("Step 2: Requesting analysis from model: " + aiClientProperties.getOpenai().getTextModel());
      MessageDto systemMessage = MessageDto.createMessageDtoForFile("system", systemPrompt);
      ContentPartDto filePart;
      ContentPartDto textPart = ContentPartDto.createTextForFile(userPrompt);
      if(type.equals("file")){
        filePart = ContentPartDto.createFileForFile(fileId);
      }else{
        filePart = ContentPartDto.createImageForFile(fileId);
      }

      List<ContentPartDto> content = List.of(textPart, filePart);
      MessageDto userMessage = new MessageDto("user", content);

      List<MessageDto> messages = List.of(systemMessage, userMessage);

      OpenAiFileRequestDto requestDto = new OpenAiFileRequestDto(aiClientProperties.getOpenai().getTextModel(), messages);

      HttpHeaders headers = new HttpHeaders();
      headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
      headers.setContentType(MediaType.APPLICATION_JSON);
      HttpEntity<OpenAiFileRequestDto> requestEntity = new HttpEntity<>(requestDto, headers);

      ResponseDTO response = sendWithRetries(aiClientProperties.getOpenai().getResponseEndpoint() ,HttpMethod.POST, requestEntity, ResponseDTO.class,3);
      List<OutputItem> outputs = response.getOutput();

      String text="";

      if (outputs.size() > 1) {
        text = outputs.get(1).getContent().get(0).getText();
      } else if (outputs.size() == 1) {
        text = outputs.get(0).getContent().get(0).getText();
      }else {
          log.info(outputs.size() + " outputs found", outputs.toString());
      }
      return text;
    }catch (Exception e) {
      deleteFile(fileId);
      throw new RuntimeException("File analysis failed: " + e.getMessage(), e);
    }

  }

  /**
   * Deletes a previously uploaded file from the OpenAI file storage.
   *
   * @param fileId the ID of the file to delete
   * Logs success or failure messages. Errors during deletion are caught and logged but not rethrown.
   */
  @Override
  public DeletionResponseDTO deleteFile(String fileId) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());

    HttpEntity<?> requestEntity = new HttpEntity<>(headers);
    String deleteUrl = aiClientProperties.getOpenai().getFileEndpoint() + "/" + fileId;

      return sendWithRetries(
          deleteUrl,
          HttpMethod.DELETE,
          requestEntity,
          DeletionResponseDTO.class,
          1);

  }

  @Override
  public String transcribeAudio(MultipartFile audio, String language) {

    // Prepare headers
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());

    // Prepare body
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    try {
      byte[] audioBytes = audio.getBytes();
      body.add("file", new ByteArrayResource(audioBytes) {
        @Override
        public String getFilename() {
          return audio.getOriginalFilename() != null ? audio.getOriginalFilename() : "audio.webm";
        }
      });
    }catch (IOException e){
      throw new AudioTranscriptionException("Transcription failed", e);
    }


    body.add("model", aiClientProperties.getOpenai().getTranscriptModel());
    if (language != null && !language.isEmpty()) {
      body.add("language", language);
    }
    body.add("response_format", "text");

    HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

      return sendWithRetries(aiClientProperties.getOpenai().getTranscriptEndpoint(), HttpMethod.POST, requestEntity, String.class, 1);
  }

  // this part is for RETRIAVAL AUGMENTED GENERATION

  @Override
  public VectorStoreDTO createVectorStore(String name, String description) {

    Map<String, Object> body = new HashMap<>();
    body.put("name", name);
    body.put("description", description);
    body.put("metadata", Map.of("created_by", "Quest", "type", "knowledge_base"));

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
    return sendWithRetries(aiClientProperties.getOpenai().getVectorStoreEndpoint(), HttpMethod.POST, request, VectorStoreDTO.class, 3);
  }

  @Override
  public DeletionResponseDTO deleteVectorStore(String vectorStoreId){

    String deleteUrl = aiClientProperties.getOpenai().getVectorStoreEndpoint() + "/" +vectorStoreId;

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<String> request = new HttpEntity<>(headers);
    return sendWithRetries(deleteUrl, HttpMethod.DELETE, request, DeletionResponseDTO.class);
  }

  @Override
  public VectorStoreFileDTO uploadFileToVectorStore(String vectorStoreId, String fileName, byte[] fileData) {
    // the vetor store must exist in order to continue
    String fileId = uploadFileByPurpose(fileData,fileName, "user_data").getId();
    try{
   return attachFileToVectorStore(vectorStoreId,fileId,fileName);}
    catch (Exception e){
      deleteFile(fileId);
      throw new RuntimeException("File attachement to vector store failed: " + e.getMessage(), e);
    }
  }

  private VectorStoreFileDTO attachFileToVectorStore(String vectorStoreId, String fileId, String fileName) {
    String uploadFileUrl = aiClientProperties.getOpenai().getVectorStoreEndpoint()+ "/" + vectorStoreId + "/files";

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("file_id", fileId);
    body.put("attributes", Map.of("file_id", fileId, "file_name", fileName));
    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
    return sendWithRetries(uploadFileUrl, HttpMethod.POST, request, VectorStoreFileDTO.class, 3);

  }



  /**
   * Deletes a file from a vector store in OpenAI.
   *
   * @param vectorStoreId the vector store ID
   * @param fileId        the file ID to delete
   * @return the deletion status as a string
   */
  @Override
  public DeletionResponseDTO deleteVectorStoreFile(String vectorStoreId, String fileId) {

    String deleteVectorUrl = aiClientProperties.getOpenai().getVectorStoreEndpoint() + "/"+vectorStoreId + "/files/" + fileId;

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
    return sendWithRetries(deleteVectorUrl, HttpMethod.DELETE, requestEntity, DeletionResponseDTO.class, 1);
  }
  /**
   * Delete all files in a vector store.
   *
   * @param vectorStoreId the vector store ID
   */
  @Override
  public void deleteAllFilesInVectorStore(String vectorStoreId) {
    VectorStoreFilesListResponseDTO files = listVectorStoreFiles(vectorStoreId);

    for (VectorStoreFileDTO file : files.getData()) {
      deleteVectorStoreFile(vectorStoreId, file.getId());
        log.info("Deleted file: {}", file.getId());
    }
  }

  /**
   * List all files in a vector store.
   */
  @Override
  public VectorStoreFilesListResponseDTO listVectorStoreFiles(String vectorStoreId) {
    String vectorsUrl = aiClientProperties.getOpenai().getVectorStoreEndpoint() + "/"+ vectorStoreId + "/files";
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());

    HttpEntity<Void> request = new HttpEntity<>(headers);

    return sendWithRetries(
            vectorsUrl,
            HttpMethod.GET,
            request,
            VectorStoreFilesListResponseDTO.class,
            3
    );
  }

  /**
   * Lists all vector stores in OpenAI.
   *
   * @param limit   optional number of results (1–100)
   * @param order   optional sort order ("asc" or "desc")
   * @param after   optional pagination cursor for next page
   * @param before  optional pagination cursor for previous page
   * @return a list of vector stores
   */
  @Override
  public VectorStoreListResponseDTO listAllVectorStores(Integer limit, String order, String after, String before) {
    StringBuilder listUrl = new StringBuilder(aiClientProperties.getOpenai().getVectorStoreEndpoint() + "?");

    if (limit != null) listUrl.append("limit=").append(limit).append("&");
    if (order != null) listUrl.append("order=").append(order).append("&");
    if (after != null) listUrl.append("after=").append(after).append("&");
    if (before != null) listUrl.append("before=").append(before).append("&");

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());

    HttpEntity<Void> request = new HttpEntity<>(headers);

    return sendWithRetries(listUrl.toString(), HttpMethod.GET, request, VectorStoreListResponseDTO.class, 3);
  }
  /**
   * Deletes all vector stores in OpenAI.
   */
  @Override
  public void deleteAllVectorStores() {
    VectorStoreListResponseDTO stores = listAllVectorStores(100, "desc", null, null);

    for (VectorStoreDTO store : stores.getData()) {
      deleteVectorStore(store.getId());
      System.out.println("Deleted vector store: " + store.getId());
    }
  }
  /**
   * Searches a vector store for relevant chunks based on a query and optional filters.
   *
   * @param vectorStoreId  the vector store ID
   * @param query          the search query
   * @param filters        optional file attribute filters
   * @param maxResults     optional max number of results (default 10)
   * @param rewriteQuery   optional flag for query rewriting
   * @return the search results
   */
  @Override
  public VectorStoreSearchPageDTO searchVectorStore(String vectorStoreId, String query,
                                                    Map<String, Object> filters,
                                                    Integer maxResults, Boolean rewriteQuery) {

    String searchUrl = aiClientProperties.getOpenai().getVectorStoreEndpoint() + "/" + vectorStoreId + "/search";

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("query", query);
    if (filters != null) body.put("filters", filters);
    if (maxResults == null) body.put("max_num_results", maxResults);
    if (rewriteQuery != null) body.put("rewrite_query", rewriteQuery);

    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
      return sendWithRetries(searchUrl, HttpMethod.POST, request, VectorStoreSearchPageDTO.class, 3);
  }

  @Override
  public ResponseDTO askQuestionWithFileIdFiltering(List<String> fileIds, String vectorStoreId, String query){
    //create the filter with fileId
  Map<String, Object> filters = Map.of(
          "type", "in",
          "key", "file_id",
          "value", fileIds
  );
  Tool tool =Tool.builder()
          .type("file_search")
          .vectorStoreIds(List.of(vectorStoreId))
          .filters(filters)
          .build();

  FileSearchRequestDTO request = new FileSearchRequestDTO(aiClientProperties.getOpenai().getTextModel(), List.of(tool),query);
  return askQuestionWithMetadataFiltering(request);
}

  private ResponseDTO askQuestionWithMetadataFiltering(FileSearchRequestDTO searchRequest
  ) {
    String endpoint = aiClientProperties.getOpenai().getResponseEndpoint();

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<FileSearchRequestDTO> request = new HttpEntity<>(searchRequest, headers);

    ResponseDTO result = sendWithRetries(endpoint, HttpMethod.POST, request, ResponseDTO.class, 3);
    log.info("Model Response: " + result);
    return result;
  }

  @Override
  public boolean validateAndRepairFileId(String vectorStoreId, String fileId, String fileName) {

    boolean inVector = existsInVectorStore(vectorStoreId, fileId);
    boolean inStorage = existsInAiProviderStorage(fileId);

    log.info("Validating file '{}': inVectorStore={}, inStorage={}", fileName, inVector, inStorage);
    if (!inStorage) {
      if (inVector) {

        log.warn("File '{}' missing in storage but exists in vector store. Deleting vector entry...", fileName);
        deleteVectorStoreFile(vectorStoreId, fileId);
      }

      log.warn("File '{}' missing both in AI storage", fileName);
      return false;
    }

    if (!inVector) {

      log.info("File '{}' exists in storage but missing in vector store. Attaching...", fileName);
      attachFileToVectorStore(vectorStoreId, fileId, fileName);
    }

    return true;
  }

  @Override
  public boolean existsInAiProviderStorage(String fileId) {

    String url = aiClientProperties.getOpenai().getFileEndpoint() + "/" + fileId;

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    HttpEntity<Void> request = new HttpEntity<>(headers);

    try {
      sendWithRetries(url, HttpMethod.GET, request, String.class, 2);
      return true;

    } catch (ResourceNotFoundException e) {
      return false;
    }

  }

  @Override
  public boolean existsInVectorStore(String vectorStoreId, String fileId) {
    String url = aiClientProperties.getOpenai().getVectorStoreEndpoint()
            + "/" + vectorStoreId + "/files/" + fileId;

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());
    HttpEntity<Void> request = new HttpEntity<>(headers);

    try {
      sendWithRetries(url, HttpMethod.GET, request, String.class, 1);
      return true;
    } catch (ResourceNotFoundException e) {
      return false;
    }
  }

  /**
   * Service method to list files from OpenAI.
   */
  @Override
  public FileListDTO listFiles() {

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(aiClientProperties.getOpenai().getApiKey());

    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

    return sendWithRetries(
            aiClientProperties.getOpenai().getFileEndpoint(),
            HttpMethod.GET,
            requestEntity,
            FileListDTO.class
    );
  }
  /**
   * Delete all files from storage.
   **/
  @Override
  public void deleteAllFilesFromStorage() {
    FileListDTO files = listFiles();

    for (FileDTO file : files.getData()) {
      deleteFile(file.getId());
      log.info("Deleted file: {}", file.getId());
    }
  }


}