package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.service.Deal.IDealDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-details")
public class DealDetailsController {

  private final IDealDetailsService dealDetailsService;


  @GetMapping()
  public ResponseEntity<DealDetailsDto> getDealDetails(@RequestParam(name = "id", required = true) Long id,
                                                       Principal principal) {
    return new ResponseEntity<>(dealDetailsService.getDealDetails(id, principal), HttpStatus.OK);

  }

  @PostMapping()
  public ResponseEntity<DealDetailsDto> postDealDetails(
      @RequestParam(name = "id", required = true) Long id, @RequestBody DealDetailsDto deal) {

    DealDetailsDto dto = dealDetailsService.saveDealDetails(deal);

    return new ResponseEntity<>(dto, HttpStatus.OK);

  }


}
