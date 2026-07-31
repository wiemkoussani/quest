package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.CountryName;
import java.util.List;

public interface ICountrySearch {

  public List<CountryName> getRegionSubregionCountry(String word);
}
