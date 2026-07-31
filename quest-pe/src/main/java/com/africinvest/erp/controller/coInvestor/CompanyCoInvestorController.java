package com.africinvest.erp.controller.coInvestor;

import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.service.Company.ICompanyCoInvestorService;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/co-investors")
public class CompanyCoInvestorController {

  private final ICompanyCoInvestorService companyCoInvestorService;


  @PostMapping(value = "/{companyId}")
  public ResponseEntity<CoInvestorDto> saveCoInvestor(@PathVariable Long companyId,
      @RequestBody CoInvestorDto coInvestor) {

    return new ResponseEntity<>(
          companyCoInvestorService.saveCoInvestorByCompany(companyId, coInvestor),
          HttpStatus.CREATED);

  }

  @GetMapping(value = "/{companyId}/revision/{revisionId}")
  public ResponseEntity<Set<CoInvestorDto>> getCoInvestorsList(@PathVariable Long companyId,
      @PathVariable Integer revisionId) {

    return new ResponseEntity<>(
          companyCoInvestorService.getCoInvestorsListByCompany(companyId, revisionId),
          HttpStatus.OK);

  }

  @GetMapping(value = "/{companyId}/{revisionNumber}")
  public ResponseEntity<List<CoInvestorDto>> getDeletedCoInvestorsList(@PathVariable Long companyId,
      @PathVariable Integer revisionNumber) {
    return new ResponseEntity<>(
            companyCoInvestorService.getDeletedCompanyCoInvestors(companyId, revisionNumber), HttpStatus.OK);
  }


}
