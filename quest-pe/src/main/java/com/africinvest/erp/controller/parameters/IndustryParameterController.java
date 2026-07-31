package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.africinvest.erp.service.Parameter.IGroupIndustryService;
import com.africinvest.erp.service.Parameter.IIndustryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class IndustryParameterController {

  private final IGroupIndustryService groupIndustryService;
  private final IIndustryService industryService;


  @PostMapping(value = "group-industries-by-industries")
  public ResponseEntity<List<GroupIndustryDto>> getGroupIndustriesByIndustries(
      @RequestBody List<Long> industriesId) {
    return new ResponseEntity<>(
        groupIndustryService.getGroupIndustriesByIndustries(industriesId), HttpStatus.OK);
  }


  /**** Industry ****/
  @PostMapping(value = "industries-by-sub-industries")
  public ResponseEntity<List<IndustryDto>> getIndustriesBySubIndustries(
      @RequestBody List<Long> subIndustriesIds) {
    return new ResponseEntity<>(
        industryService.getIndustriesBySubIndustries(subIndustriesIds),
        HttpStatus.OK);
  }

}
