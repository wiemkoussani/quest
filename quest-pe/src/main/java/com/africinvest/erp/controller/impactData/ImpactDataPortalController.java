package com.africinvest.erp.controller.impactData;

import com.africinvest.erp.dto.impactData.ImpactPortalDto;
import com.africinvest.erp.service.impactData.IImpactDataPortfolioPortalService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/impacts/portal")
public class ImpactDataPortalController {

  private final IImpactDataPortfolioPortalService impactDataPortfolioPortalService;


  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<ImpactPortalDto>> getPortalImpacts(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        impactDataPortfolioPortalService.getImpacts(dealId),
        HttpStatus.OK);
  }

  @GetMapping(value = "/inv-portal/{dealId}")
  public ResponseEntity<List<ImpactPortalDto>> getInvestorPortalImpacts(@PathVariable Long dealId) {
    return new ResponseEntity<>(
        impactDataPortfolioPortalService.getImpacts(dealId),
        HttpStatus.OK);
  }
}
