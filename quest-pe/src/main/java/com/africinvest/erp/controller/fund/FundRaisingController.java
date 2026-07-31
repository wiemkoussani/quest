package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingGridDto;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/fund-raisings")
public class FundRaisingController {

  private final IFundRaisingService fundRaisingService;


  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'addFundRaising')")
  public ResponseEntity<FundRaisingDto> saveFundRaising(
      @RequestBody FundRaisingDto fundRaisingDto) {
    ResponseEntity<FundRaisingDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (fundRaisingDto != null) {
      responseEntity = new ResponseEntity<>(
          fundRaisingService.saveFundRaising(fundRaisingDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<FundRaisingGridDto>> getFundRaisingPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortParam", required = false, defaultValue = "creationDate") String sortParam) {
    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingPage(page, itemPerPage, sortParam), HttpStatus.OK);
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<FundRaisingGridDto>> getFundRaisingPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FundRaisingFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingPage(filter, pageRequest, specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<FundRaisingGridDto>> getFundRaisingPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody FundRaisingFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingPage(filter, pageRequest, null, revisionId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/{fundRaisingId}")
  public ResponseEntity<FundRaisingDto> getFundRaising(@PathVariable Long fundRaisingId) {
    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingById(fundRaisingId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/details/{fundRaisingId}")
  public ResponseEntity<FundRaisingDto> getFundRaisingDetails(@PathVariable Long fundRaisingId) {

    return new ResponseEntity<>(
        fundRaisingService.getFundRaisingDetails(fundRaisingId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/fund-investor-exist")
  ResponseEntity<Map<String, Long>> isExistingFundRaisingByFundAndInvestor(@RequestParam Long fundId,
      @RequestParam Long investorId) {
    Map<String, Long> map = new HashMap<>();
    map.put("exist",
        fundRaisingService.getExistingFundRaisingByFundIdandInvestorId(fundId, investorId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @GetMapping(value = "/fund-investor-vehicle-exist")
  ResponseEntity<Map<String, Long>> isExistingFundRaisingByFundInvestorAndInvestorVehicle(@RequestParam Long fundId,
      @RequestParam Long investorId,
      @RequestParam Long investorVehicleId) {
    Map<String, Long> map = new HashMap<>();
    map.put("exist",
        fundRaisingService.getExistingFundRaisingByFundIdandInvestorIdAndInvestorVehicleId(fundId, investorId, investorVehicleId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @DeleteMapping(value = "/{fundRaisingId}")
  @PreAuthorize(value = "hasPermission(#user,'removeFundRaising')")
  public void deleteFundRaising(@PathVariable Long fundRaisingId) {
    fundRaisingService.deleteFundRaising(fundRaisingId);
  }


}
