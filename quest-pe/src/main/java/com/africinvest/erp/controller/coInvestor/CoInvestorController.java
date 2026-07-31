package com.africinvest.erp.controller.coInvestor;

import com.africinvest.erp.service.coInvestor.ICoInvestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/co-investors")
public class CoInvestorController {

  private final ICoInvestorService coInvestorService;

  @DeleteMapping(value = "/{coInvestorId}")
  public void deleteCoInvestor(@PathVariable Long coInvestorId) {
    coInvestorService.deleteCoInvestor(coInvestorId);
  }
}
