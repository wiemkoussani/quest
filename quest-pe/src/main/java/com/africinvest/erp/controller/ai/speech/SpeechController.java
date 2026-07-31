package com.africinvest.erp.controller.ai.speech;

import com.africinvest.erp.service.ai.speech.ISpeechService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Slf4j
@RequestMapping("/erp/ai/speech")
@RestController
public class SpeechController {

  private final ISpeechService speechService;

  public SpeechController(ISpeechService speechService) {
      this.speechService = speechService;
  }

  @PostMapping("/transcribe")
  public ResponseEntity<String> transcribeAudio(
      @RequestParam MultipartFile audio,
      @RequestParam(required = false) String language,
      Principal principal) {
    return ResponseEntity.ok(speechService.transcribeAudio(principal, audio, language));
  }
}