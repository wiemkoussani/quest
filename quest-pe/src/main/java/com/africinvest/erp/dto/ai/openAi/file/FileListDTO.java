package com.africinvest.erp.dto.ai.openAi.file;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
@Data
public class FileListDTO {

    private List<FileDTO> data;

    @JsonProperty(value = "first_id")
    private String firstId;

    @JsonProperty(value = "last_id")
    private String lastId;

    @JsonProperty(value = "has_more")
    private boolean hasMore;
    }