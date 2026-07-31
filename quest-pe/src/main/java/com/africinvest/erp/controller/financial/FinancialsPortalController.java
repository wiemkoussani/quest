package com.africinvest.erp.controller.financial;

import com.africinvest.erp.dto.financial.FinancialPortalDto;
import com.africinvest.erp.service.portfolio.IPortfolioPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials/portal")
public class FinancialsPortalController {

  private final IPortfolioPortalService portfolioPortalService;
  

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<FinancialPortalDto> getPortalFinancials(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        portfolioPortalService.getFinancials(dealId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/{dealId}")
  public ResponseEntity<FinancialPortalDto> getInvestorPortalFinancials(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        portfolioPortalService.getFinancials(dealId),
        HttpStatus.OK);
  }
}
