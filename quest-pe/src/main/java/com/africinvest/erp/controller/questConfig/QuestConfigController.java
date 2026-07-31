package com.africinvest.erp.controller.questConfig;

import com.africinvest.erp.service.questConfig.IQuestConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/quest-config")
public class QuestConfigController {

  private final IQuestConfigService questConfigService;

  @PutMapping("/modes")
  public void fetchModesJson() {
    questConfigService.updateJsonModesData();
  }

  @GetMapping("/modes")
  public ResponseEntity<String> sendModesJson() {
    String data = questConfigService.getModesJsonData();
    return data == null ? new ResponseEntity<>(data, HttpStatus.NOT_FOUND) : new ResponseEntity<>(data, HttpStatus.OK);
  }

  @GetMapping("/visibility")
  public ResponseEntity<String> sendVisibilityJson() {
    String data = questConfigService.getModesVisibilityData();
    return data == null ? new ResponseEntity<>(data, HttpStatus.INTERNAL_SERVER_ERROR) : new ResponseEntity<>(data, HttpStatus.OK);
  }
}
