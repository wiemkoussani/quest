package com.africinvest.erp.controller.ExportExcelCsv.deal;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.deal.DealExportDto;
import com.africinvest.erp.dto.document.DisbursementSheetAttachement;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.deal.IDealExportService;
import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-export")
public class DealExportController {

  private final IDealExportService dealExportService;


  @PostMapping(value = "/{dealId}/disbursement-sheet-printer")
  public ResponseEntity<DocumentDto> printDisbursementSheet(@PathVariable Long dealId,
                                                            @RequestBody DisbursementSheetAttachement attachement) {
    try {
      return new ResponseEntity<>(
          dealExportService.getDealDisbursementSheet(dealId, attachement),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping("/export")
  @PreAuthorize(value = "hasPermission(#user,'exportDealsToExcel')")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "displayedFollowOn", required = false, defaultValue = "false")
          String displayedFollowOn,
      @RequestBody DealExportDto dealExportDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    
    DocumentDto document =
        dealExportService.exportDeals(
            request, response, dealExportDto, specificationConfig, displayedFollowOn);
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

  @PostMapping(value = "/all")
  @PreAuthorize(value = "hasPermission(#user,'exportDealsToExcel')")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportAllPipelineDeals(
      HttpServletRequest request,
      HttpServletResponse response, Principal principal) {
    try {
      DocumentDto document = dealExportService.exportAllDeals(request, response, principal);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
