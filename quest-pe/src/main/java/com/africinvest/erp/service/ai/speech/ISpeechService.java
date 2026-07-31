package com.africinvest.erp.service.ai.speech;

import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

public interface ISpeechService {
    String transcribeAudio(Principal principal, MultipartFile audio, String language);
}
