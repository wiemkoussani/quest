package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters/cashflow-configurations")
public class CashFlowParameterController {

  private final ICashFlowParameterService cashFlowParameterService;


  @GetMapping(value = "/instrument/{instrumentType}")
  public ResponseEntity<CashflowConfigurationDto> getCashFlowParametersConfigurationsByInstrumentType(@PathVariable String instrumentType) {
    return new ResponseEntity<>(
        cashFlowParameterService.getCashflowParametersConfigurationByInstrumentType(null, instrumentType), HttpStatus.OK);
  }

  @GetMapping(value = "/fields/{instrumentType}")
  public ResponseEntity<CashflowConfigurationDto> getCashflowFieldsByInstrumentType(@PathVariable String instrumentType) {
    return new ResponseEntity<>(
        cashFlowParameterService.getCashflowFieldsByInstrumentType(null, instrumentType), HttpStatus.OK);
  }

  @GetMapping(value = "/revision/{revisionId}/instrument/{instrumentType}")
  public ResponseEntity<CashflowConfigurationDto> getCashFlowParametersConfigurationsByInstrumentTypeAndRevisionId(
      @PathVariable Integer revisionId, @PathVariable String instrumentType) {
    return new ResponseEntity<>(
        cashFlowParameterService.getCashflowParametersConfigurationByInstrumentType(revisionId, instrumentType), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<CashflowConfigurationDto> saveCashFlowParametersConfigurations(
      @RequestBody List<CashflowFieldsDto> config) {
    return new ResponseEntity<>(
        cashFlowParameterService.saveCashflowParametersConfiguration(config), HttpStatus.OK);
  }
}
