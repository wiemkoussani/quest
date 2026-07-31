package com.africinvest.erp.dto.ai.openAi.vectorStore;

import lombok.Data;

@Data
public class DeletionResponseDTO {
    private String id;
    private String object;
    private boolean deleted;
}
