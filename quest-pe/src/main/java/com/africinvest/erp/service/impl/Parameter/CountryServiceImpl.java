package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.CountryMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.CountryName;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.service.Parameter.ICountrySearch;
import com.africinvest.erp.service.Parameter.ICountryService;
import com.africinvest.utils.CollectionUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@EnableAsync
public class CountryServiceImpl implements ICountryService {

  private final ICountrySearch countrySearch;

  private final LocationRepository locationRepository;

  private final LocationMapper locationMapper;

  private final InvestorRepository investorRepository;

  private final CountryRepository countryRepository;
  private final CountryMapper countryMapper;

  @Override
  public List<CountryName> getRegionSubregionCountry(String word) throws InterruptedException {
    List<CountryName> result = new ArrayList<>();

    CountrySearchThread countryThread = new CountrySearchThread(word, countrySearch);
    Thread countries = new Thread(countryThread);
    countries.start();

    countries.join();

    result.addAll(countryThread.getResult());

    return result;
  }

  @Override
  public List<LocationDto> getCountries() {
    List<Location> countries = CollectionUtils
        .toList(locationRepository.findAllById(investorRepository.findCountries()));
    List<LocationDto> countriesDto = new ArrayList<>();
    for (Location location : countries) {
      countriesDto.add(locationMapper.locationToLocationDto(location));
    }
    return countriesDto;
  }

  @Override
  public List<LocationDto> getAllCountries() {
    List<Country> countries = CollectionUtils.toList(countryRepository.findAllActiveSortedByName());
    List<LocationDto> countriesDto = new ArrayList<>();
    for (Country country : countries) {
      if (country.getName() != null) {
        countriesDto.add(locationMapper.locationToLocationDto(country));
      }
    }
    return countriesDto;
  }

  @Override
  public List<CountryDto> getActiveCountries() {
    List<CountryDto> countriesDto = new ArrayList<>();
    List<Country> countries = countryRepository.findAllActive();
    Iterator<Country> iterator = countries.iterator();
    Country country;
    while (iterator.hasNext()) {
      country = iterator.next();
      countriesDto.add(countryMapper.countryToCountryDto(country));
    }
    return countriesDto;
  }

  public List<String> getAllActiveCountries() {
    return countryRepository.findAllActiveSortedByName()
            .stream()
            .map(c -> c.getName())
            .filter(n -> n != null && !n.isBlank())
            .toList();
  }
}
