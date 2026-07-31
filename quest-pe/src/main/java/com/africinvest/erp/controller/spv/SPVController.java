package com.africinvest.erp.controller.spv;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.spv.SPVDetailsDto;
import com.africinvest.erp.dto.spv.SPVGridDto;
import com.africinvest.erp.service.spv.ISPVService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv")
public class SPVController {

  private final ISPVService spvService;


  @PostMapping()
  public ResponseEntity<SPVDetailsDto> saveSPV(@RequestBody SPVDetailsDto spvDetailsDto) {
    ResponseEntity<SPVDetailsDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (spvDetailsDto != null) {
      responseEntity = new ResponseEntity<>(spvService.saveSPV(spvDetailsDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<SPVGridDto>> getSPVPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        spvService.getSPVPage(page, itemPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<SPVGridDto>> getInvestorsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(spvService.getSpvPage(pageRequest, specificationConfig),
        HttpStatus.OK);
  }


  @GetMapping(value = "/details")
  public ResponseEntity<SPVDetailsDto> getSpv(@RequestParam(name = "id", required = true) Long id) {
    return new ResponseEntity<>(spvService.getSpvDetails(id), HttpStatus.OK);
  }


  @DeleteMapping(value = "/{spvId}")
  public void deleteSpv(@PathVariable Long spvId) {
    spvService.deleteSpv(spvId);
  }


}
