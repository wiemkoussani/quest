package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.SubRegion;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.SubRegionRepository;
import com.africinvest.erp.service.Parameter.ISubRegionService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubRegionServiceImpl implements ISubRegionService {

  final SubRegionRepository subRegionRepo;

  final CountryRepository countryRepo;

  @Override
  public void deleteSubRegions(List<Long> list) {
    List<SubRegion> subRegion = CollectionUtils.toList(subRegionRepo.findAllById(list));
    List<Long> countries = new ArrayList<>();
    for (SubRegion element : subRegion) {
      if (!element.getCountries().isEmpty()) {
        for (Country country : element.getCountries()) {
          countries.add(country.getId());
        }
        countryRepo.deleteCountries(countries);
      }
    }
    subRegionRepo.deleteSubRegions(list);
  }

}
