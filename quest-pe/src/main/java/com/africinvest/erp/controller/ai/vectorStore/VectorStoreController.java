package com.africinvest.erp.controller.ai.vectorStore;

import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.openAi.file.FileListDTO;
import com.africinvest.erp.dto.ai.openAi.response.ResponseDTO;
import com.africinvest.erp.dto.ai.openAi.vectorStore.*;
import com.africinvest.erp.service.api.IAiChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Profile("dev")
// this is for testing then we will use it internally
@Slf4j
@RequestMapping("/erp/ai/vector")
@RestController
public class VectorStoreController {
    private final IAiChatService<OpenAiTextRequestDto> openAiApiService;

    public VectorStoreController(IAiChatService<OpenAiTextRequestDto> openAiApiService) {
        this.openAiApiService = openAiApiService;
    }
    @PostMapping
    public VectorStoreDTO createVectorStore(
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "description") String description
    ) {
        return openAiApiService.createVectorStore(name, description);
    }

    // Delete a vector store
    @DeleteMapping("/{id}")
    public DeletionResponseDTO deleteVectorStore(@PathVariable String id) {
        return openAiApiService.deleteVectorStore(id);
    }

    // Upload a file to a vector store
    @PostMapping("/{vectorStoreId}/files")
    public VectorStoreFileDTO uploadFileToVectorStore(
            @PathVariable String vectorStoreId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        String fileName = file.getOriginalFilename();
        byte[] fileData = file.getBytes();
        return openAiApiService.uploadFileToVectorStore(vectorStoreId, fileName, fileData);
    }

    // Delete a file from a vector store
    @DeleteMapping("/{vectorStoreId}/files/{fileId}")
    public DeletionResponseDTO deleteVectorStoreFile(@PathVariable String vectorStoreId, @PathVariable String fileId) {
        return openAiApiService.deleteVectorStoreFile(vectorStoreId, fileId);
    }

    // Delete all files in a vector store
    @DeleteMapping("/{vectorStoreId}/files")
    public void deleteAllFilesInVectorStore(@PathVariable String vectorStoreId) {
        openAiApiService.deleteAllFilesInVectorStore(vectorStoreId);
    }

    /** List all files in a vector store */
    @GetMapping("/{vectorStoreId}/files")
    public VectorStoreFilesListResponseDTO listVectorStoreFiles(@PathVariable String vectorStoreId) {
        return openAiApiService.listVectorStoreFiles(vectorStoreId);
    }

    /** List all vector stores with optional pagination */
    @GetMapping
    public VectorStoreListResponseDTO listAllVectorStores(@RequestParam(required = false) Integer limit,
                                                          @RequestParam(required = false) String order,
                                                          @RequestParam(required = false) String after,
                                                          @RequestParam(required = false) String before) {
        return openAiApiService.listAllVectorStores(limit, order, after, before);
    }

    /** Delete all vector stores */
    @DeleteMapping
    public void deleteAllVectorStores() {
        openAiApiService.deleteAllVectorStores();
    }

    /** Search a vector store */
    @PostMapping("/{vectorStoreId}/search")
    public VectorStoreSearchPageDTO searchVectorStore(@PathVariable String vectorStoreId,
                                                      @RequestParam String query,
                                                      @RequestBody(required = false) Map<String, Object> filters,
                                                      @RequestParam(required = false) Integer maxResults,
                                                      @RequestParam(required = false) Boolean rewriteQuery) {
        return openAiApiService.searchVectorStore(vectorStoreId, query, filters, maxResults, rewriteQuery);
    }

    /**
     * Ask a question filtered by one or more file IDs.
     *
     * @param fileIds      List of file IDs to filter the search
     * @param vectorStoreId Vector store ID to search in
     * @param query        The question or query to ask
     * @return ResponseDTO containing the search results
     */
    @PostMapping("/file-search")
    public ResponseEntity<ResponseDTO> askQuestionByFile(
            @RequestParam List<String> fileIds,
            @RequestParam String vectorStoreId,
            @RequestParam String query
    ) {
        ResponseDTO response = openAiApiService.askQuestionWithFileIdFiltering(fileIds, vectorStoreId, query);
        return ResponseEntity.ok(response);
    }

    /**
     * Check if a file exists in OpenAI storage
     */
    @GetMapping("/openai/{fileId}/exists")
    public ResponseEntity<Boolean> existsInOpenAi(@PathVariable String fileId) {
        boolean exists = openAiApiService.existsInAiProviderStorage(fileId);
        return ResponseEntity.ok(exists);
    }

    /**
     * Check if a file exists in a vector store
     */
    @GetMapping("/vector-store/{vectorStoreId}/{fileId}/exists")
    public ResponseEntity<Boolean> existsInVectorStore(
            @PathVariable String vectorStoreId,
            @PathVariable String fileId
    ) {
        boolean exists = openAiApiService.existsInVectorStore(vectorStoreId, fileId);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateFile(
            @RequestParam String fileId,
            @RequestParam String vectorStoreId,
            @RequestParam String fileName
    ) {
        boolean result = openAiApiService.validateAndRepairFileId(vectorStoreId, fileId, fileName);

        Map<String, Object> response = new HashMap<>();
        response.put("fileId", fileId);
        response.put("vectorStoreId", vectorStoreId);
        response.put("fileName", fileName);
        response.put("validated", result);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<DeletionResponseDTO> deleteFile(@PathVariable String fileId) {

        return ResponseEntity.ok(openAiApiService.deleteFile(fileId));
    }


    /**
     * GET /api/openai/files
     * Returns a list of files from OpenAI.
     */
    @GetMapping("/files")
    public ResponseEntity<FileListDTO> listFiles() {
        FileListDTO files = openAiApiService.listFiles();
        return ResponseEntity.ok(files);
    }

    @DeleteMapping("/files")
    public void deleteAllFileFromStorage() {

        openAiApiService.deleteAllFilesFromStorage();
    }


}
