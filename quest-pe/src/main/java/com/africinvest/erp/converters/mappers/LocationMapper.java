package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.LocationParticipation;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.views.LocationView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class)

public abstract class LocationMapper {

  @Autowired
  LocationRepository locationRepository;


  @Mapping(target = "genericName", source = "name")
  public abstract Location locationDtoToLocation(LocationDto locationDto);


  public LocationDto locationToLocationDto(Location location) {
    if (location == null) {
      return null;
    }
    LocationDto locationDto = new LocationDto();
    if (location.getId() != null) {
      locationDto.setId(location.getId());
    }
    if (location instanceof Region region) {
      locationDto.setName(region.getName() != null ? region.getName() : location.getGenericName());
    }

    if (location instanceof SubRegion region) {
      SubRegion sr = region;
      locationDto.setName(sr.getName() != null ? sr.getName() : sr.getGenericName());
      locationDto.setParent(locationToLocationDto(sr.getRegion()));
    }
    if (location instanceof Country country) {
      locationDto.setName(country.getName() != null ? country.getName() : country.getGenericName());
      locationDto.setParent(locationToLocationDto(country.getSubRegion()));
      locationDto.setLongitude(country.getLongitude());
      locationDto.setLatitude(country.getLatitude());
    }

    if (location instanceof Governorate govr) {
      locationDto.setName(govr.getName() != null ? govr.getName() : govr.getGenericName());
      locationDto.setParent(locationToLocationDto(govr.getCountry()));
      locationDto.setLongitude(govr.getLongitude());
      locationDto.setLatitude(govr.getLatitude());
    }

    if (location instanceof Delegation delegation) {
      locationDto.setName(delegation.getName() != null ? delegation.getName() : delegation.getGenericName());
      locationDto.setParent(locationToLocationDto(delegation.getGovernorate()));
      locationDto.setLongitude(delegation.getLongitude());
      locationDto.setLatitude(delegation.getLatitude());
      locationDto.setRegionalDevelopmentArea(delegation.isRegionalDevelopmentArea());
    }
    return locationDto;
  }


  @Mapping(target = "location", source = "locationDto")
  public abstract LocationParticipation locationParticipationDtoToLocationParticipation(
      LocationParticipationDto locationParticipationDto);


  @Mapping(target = "locationDto", source = "location.id", qualifiedByName = "getLocationDtoById")
  public abstract LocationParticipationDto locationParticipationToLocationParticipationDto(
      LocationParticipation locationParticipation);


  @Named("getLocationDtoById")
  protected LocationDto getLocationDtoById(Long id) {
    return locationToLocationDto(locationRepository.findById(id).orElse(null));
  }

  public abstract Location locationViewToLocation(
      LocationView locationView);
}
