package com.africinvest.erp.dto.ai.openAi.vectorStore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class VectorStoreFileDTO {

    private String id;
    private String object;

    @JsonProperty("usage_bytes")
    private Long usageBytes;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("vector_store_id")
    private String vectorStoreId;

    private String status;


}
