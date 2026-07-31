package com.africinvest.erp.config.propertiesConfig;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Slf4j
@Configuration
public class AiChatConfig {

    @Bean(name = "nimWebClient")
    public WebClient nimWebClient(
            @Value("${nvidia.nim.base-url}") String nimBaseUrl,
            @Value("${nvidia.nim.api-key}") String nimApiKey) {

        return WebClient.builder()
                .baseUrl(nimBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + nimApiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(config -> config.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(480))
                ))
                .build();
    }

    @Configuration
    @ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "ollama", matchIfMissing = true)
    static class OllamaAiChatConfig {

        private final AiProperties aiProperties;

        OllamaAiChatConfig(AiProperties aiProperties) {
            this.aiProperties = aiProperties;
        }

        @Bean
        public ChatClient simpleChatClient(@Qualifier("ollamaChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getSmartModel(), true, null);
        }

        /**
         * Dedicated client for the reporting OUTLINE call only. That prompt injects the full, dynamically
         * generated agent/tool catalog (~16k tokens) plus a data-availability block, which overruns the
         * shared 16384 context window and truncates the outline JSON (finishReason=length → parse failure).
         * A larger context window gives the outline ample room and grows headroom as the black-box catalog
         * grows. Kept SEPARATE from {@code simpleChatClient} so the agents' context window is untouched.
         */
        @Bean
        public ChatClient reportingOutlineChatClient(@Qualifier("ollamaChatModel") ChatModel chatModel) {
            OllamaChatOptions outlineOptions = OllamaChatOptions.builder()
                    .model(aiProperties.getSmartModel())
                    .temperature(aiProperties.getTemperature())
                    .topP(aiProperties.getTopP())
                    .topK(aiProperties.getTopK())
                    .numCtx(32768)
                    // NOTE: do NOT enable Ollama JSON mode (.format("json")) here. It constrains only JSON
                    // SYNTAX, not the schema, and on this weak 4B model it degraded output — emitting much
                    // shorter, valid-but-incomplete objects that dropped required fields like each section's
                    // `title`. Free generation follows the prompt's example schema (titles included); the
                    // occasional malformed-JSON slip is handled by the retry loop in ReportingOutlineServiceImpl.
                    .disableThinking()
                    .build();

            return ChatClient.builder(chatModel)
                    .defaultOptions(outlineOptions)
                    .defaultAdvisors(new SimpleLoggerAdvisor())
                    .build();
        }

        @Bean
        public ChatClient fastChatClient(@Qualifier("ollamaChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getFastModel(), true, null);
        }

        @Bean
        public ChatClient formatterChatClient(@Qualifier("ollamaChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getFormatterModel(), false, null);
        }

        @Bean
        public ChatClient monitoringChatClient(@Value("${spring.ai.ollama.base-url}") String baseUrl) {
            log.info("Initializing isolated monitoring ChatClient pipeline targeting host: {}", baseUrl);

            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(10_000);
            requestFactory.setReadTimeout(360_000);

            RestClient.Builder customRestClientBuilder = RestClient.builder().requestFactory(requestFactory);

            OllamaApi isolatedOllamaApi = OllamaApi.builder()
                    .baseUrl(baseUrl)
                    .restClientBuilder(customRestClientBuilder)
                    .webClientBuilder(WebClient.builder())
                    .responseErrorHandler(new DefaultResponseErrorHandler())
                    .build();

            OllamaChatOptions monitoringOptions = OllamaChatOptions.builder()
                    .model(aiProperties.getMonitoringModel())
                    .temperature(0.0)
                    .topP(aiProperties.getTopP())
                    .topK(aiProperties.getTopK())
                    .disableThinking()
                    .build();

            ChatModel isolatedMonitoringModel = OllamaChatModel.builder()
                    .ollamaApi(isolatedOllamaApi)
                    .defaultOptions(monitoringOptions)
                    .build();

            return ChatClient.builder(isolatedMonitoringModel)
                    .defaultOptions(monitoringOptions)
                    .defaultAdvisors(new SimpleLoggerAdvisor())
                    .build();
        }

        private ChatClient buildChatClient(ChatModel chatModel, String model, boolean disableThinking, Integer numCtx) {
            OllamaChatOptions.Builder optionsBuilder = OllamaChatOptions.builder()
                    .model(model)
                    .temperature(aiProperties.getTemperature())
                    .topP(aiProperties.getTopP())
                    .topK(aiProperties.getTopK());
            if (numCtx != null) {
                optionsBuilder.numCtx(numCtx);
            }
            if (disableThinking) {
                optionsBuilder.disableThinking();
            }
            return ChatClient.builder(chatModel)
                    .defaultOptions(optionsBuilder.build())
                    .defaultAdvisors(new SimpleLoggerAdvisor())
                    .build();
        }
    }

    @Configuration
    @ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "openai")
    static class OpenAiAiChatConfig {

        private final AiProperties aiProperties;

        OpenAiAiChatConfig(AiProperties aiProperties) {
            this.aiProperties = aiProperties;
        }

        @Bean
        public ChatClient simpleChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getSmartModel(), 8192);
        }

        @Bean
        public ChatClient reportingOutlineChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getSmartModel(), 16384);
        }

        @Bean
        public ChatClient fastChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getFastModel(), 8192);
        }

        @Bean
        public ChatClient formatterChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
            return buildChatClient(chatModel, aiProperties.getFormatterModel(), 8192);
        }

        private ChatClient buildChatClient(ChatModel chatModel, String model, int maxTokens) {
            ChatOptions options = OpenAiChatOptions.builder()
                    .model(model)
                    .temperature(aiProperties.getTemperature())
                    .topP(aiProperties.getTopP())
                    .maxTokens(maxTokens)
                    .reasoningEffort("none")
                    .build();
            return ChatClient.builder(chatModel)
                    .defaultOptions(options)
                    .defaultAdvisors(new SimpleLoggerAdvisor())
                    .build();
        }
    }


    @Bean(name = "mistralWebClient")
    public WebClient mistralWebClient(
            @Value("${mistral.base-url}") String mistralBaseUrl,
            @Value("${mistral.api-key}") String mistralApiKey) {

        return WebClient.builder()
                .baseUrl(mistralBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + mistralApiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(config -> config.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create()
                                .responseTimeout(Duration.ofSeconds(480))
                ))
                .build();
    }


}
