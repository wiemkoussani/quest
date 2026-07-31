package com.africinvest.erp.controller.investor;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.investor.InvestorVehicleFilterDto;
import com.africinvest.erp.dto.investor.InvestorVehicleGridDto;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors")
public class InvestorVehicleController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IInvestorVehicleService investorVehicleService;
  private final IComplianceRuleService ruleService;

  @PostMapping(value = "/vehicles/page")
  public ResponseEntity<ResultListWrapper<InvestorVehicleGridDto>> getInvestorVehiclesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody InvestorVehicleFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    if (filter.getRuleId() == -1) {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      return new ResponseEntity<>(
          investorVehicleService.getInvestorVehiclesPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
    } else {
      ResultListWrapper<InvestorVehicleGridDto> objects = ruleService.applyRulePageByIdWithConvertion(
          filter.getRuleId(), pageRequest, filter.isApplyAccessRights());
      return new ResponseEntity<>(objects, HttpStatus.OK);
    }
  }

  @GetMapping(value = "/{investorId}/vehicles")
  public ResponseEntity<ResultListWrapper<InvestorVehicleDto>> getInvestorVehicles(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorVehicleService.getVehicleByInvestorId(investorId, null, page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{investorId}/vehicles/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<InvestorVehicleDto>> getInvestorVehiclesAtSpecificRevision(
      @PathVariable Long investorId,
      @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorVehicleService.getVehicleByInvestorId(investorId, revisionId, page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{investorId}/vehicles/deleted")
  public ResponseEntity<ResultListWrapper<InvestorVehicleDto>> getDeletedVehicles(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        investorVehicleService.getDeletedVehicles(investorId, page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/vehicles/{vehicleId}")
  public ResponseEntity<InvestorVehicleDto> getVehicleById(@PathVariable Long vehicleId) {
    ResponseEntity<InvestorVehicleDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (vehicleId != null) {
        responseEntity = new ResponseEntity<>(investorVehicleService.getVehicleById(vehicleId, null),
            HttpStatus.OK);
      }
    } catch (NotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @GetMapping(value = "/vehicles/{vehicleId}/revision/{revisionId}")
  public ResponseEntity<InvestorVehicleDto> getVehicleRevisionById(@PathVariable Long vehicleId, @PathVariable Integer revisionId) {
    ResponseEntity<InvestorVehicleDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      if (vehicleId != null) {
        responseEntity = new ResponseEntity<>(investorVehicleService.getVehicleById(vehicleId, revisionId),
            HttpStatus.OK);
      }
    } catch (NotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @PostMapping(value = "/vehicles")
  public ResponseEntity<InvestorVehicleDto> saveVehicle(
      @RequestBody InvestorVehicleDto investorVehicleDto) {
    ResponseEntity<InvestorVehicleDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (investorVehicleDto != null) {
      responseEntity = new ResponseEntity<>(
          investorVehicleService.saveVehicle(investorVehicleDto), HttpStatus.CREATED);
    }
    return responseEntity;
  }


  @DeleteMapping(value = "/vehicles/{vehicleId}")
  public void deleteVehicle(@PathVariable Long vehicleId) {
    investorVehicleService.deleteVehicle(vehicleId);
  }


}
