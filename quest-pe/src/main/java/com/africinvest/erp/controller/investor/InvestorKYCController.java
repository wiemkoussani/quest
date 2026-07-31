package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.service.Investor.IInvestorKYCService;
import com.africinvest.erp.service.Investor.IInvestorProfileService;
import com.africinvest.erp.service.document.IDocumentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/kyc")
public class InvestorKYCController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IInvestorKYCService investorKYCService;
  private final IInvestorProfileService investorProfileService;
  private final IDocumentService documentService;

  @GetMapping(value = "/{revisionNumber}/{investorId}")
  public ResponseEntity<KYCInvestorDto> getDeletedKYCInvestor(@PathVariable Long investorId,
      @PathVariable Integer revisionNumber) {
    ResponseEntity<KYCInvestorDto> responseEntity;
    if (investorId != null) {
      responseEntity = new ResponseEntity<>(
          investorKYCService.getDeletedKYCInvestor(investorId, revisionNumber), HttpStatus.OK);
    } else {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }

  @PostMapping(value = "/{investorId}")
  public ResponseEntity<KYCInvestorDto> saveKYC(@RequestBody KYCInvestorDto kycDto,
      @PathVariable Long investorId) {
    ResponseEntity<KYCInvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (kycDto != null) {
      try {
        responseEntity = new ResponseEntity<>(
            investorProfileService.saveKYCInvestor(kycDto, investorId), HttpStatus.OK);
      } catch (InvestorNotFoundException exception) {

      }
    }
    return responseEntity;
  }

  @PostMapping(value = "/owners/{investorId}")
  public ResponseEntity<KYCInvestorDto> saveKYCOwners(@RequestBody KYCInvestorDto kycDto,
      @PathVariable Long investorId) {
    ResponseEntity<KYCInvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (kycDto != null) {
      try {
        responseEntity = new ResponseEntity<>(
            investorProfileService.saveKYCOwners(kycDto, investorId), HttpStatus.OK);
      } catch (InvestorNotFoundException exception) {
        logger.error("An error occurred", exception);
      }
    }
    return responseEntity;
  }

  @DeleteMapping(value = "/owners/{investorOwnerId}")
  public ResponseEntity<Void> deleteKYCOwners(@PathVariable Long investorOwnerId) {
    investorProfileService.deleteKYCOwners(investorOwnerId);
    return new ResponseEntity<>(HttpStatus.OK);

  }

  @GetMapping(value = "/{investorId}")
  public ResponseEntity<KYCInvestorDto> getKYC(@PathVariable Long investorId,
      Integer revisionNumber) {
    ResponseEntity<KYCInvestorDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (investorId != null) {
        responseEntity = new ResponseEntity<>(
            investorKYCService.getKYCInvestor(investorId, null), HttpStatus.OK);
      }
    } catch (InvestorNotFoundException e) {
      responseEntity = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return responseEntity;
  }


  @DeleteMapping(value = "/{investorId}/document/{documentId}")
  public void deleteKYCDocument(@PathVariable Long investorId, @PathVariable Long documentId) {
    try {
      investorProfileService.deleteKYCDocument(investorId, documentId);
    } catch (InvestorNotFoundException exception) {
    }
  }

  @DeleteMapping(value = "/document/{documentId}")
  public void deleteDocument(@PathVariable Long documentId) {
    try {
      documentService.removeDocument(documentId);
    } catch (DocumentNotFoundException exception) {

    }
  }
}
