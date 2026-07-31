package com.africinvest.erp.controller.spv;

import com.africinvest.erp.dto.spv.ShareholdingSPVStatsDto;
import com.africinvest.erp.service.spv.ISPVShareholdingStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/shareholding-stats")
public class SPVShareholdingStatsController {

  private final ISPVShareholdingStatsService spvShareholdingStatsService;


  @PostMapping(value = "/{spvId}")
  public ResponseEntity<ShareholdingSPVStatsDto> saveSpvShareholdingStats(@PathVariable Long spvId,
      @RequestBody ShareholdingSPVStatsDto shareholdingStatsDto) {
    return new ResponseEntity<>(
        spvShareholdingStatsService.saveSpvShareholdingStats(spvId, shareholdingStatsDto), HttpStatus.CREATED);
  }

  @GetMapping(value = "/{spvId}")
  public ResponseEntity<ShareholdingSPVStatsDto> getSpvShareholdingStats(@PathVariable Long spvId) {
    return new ResponseEntity<>(spvShareholdingStatsService.getSpvShareholdingStats(spvId),
        HttpStatus.OK);
  }
}
