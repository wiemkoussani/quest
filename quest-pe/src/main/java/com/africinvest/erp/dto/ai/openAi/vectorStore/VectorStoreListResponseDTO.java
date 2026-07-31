package com.africinvest.erp.dto.ai.openAi.vectorStore;

import lombok.Data;

import java.util.List;

@Data
public class VectorStoreListResponseDTO {
    private List<VectorStoreDTO> data;

}
