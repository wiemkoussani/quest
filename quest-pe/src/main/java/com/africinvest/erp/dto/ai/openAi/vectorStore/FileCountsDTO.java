package com.africinvest.erp.dto.ai.openAi.vectorStore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FileCountsDTO {

    private Long cancelled;

    private Long completed;

    private Long failed;
    @JsonProperty("in_progress")
    private Long inProgress;

    private Long total;
}
