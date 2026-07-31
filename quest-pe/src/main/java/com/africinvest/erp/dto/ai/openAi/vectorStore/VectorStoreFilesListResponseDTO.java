package com.africinvest.erp.dto.ai.openAi.vectorStore;

import lombok.Data;

import java.util.List;

@Data
public class VectorStoreFilesListResponseDTO {

    private List<VectorStoreFileDTO> data;
}