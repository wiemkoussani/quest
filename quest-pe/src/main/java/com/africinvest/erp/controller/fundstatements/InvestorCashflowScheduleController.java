package com.africinvest.erp.controller.fundstatements;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.service.Investor.IInvestorCashflowScheduleService;
import com.africinvest.erp.service.impl.exportExcelCSV.InvestorCashflowScheduleExportServiceImpl;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/cashflow-schedule")
public class InvestorCashflowScheduleController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IInvestorCashflowScheduleService investorCashflowScheduleService;
  private final InvestorCashflowScheduleExportServiceImpl investorCashflowScheduleExportService;


  @PostMapping(value = "/simulate")
  public ResponseEntity<ResultListWrapper<InvestorCashflowScheduleItem>> simulateInvestorCashflowSchedule(
      @RequestBody InvestorCashflowScheduleFilter filter) {
    ResultListWrapper<InvestorCashflowScheduleItem> result = investorCashflowScheduleService
        .simulateInvestorCashflowSchedule(filter);
    return new ResponseEntity<>(result, HttpStatus.OK);
  }

  @PostMapping("export")
  public ResponseEntity<DocumentDto> exportInvestorCashflowSchedule(
      @RequestBody InvestorCashflowScheduleFilter filter) {
    try {
      return new ResponseEntity<>(
          investorCashflowScheduleExportService.exportInvestorCashflowSchedule(filter),
          HttpStatus.OK);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
  }
}
