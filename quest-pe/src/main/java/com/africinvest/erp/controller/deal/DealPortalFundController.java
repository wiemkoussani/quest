package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.fund.FundCashflowGridDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.exportExcelCSV.IInvestorPortalExportService;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/portal-deals/inv-portal/funds")
public class DealPortalFundController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IFundCashflowService fundCashFlowService;
  private final IInvestorPortalExportService ipExportService;

  @GetMapping(value = "/{fundId}/companies/{companyId}")
  public ResponseEntity<List<FundCashflowGridDto>> getPortalFundCashFlowByFundIdAndCompanyId(
      @PathVariable Long fundId, @PathVariable Long companyId) {
    return new ResponseEntity<>(
        fundCashFlowService.getDealInvestementsAndCashflows(fundId, companyId), HttpStatus.OK);

  }

  @GetMapping(value = "/{fundId}/companies/{companyId}/last-valuation")
  public ResponseEntity<ResultListWrapper<FundCashflowDto>> getCashFlowsWithLastValuation(
      @PathVariable Long companyId, @PathVariable Long fundId) {
    return new ResponseEntity<>(
        fundCashFlowService.getCashflowswithlastValuation(fundId, companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/export/{fundId}")
  public ResponseEntity<DocumentDto> exportPortfolioByInvestorByFundId(@PathVariable Long fundId,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    Date date;
    searchTerm = "%" + searchTerm + "%";
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    try {
      DocumentDto document = ipExportService.exportPortfolioByInvestorByFundId(fundId, date, fcy,
          searchTerm);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}
