package com.africinvest.erp.controller.reporting;

import com.africinvest.erp.dto.esg.ActionPlanStatDto;
import com.africinvest.erp.dto.esg.ESGActionPlanReportingFilterDto;
import com.africinvest.erp.service.ESG.IESGActionPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/reporting")
public class ESGActionPlanReportingController {

  private final IESGActionPlanService iesgActionPlanService;


  @PostMapping(value = "/esg-action-plans")
  public ResponseEntity<List<ActionPlanStatDto>> getActionPlanStat(
      @RequestBody ESGActionPlanReportingFilterDto filter) throws ParseException {
    return new ResponseEntity<>(
        iesgActionPlanService.getActionPlanStat(filter), HttpStatus.OK);
  }
}
