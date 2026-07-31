package com.africinvest.erp.controller.fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesDto;
import com.africinvest.erp.service.Fund.IManagementFeesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/management-fees/funds")
public class ManagementFeesController {

  private final IManagementFeesService managementFeesService;

  @PostMapping(value = "/{fundId}")
  public ResponseEntity<ResultListWrapper<ManagementFeesDto>> getFundShareholdingByFundId(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestBody List<Integer> filteredyears) {
    return new ResponseEntity<>(
        managementFeesService.getShareholdingByFundId(fundId, filteredyears, page, itemPerPage),
        HttpStatus.OK);
  }


  @PostMapping(value = "/{fundId}/stats-per-year")
  public ResponseEntity<ResultListWrapper<ManagementFeesDto>> calculateStatsPerYear(
      @PathVariable Long fundId,
      @RequestBody ManagementFeesConfigurationDto configDto) {
    return new ResponseEntity<>(
        managementFeesService.calculateStatsPerYear(fundId, configDto), HttpStatus.CREATED);
  }

}
