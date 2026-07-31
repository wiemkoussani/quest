package com.africinvest.erp.controller.accessRights;


import com.africinvest.erp.dto.accessRights.SharingRuleDto;
import com.africinvest.erp.dto.accessRights.SharingRuleSummaryDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.accessRights.ISharingRuleService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/sharing-rule")
@AllArgsConstructor
public class SharingRuleController {


  private ISharingRuleService sharingRuleService;

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<SharingRuleSummaryDto>> getSharingRuleDtoPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "moduleName", required = false, defaultValue = "") String moduleName,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    return new ResponseEntity<>(
        sharingRuleService.getSharingRuleSummaryDtoPage(page, itemPerPage, moduleName, searchTerm),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{sharingRuleId}")
  public void deleteSharingRule(@PathVariable Long sharingRuleId) {
    sharingRuleService.deleteSharingRule(sharingRuleId);
  }

  @GetMapping(value = "/{sharingRuleId}")
  public ResponseEntity<SharingRuleDto> getSharingRule(@PathVariable Long sharingRuleId) {
    return new ResponseEntity<>(sharingRuleService.getSharingRuleDtoById(sharingRuleId),
        HttpStatus.CREATED);
  }


  @PostMapping()
  public ResponseEntity<SharingRuleDto> saveSharingRule(
      @RequestBody SharingRuleDto sharingRuleDto) {
    return new ResponseEntity<>(sharingRuleService.saveSharingRule(sharingRuleDto),
        HttpStatus.CREATED);

  }
}
