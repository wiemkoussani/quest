package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.company.CompanyShareholdersDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import com.africinvest.erp.service.exportExcelCSV.IShareholdingExportService;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies-shareholding")
public class CompanyShareholdingController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ICompanyShareholdingService companyShareholdingService;
  private final IShareholdingExportService shareholdingExportService;

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<ShareholderDto> saveCompanyDealShareholder(@PathVariable Long dealId,
      @RequestBody CompanyShareholdersDto shareholderDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveCompanyShareholder(dealId,
              shareholderDto.getShareholder(), shareholderDto.getShareholdersToDelete()),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<ShareholderDto>> getCompanyShareholders(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getCompanyShareholders(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<List<ShareholderDto>> getCompanyShareholdersAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getCompanyShareholders(dealId, revisionId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}/export")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportShareholding(HttpServletRequest request,
      HttpServletResponse response, @PathVariable Long dealId) {
    try {
      DocumentDto document = shareholdingExportService.exportShareholdingByDeal(request, response,
          dealId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException | DealNotFoundException | CompanyNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{dealId}/stats")
  public ResponseEntity<ShareholdingStatsDto> saveCompanyDealShareholdingStats(
      @PathVariable Long dealId,
      @RequestBody ShareholdingStatsDto shareholdingStatsDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveCompanyShareholdingStats(dealId, shareholdingStatsDto),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/stats")
  public ResponseEntity<ShareholdingStatsDto> getCompanyShareholdingStats(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getCompanyShareholdingStats(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/stats/revision/{revisionId}")
  public ResponseEntity<ShareholdingStatsDto> getCompanyShareholdingStatsAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getCompanyShareholdingStats(dealId, revisionId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @DeleteMapping(value = "/{shareholdingId}")
  public void deleteShareholding(@PathVariable Long shareholdingId) {
    companyShareholdingService.deleteShareholding(shareholdingId);
  }

  /**** Investor portal ****/
  @GetMapping(value = "/inv-portal/{dealId}/shareholder")
  public ResponseEntity<List<ShareholderDto>> getPortalCompanyShareholders(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getCompanyShareholders(dealId, 0),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/stats/{companyId}")
  public ResponseEntity<ShareholdingStatsDto> saveShareholdingStats(@PathVariable Long companyId,
      @RequestBody ShareholdingStatsDto shareholdingStatsDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveShareholdingStats(companyId, shareholdingStatsDto),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/stats/{companyId}")
  public ResponseEntity<ShareholdingStatsDto> getShareholdingStats(@PathVariable Long companyId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getShareholdingStats(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/shareholders/{companyId}")
  public ResponseEntity<ShareholderDto> saveShareholder(@PathVariable Long companyId,
      @RequestBody CompanyShareholdersDto shareholderDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveShareholder(companyId,
              shareholderDto.getShareholder(), shareholderDto.getShareholdersToDelete()),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/shareholders/{companyId}")
  public ResponseEntity<List<ShareholderDto>> getShareholders(@PathVariable Long companyId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getShareholders(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  /*** ***/
  @PostMapping(value = "/shareholders/documents/{companyId}")
  public ResponseEntity<DocumentDto> saveShareholderDocument(@PathVariable Long companyId,
      @RequestBody DocumentDto documentDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveShareholderDocument(companyId, documentDto),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/shareholders/documents/{companyId}")
  public ResponseEntity<List<DocumentDto>> getShareholderDocuments(@PathVariable Long companyId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getShareholderDocuments(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/affiliates/documents/{companyId}")
  public ResponseEntity<DocumentDto> saveAffiliateDocument(@PathVariable Long companyId,
      @RequestBody DocumentDto documentDto) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.saveAffiliateDocument(companyId, documentDto),
          HttpStatus.CREATED);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/affiliates/documents/{companyId}")
  public ResponseEntity<List<DocumentDto>> getAffiliateDocuments(@PathVariable Long companyId) {
    try {
      return new ResponseEntity<>(
          companyShareholdingService.getAffiliateDocuments(companyId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}

