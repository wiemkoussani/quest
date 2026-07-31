package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CountryName;
import com.africinvest.erp.service.Parameter.ICountryService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp")
public class LocationController {

  private final ICountryService countryService;

  @PostMapping(value = "/countries")
  public ResponseEntity<List<LocationDto>> getCountries() {
    return new ResponseEntity<>(
        countryService.getAllCountries(), HttpStatus.OK);

  }

  @GetMapping(value = "/region-subregion-countries")
  public List<CountryName> getRegionSubregionCountryList(
      @RequestParam(name = "word", required = true) final String word) {
    try {
      return countryService.getRegionSubregionCountry(word);
    } catch (InterruptedException e) {
      return new ArrayList<>();
    }
  }
}
