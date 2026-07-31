package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.parameter.RegionRepository;
import com.africinvest.erp.repository.parameter.SubRegionRepository;
import com.africinvest.erp.service.Parameter.IRegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Implementation of region service
 */

@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements IRegionService {

  final RegionRepository regionRepo;

  final SubRegionRepository subRegionRepo;

  final OfficeRepository officeRepo;

  final CountryRepository countryRepo;

  private final LocationRepository locationRepo;
  private final CountryMapper countryMapper;
  private final DelegationMapper delegationMapper;
  private final GovernorateMapper governorateMapper;
  private final SubRegionMapper subRegionMapper;
  private final RegionMapper regionMapper;


  @Override
  public List<RegionDto> getAllRegions() {
    List<RegionDto> regions = new ArrayList<>();
    for (Region element : regionRepo.findByActiveTrueOrderBySortRankAsc()) {
      regions.add(regionMapper.regionToRegionDto(element));
    }
    return regions;
  }


  @Override
  @Transactional
  public RegionDto saveRegion(RegionDto region) {
    Region regionDom = regionMapper.regionDtoToRegion(region);
    regionDom = locationRepo.save(regionDom);
    Iterator<SubRegionDto> iteratorSubRegion = region.getSubRegions().iterator();
    SubRegion currentSubRegion;
    while (iteratorSubRegion.hasNext()) {
      SubRegionDto subRegionDto = iteratorSubRegion.next();
      if (subRegionDto.getId() != null) {
        currentSubRegion = subRegionRepo.findById(subRegionDto.getId()).orElseGet(SubRegion::new);
        subRegionMapper.updateSubRegionFromDto(subRegionDto, currentSubRegion);
      } else {
        currentSubRegion = subRegionMapper.subRegionDtoToSubRegion(subRegionDto);
      }
      currentSubRegion.setRegion(regionDom);
      currentSubRegion = locationRepo.save(currentSubRegion);

      Country currentCountry;
      Iterator<CountryDto> iteratorCountry = subRegionDto.getCountries().iterator();
      while (iteratorCountry.hasNext()) {
        CountryDto countryDto = iteratorCountry.next();
        currentCountry = countryMapper.countryDtoToCountry(countryDto);
        currentCountry.setSubRegion(currentSubRegion);
        currentSubRegion.getCountries().add(currentCountry);

        Governorate currentGovernorate;
        Iterator<GovernorateDto> iteratorGovernorate = countryDto.getGovernorates().iterator();
        while (iteratorGovernorate.hasNext()) {
          GovernorateDto governorateDto = iteratorGovernorate.next();
          currentGovernorate = governorateMapper.GovernorateDtoToGovernorate(governorateDto);
          currentGovernorate.setCountry(currentCountry);
          currentCountry.getGovernorates().add(currentGovernorate);

          Delegation currentDelegation;
          Iterator<DelegationDto> iteratorDelegation = governorateDto.getDelegations().iterator();
          while (iteratorDelegation.hasNext()) {
            DelegationDto delegationDto = iteratorDelegation.next();
            currentDelegation = delegationMapper.delegationDtoToDelegation(delegationDto);
            currentDelegation.setGovernorate(currentGovernorate);
            currentGovernorate.getDelegations().add(currentDelegation);
          }
          locationRepo.saveAll(
              currentGovernorate.getDelegations());
        }
        locationRepo.saveAll(
            currentCountry.getGovernorates());
      }
      locationRepo.saveAll(currentSubRegion.getCountries());
      regionDom.getSubRegions().add(currentSubRegion);
    }
    return regionMapper.regionToRegionDto(regionDom);
  }

  @Transactional
  @Override
  public List<RegionModelDTO> getRegionsForModel() {
    List<RegionModelDTO> regionModelDTO = new ArrayList<>();
    List<Region> regions = regionRepo.findByActiveTrueOrderBySortRankAsc();
    Iterator<Region> iterator = regions.iterator();
    Region region;
    while (iterator.hasNext()) {
      region = iterator.next();
      regionModelDTO.add(regionMapper.regionToRegionModelDTO(region));
    }

    return regionModelDTO;

  }

}
