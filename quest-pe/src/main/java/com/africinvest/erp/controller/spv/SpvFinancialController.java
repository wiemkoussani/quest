package com.africinvest.erp.controller.spv;

import com.africinvest.erp.dto.spv.FinancialSPVDto;
import com.africinvest.erp.service.spv.ISPVFinancialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/financials")
public class SpvFinancialController {

  private final ISPVFinancialService spvFinancialService;


  @PostMapping(value = "/{spvId}")
  public ResponseEntity<FinancialSPVDto> saveSpvFinancial(@PathVariable Long spvId,
                                                          @RequestBody FinancialSPVDto financialDto) {
    return new ResponseEntity<>(spvFinancialService.saveSpvFinancial(spvId, financialDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/{financialId}")
  public ResponseEntity<FinancialSPVDto> getSpvFinancial(@PathVariable Long financialId) {
    return new ResponseEntity<>(spvFinancialService.getSpvFinancial(financialId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/page/{spvId}")
  public ResponseEntity<List<FinancialSPVDto>> getFinancialSpvPage(@PathVariable Long spvId) {
    return new ResponseEntity<>(
        spvFinancialService.getFinancialsSpv(spvId, null), HttpStatus.OK);
  }

  @GetMapping(value = "/{spvId}/revision/{revisionId}")
  public ResponseEntity<List<FinancialSPVDto>> getFinancialSpvPageAtSpecificRevision(
      @PathVariable Long spvId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        spvFinancialService.getFinancialsSpv(spvId, revisionId), HttpStatus.OK);
  }


  @GetMapping(value = "/{spvId}/{revisionNumber}")
  public ResponseEntity<List<FinancialSPVDto>> getDeletedFinancialSpvPage(@PathVariable Long spvId,
                                                                          @PathVariable Integer revisionNumber) {
    return new ResponseEntity<>(
        spvFinancialService.getDeletedFinancialsSpv(spvId, revisionNumber), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{financialId}")
  public void deleteFinancial(@PathVariable Long financialId) {
    spvFinancialService.deleteFinancial(financialId);
  }


}
