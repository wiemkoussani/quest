package com.africinvest.erp.agentic.rag.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai.rag")
public class RagProperties {

    private boolean enabled = false;

    private Datasource datasource = new Datasource();

    private HuggingFace huggingface = new HuggingFace();

    private int dimensions = 1024;

    private double similarityThreshold = 0.72;

    /** Wide retrieval before lexical re-rank. */
    private int retrieveTopK = 20;

    /** Final chunks passed to the answer LLM after re-rank + per-document cap. */
    private int topK = 6;

    private boolean lexicalRerankEnabled = true;

    /** 0 = vector only, 1 = lexical only. */
    private double lexicalRerankWeight = 0.3;

    /** Avoid one spreadsheet dominating all retrieved chunks. */
    private int maxChunksPerDocument = 2;

    private int chunkSize = 300;

    private int minChunkSizeChars = 50;

    private int minChunkLengthToEmbed = 30;

    private int maxNumChunks = 5000;

    private String chatModel = "qwen/qwen3-32b";

    @Data
    public static class Datasource {
        private String url = "jdbc:postgresql://localhost:5432/questai";
        private String username = "postgres";
        private String password = "root";
        private String driverClassName = "org.postgresql.Driver";
    }

    @Data
    public static class HuggingFace {
        private String apiKey;
        /** Prefer a feature-extraction model. BAAI/bge-m3 is sentence-similarity-only on HF serverless. */
        private String model = "intfloat/multilingual-e5-large";
        /** Current HF Inference host (legacy api-inference.huggingface.co often fails DNS). */
        private String baseUrl = "https://router.huggingface.co/hf-inference";
    }
}
