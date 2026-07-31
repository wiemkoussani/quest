package com.africinvest.erp.agentic.rag.config;

import com.africinvest.erp.agentic.rag.embedding.HuggingFaceEmbeddingModel;
import com.africinvest.erp.agentic.rag.retrieval.RerankingDocumentRetriever;
import com.knuddels.jtokkit.api.EncodingType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RagConfig {

    @Bean(name = "ragTokenTextSplitter")
    public TokenTextSplitter ragTokenTextSplitter(RagProperties ragProperties) {
        return new TokenTextSplitter(
                ragProperties.getChunkSize(),
                ragProperties.getMinChunkSizeChars(),
                ragProperties.getMinChunkLengthToEmbed(),
                ragProperties.getMaxNumChunks(),
                false
        );
    }

    @Bean
    public BatchingStrategy ragBatchingStrategy() {
        return new TokenCountBatchingStrategy(EncodingType.CL100K_BASE, 8000, 0.1);
    }

    @Bean(name = "ragVectorStore")
    public VectorStore ragVectorStore(
            @Qualifier("ragJdbcTemplate") JdbcTemplate ragJdbcTemplate,
            HuggingFaceEmbeddingModel embeddingModel,
            RagProperties ragProperties) {
        log.info("Initializing internal RAG vector store with {} dimensions", ragProperties.getDimensions());
        return PgVectorStore.builder(ragJdbcTemplate, embeddingModel)
                .dimensions(ragProperties.getDimensions())
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .vectorTableName("document_embeddings")
                .build();
    }

    @Bean
    public RetrievalAugmentationAdvisor ragRetrievalAdvisor(RerankingDocumentRetriever ragDocumentRetriever) {
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(ragDocumentRetriever)
                .build();
    }

    @Bean(name = "ragChatClient")
    public ChatClient ragChatClient(
            @Qualifier("openAiChatModel") ObjectProvider<ChatModel> openAiChatModel,
            @Qualifier("ollamaChatModel") ObjectProvider<ChatModel> ollamaChatModel,
            RetrievalAugmentationAdvisor ragRetrievalAdvisor,
            RagProperties ragProperties) {
        ChatModel chatModel = openAiChatModel.getIfAvailable();
        if (chatModel == null) {
            chatModel = ollamaChatModel.getIfAvailable();
        }
        if (chatModel == null) {
            throw new IllegalStateException(
                    "No ChatModel bean available for RAG. Configure spring.ai.model.chat=openai (Groq) or ollama."
            );
        }

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(ragProperties.getChatModel())
                .temperature(0.6)
                .topP(0.95)
                .maxTokens(8192)
                .reasoningEffort("none")
                .build();

        log.info("Initializing RAG chat client with model {}", ragProperties.getChatModel());
        return ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultAdvisors(ragRetrievalAdvisor, new SimpleLoggerAdvisor())
                .build();
    }
}
