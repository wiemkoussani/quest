package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.service.Deal.IDealOverviewConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-company-overviews/configurations")
public class DealOverviewConfigurationController {

  private final IDealOverviewConfigurationService dealOverviewConfigurationService;

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<FieldConfigurationShortcutDto>> getOverviewFieldsConfigurationByDealCurrentStatus(
      @PathVariable Long dealId) {
    return new ResponseEntity<>(
        dealOverviewConfigurationService.getOverviewFieldsConfigurationByDealCurrentStatus(dealId,
            null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<List<FieldConfigurationShortcutDto>> getOverviewFieldsConfigurationByDealCurrentStatusAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        dealOverviewConfigurationService.getOverviewFieldsConfigurationByDealCurrentStatus(dealId,
            revisionId),
        HttpStatus.OK);
  }
}
