package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.CountryName;
import java.util.List;

public interface ICountryService {

  public List<CountryName> getRegionSubregionCountry(String word) throws InterruptedException;

  public List<LocationDto> getCountries();

  public List<LocationDto> getAllCountries();

    List<CountryDto> getActiveCountries();

  List<String> getAllActiveCountries() ;
}
