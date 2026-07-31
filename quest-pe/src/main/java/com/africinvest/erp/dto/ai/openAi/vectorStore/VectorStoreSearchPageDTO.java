package com.africinvest.erp.dto.ai.openAi.vectorStore;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class VectorStoreSearchPageDTO {

    private String object;

    @JsonProperty("search_query")
    private List<String> searchQuery;

    private List<VectorStoreSearchResultDTO> data;

    @JsonProperty("has_more")
    private boolean hasMore;

    @JsonProperty("next_page")
    private String nextPage;

    @Data
    public static class VectorStoreSearchResultDTO {
        @JsonProperty("file_id")
        private String fileId;
        private String filename;
        private Double score;
        private Map<String, Object> attributes;
        private List<ContentChunkDTO> content;
    }

    @Data
    public static class ContentChunkDTO {
        private String type;
        private String text;
    }
}
