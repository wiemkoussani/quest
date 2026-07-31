package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.Deal.IMainDealDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/main-deal-details")
public class MainDealDetailsController {

  private final IMainDealDetailsService mainDealDetailsService;


  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<BasicDealDetailsDto> getMainDealDetailsAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId,
      Principal principal) {
    try {
      ResponseEntity<BasicDealDetailsDto> dealDetails;
      dealDetails = new ResponseEntity<>(
          mainDealDetailsService.getMainDealDetails(dealId, revisionId, principal), HttpStatus.OK);
      return dealDetails;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<BasicDealDetailsDto> getMainDealDetails(@PathVariable Long dealId,
                                                                Principal principal) {
    try {
      ResponseEntity<BasicDealDetailsDto> dealDetails;
      dealDetails = new ResponseEntity<>(
          mainDealDetailsService.getMainDealDetails(dealId, null, principal), HttpStatus.OK);
      return dealDetails;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }
}
