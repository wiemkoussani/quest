package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.service.Investor.IInvestorVehicleProfileService;
import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investor-vehicles")
public class InvestorVehicleKYCController {

  private final IInvestorVehicleProfileService investorVehicleProfileService;
  private final IInvestorVehicleService investorVehicleService;

  @PostMapping(value = "/{investorVehicleId}/kyc")
  public ResponseEntity<KYCInvestorDto> saveKYC(@RequestBody KYCInvestorDto kycDto,
                                                @PathVariable Long investorVehicleId) {

    return new ResponseEntity<>(
        investorVehicleProfileService.saveKYCInvestorVehicle(kycDto, investorVehicleId), HttpStatus.OK);
  }

  @GetMapping(value = "/{investorId}/kyc")
  public ResponseEntity<KYCInvestorDto> getKYC(@PathVariable Long investorId) {
    return new ResponseEntity<>(
        investorVehicleProfileService.getKYCInvestorVehicle(investorId, null), HttpStatus.OK);
  }


  @GetMapping(value = "/{investorId}/kyc/revision/{revisionId}")
  public ResponseEntity<KYCInvestorDto> getKYCRevision(@PathVariable Long investorId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        investorVehicleProfileService.getKYCInvestorVehicle(investorId, revisionId), HttpStatus.OK);
  }

  @PostMapping(value = "/{id}/kyc-documents")
  public ResponseEntity<List<DocumentDto>> saveDocuments(@PathVariable Long id,
                                                         @RequestBody List<DocumentDto> document) {
    return new ResponseEntity<>(investorVehicleService.saveDocuments(id, document),
        HttpStatus.CREATED);

  }
}
