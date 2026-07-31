package com.africinvest.erp.controller.financialInstrument;


import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financialInstrument.InstrumentDetailsDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.erp.service.financialInstrument.IInstrumentInfoService;
import com.africinvest.utils.EntityJointsValidationResult;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/instrument-info")
public class InstrumentInfoController {

  private final IInstrumentInfoService instrumentInfoService;

  private final EntityJointsValidation entityJointsValidation;

  @PostMapping
  public ResponseEntity<InstrumentInfoDto> saveInstrumentInfo(
      @RequestBody InstrumentInfoDto instrumentInfoDto) {
    return new ResponseEntity<>(instrumentInfoService.saveInstrumentInfo(instrumentInfoDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<InstrumentInfoDto>> getInstrumentsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "companyId", required = false) Long companyId) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(instrumentInfoService.getInstrumentInfoPage(companyId, specificationConfig, pageRequest), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{instrumentInfoId}")
  public ResponseEntity<Void> deleteInstrumentInfo(@PathVariable Long instrumentInfoId) {
    instrumentInfoService.deleteInstrumentInfo(instrumentInfoId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/check-entity-joints/{instrumentInfoId}")
  public ResponseEntity<EntityJointsValidationResult> verifyInstrumentInfoIdDeleteValidity(
      @PathVariable Long instrumentInfoId) {
    return new ResponseEntity<>(entityJointsValidation.checkEntityJoints(InstrumentInfo.class, instrumentInfoId), HttpStatus.OK);

  }

  @GetMapping(value = "/company/{id}")
  public ResponseEntity<List<InstrumentDetailsDto>> getInstrumentsByCompanyID(@PathVariable Long id) {
    return new ResponseEntity<>(instrumentInfoService.getInstrumentsByCompanyID(id), HttpStatus.OK);
  }

}
