package com.africinvest.erp.controller.spv;

import com.africinvest.erp.service.spv.ISPVShareholdingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/shareholding")
public class SPVShareholdingController {

  private final ISPVShareholdingService spvShareholdingService;


  @DeleteMapping(value = "/{shareholdingId}")
  public void deleteShareholding(@PathVariable Long shareholdingId) {
    spvShareholdingService.deleteShareholding(shareholdingId);
  }


}
