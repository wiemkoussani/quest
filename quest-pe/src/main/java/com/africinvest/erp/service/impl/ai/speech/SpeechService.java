package com.africinvest.erp.service.impl.ai.speech;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.exception.custom.AudioTranscriptionException;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.ai.speech.ISpeechService;
import com.africinvest.erp.service.api.IAiChatService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Service
public class SpeechService implements ISpeechService {
    private final IQuestAiClient aiClient;
    private final IAiChatService<OpenAiTextRequestDto> openAiChatService;
    private final AiClientProperties aiClientProperties;

    public SpeechService(IQuestAiClient aiClient, IAiChatService<OpenAiTextRequestDto> openAiChatService, AiClientProperties aiClientProperties) {
        this.aiClient = aiClient;
        this.openAiChatService = openAiChatService;
        this.aiClientProperties = aiClientProperties;
    }

    @Override
    public String transcribeAudio(Principal principal, MultipartFile audio, String language) {
        AiProvider aiProvider = aiClientProperties.getAiProvider();
        String aiResponse = switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
            case QUEST_AI -> getResponseFromQuestAi(audio, language);
            case GEMINI -> throw new UnsupportedOperationException("Gemini transcription not yet implemented");
            case OPEN_AI -> getResponseFromOpenAi(audio, language);
        };
        return aiResponse;

    }

    private String getResponseFromQuestAi(MultipartFile audio, String language) {
        try {
            String transcript = aiClient.transcribeAudio(audio, language).block();
            if (transcript == null || transcript.isBlank()) {
                throw new AudioTranscriptionException("Empty transcription received from QuestAi");
            }
            return transcript;
        } catch (Exception e) {
            throw new AudioTranscriptionException("Transcription failed from QuestAi: " + e.getMessage(), e);
        }
    }

    private String getResponseFromOpenAi(MultipartFile audio, String language) {
        try {
            String transcript = openAiChatService.transcribeAudio(audio, language);
            if (transcript == null || transcript.isBlank()) {
                throw new AudioTranscriptionException("Empty transcription received from OpenAi");
            }
            return transcript;
        } catch (Exception e) {
            throw new AudioTranscriptionException("Transcription failed from OpenAi: " + e.getMessage(), e);
        }
    }

}
