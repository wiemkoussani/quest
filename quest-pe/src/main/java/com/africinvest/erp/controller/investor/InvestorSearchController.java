package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorColumnFilter;
import com.africinvest.erp.dto.investor.InvestorGridDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.service.Investor.IInvestorParametersService;
import com.africinvest.erp.service.Investor.IInvestorSearchService;
import com.africinvest.erp.service.Parameter.ICountryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/investor-search")
public class InvestorSearchController {

  private final IInvestorSearchService investorSearchService;
  private final IInvestorParametersService investorParametersService;
  private final ICountryService countryService;


  @Deprecated
  @GetMapping(value = "/institution-names")
  public ResponseEntity<List<String>> getInvestorInstitutionNames() {
    return new ResponseEntity<>(
        investorSearchService.getInstitutionNames(), HttpStatus.OK);
  }

  @Deprecated
  @GetMapping(value = "/about")
  public ResponseEntity<List<String>> getAbout() {
    return new ResponseEntity<>(
        investorSearchService.getAbout(),
        HttpStatus.OK);
  }

  @Deprecated
  @GetMapping(value = "/address")
  public ResponseEntity<List<String>> getInvestorAddress() {
    return new ResponseEntity<>(
        investorSearchService.getAdress(),
        HttpStatus.OK);
  }

  @Deprecated
  @GetMapping(value = "/categories")
  public ResponseEntity<List<String>> getInvestorCategory() {
    return new ResponseEntity<>(
        investorParametersService.getCategories(), HttpStatus.OK);
  }

  @Deprecated
  @GetMapping(value = "/countries")
  public ResponseEntity<List<LocationDto>> getCountries() {
    return new ResponseEntity<>(
        countryService.getCountries(),
        HttpStatus.OK);
  }

  @Deprecated
  @GetMapping()
  public ResponseEntity<ResultListWrapper<InvestorGridDto>> getInvestorFiltered(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    InvestorColumnFilter filter = new InvestorColumnFilter();
    filter.getInstitutionNames().add("investor Bank");
    filter.getCategories().add("kkkkkk");
    return new ResponseEntity<>(
        investorSearchService.getFilteredInvestors(filter, page), HttpStatus.OK);
  }

}
