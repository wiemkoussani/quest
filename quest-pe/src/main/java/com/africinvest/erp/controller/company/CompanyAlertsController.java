package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.service.Company.IAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies")
public class CompanyAlertsController {

  private final IAlertService alertService;


  /*** Alert ***/
  @GetMapping(value = "/alerts/{companyId}")
  public ResponseEntity<ResultListWrapper<AlertDto>> getDealCompanyAlerts(
      @PathVariable Long companyId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "displayAlertsParam", required = false, defaultValue = "All") String displayAlertsParam) {

    return new ResponseEntity<>(
        alertService.getCompanyAlerts(companyId, page, itemPerPage, displayAlertsParam),
        HttpStatus.OK);
  }

}
