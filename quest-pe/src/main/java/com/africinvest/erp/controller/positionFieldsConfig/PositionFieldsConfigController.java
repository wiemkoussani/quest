package com.africinvest.erp.controller.positionFieldsConfig;

import com.africinvest.erp.dto.position.PositionFieldsDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionConfigurationDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionFieldsTransactionConfigDto;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.service.positionFieldsConfig.IPositionFieldsTransactionConfigService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/positionFields/config")
public class PositionFieldsConfigController {

  private final IPositionFieldsTransactionConfigService positionFieldsTransactionConfigService;

  @GetMapping(value = "/parameters/instrument/{instrumentType}")
  public ResponseEntity<PositionConfigurationDto> getCashFlowParametersConfigurationsByInstrumentType(@PathVariable String instrumentType) {
    return new ResponseEntity<>(
        positionFieldsTransactionConfigService.getPositionFieldsTransactionConfigParametersByInstrumentType(
            InstrumentTypeEnum.valueOf(instrumentType)), HttpStatus.OK);
  }

  @PostMapping(value = "/parameters")
  public ResponseEntity<List<PositionFieldsTransactionConfigDto>> saveCashFlowParametersConfigurations(
      @RequestBody List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigList) {
    return new ResponseEntity<>(
        positionFieldsTransactionConfigService.savePositionFieldsTransactionConfigs(positionFieldsTransactionConfigList), HttpStatus.OK);
  }

  @GetMapping("/instrument/{instrumentType}")
  public ResponseEntity<List<PositionFieldsTransactionConfigDto>> getPositionFieldsTransactionConfigByInstrumentType(
      @PathVariable String instrumentType) {
    return new ResponseEntity<>(positionFieldsTransactionConfigService.getPositionFieldsTransactionConfigByInstrumentType(
        InstrumentTypeEnum.valueOf(instrumentType)),
        HttpStatus.OK);
  }

  @GetMapping("/transaction-nature/{transactionNatureId}")
  public ResponseEntity<List<CashflowPositionFieldsLinkDto>> getCashflowPositionFieldsLinkByTransactionNature(
      @PathVariable Long transactionNatureId) {
    return new ResponseEntity<>(positionFieldsTransactionConfigService.getCashflowPositionFieldsLinkByTransactionNature(
        transactionNatureId),
        HttpStatus.OK);
  }

  @GetMapping("/all")
  public ResponseEntity<List<PositionFieldsDto>> getAllPositionFields() {
    return new ResponseEntity<>(positionFieldsTransactionConfigService.getAllPositionFields(),
        HttpStatus.OK);
  }
}
