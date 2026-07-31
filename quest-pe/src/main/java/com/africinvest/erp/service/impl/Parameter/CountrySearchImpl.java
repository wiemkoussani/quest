package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Region;
import com.africinvest.erp.domain.parameter.SubRegion;
import com.africinvest.erp.dto.parameter.CountryName;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.RegionRepository;
import com.africinvest.erp.repository.parameter.SubRegionRepository;
import com.africinvest.erp.service.Parameter.ICountrySearch;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@EnableAsync
public class CountrySearchImpl implements ICountrySearch {

  private final CountryRepository countryRepository;

  private final SubRegionRepository subRegionRepository;

  private final RegionRepository regionRepository;

  @Override
  public List<CountryName> getRegionSubregionCountry(String word) {

    List<CountryName> result = new ArrayList<>();
    List<Country> countries;
    List<SubRegion> subRegions;
    List<Region> regions;

    countries = countryRepository.findByWordSearch(word);
    subRegions = subRegionRepository.findByWordSearch(word);
    regions = regionRepository.findByWordSearch(word);

    for (Country c : countries) {
      CountryName country = new CountryName();
      country.setId(c.getId());
      country.setName(c.getName());
      result.add(country);
    }
    for (SubRegion sr : subRegions) {
      CountryName subRegion = new CountryName();
      subRegion.setId(sr.getId());
      subRegion.setName(sr.getName());
      result.add(subRegion);
    }
    for (Region r : regions) {
      CountryName region = new CountryName();
      region.setId(r.getId());
      region.setName(r.getName());
      result.add(region);
    }

    return result;
  }


}
