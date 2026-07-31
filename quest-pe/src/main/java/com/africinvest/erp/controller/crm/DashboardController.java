package com.africinvest.erp.controller.crm;

import com.africinvest.erp.dto.dashboard.DashboardStatisticDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.Dashboard.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/dashboards")
public class DashboardController {

  private final IDashboardService dashboardService;


  @GetMapping()
  public ResponseEntity<DashboardStatisticDto> getDashboard() {
    return new ResponseEntity<>(
        dashboardService.getDashboard(), HttpStatus.OK);
  }

  @PostMapping(value = "/inv-portal/export/investor-accounts")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportInvestorCapitalAccount() {
    try {
      DocumentDto document = dashboardService.exportInvestorCapitalAccount();
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/export/investor-accounts/{investorId}")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportInvestorCapitalAccount(@PathVariable Long investorId) {
    try {
      DocumentDto document = dashboardService.exportInvestorCapitalAccount(investorId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
