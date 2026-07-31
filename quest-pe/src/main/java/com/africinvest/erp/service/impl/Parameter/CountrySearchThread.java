package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.dto.parameter.CountryName;
import com.africinvest.erp.service.Parameter.ICountrySearch;

import java.util.ArrayList;
import java.util.List;

public class CountrySearchThread implements Runnable {

  private String word;

  private List<CountryName> result = new ArrayList<>();

  private ICountrySearch countrySearch;

  public CountrySearchThread(String word, ICountrySearch countrySearch) {
    this.word = word;
    this.countrySearch = countrySearch;
  }

  @Override
  public void run() {
    result.addAll(countrySearch.getRegionSubregionCountry(word));
  }

  public List<CountryName> getResult() {
    return result;
  }

}
