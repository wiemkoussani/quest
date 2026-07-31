package com.africinvest.utils;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.repository.commons.GICSRepository;
import com.africinvest.erp.repository.commons.LocationRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SpecificationUtilsService {

  private final GICSRepository gicsRepository;
  private final LocationRepository locationRepository;

  public List<Long> getSectorFilter(List<Long> sectorIds) {
    List<GICS> sectorDataBase = new ArrayList<>();
    List<Long> sectorFilter = new ArrayList<>();
    Iterable<GICS> sectors = gicsRepository.findAllById(sectorIds);
    for (GICS gics : sectors) {
      if (gics instanceof Sector) {
        Sector sector = (Sector) gics;
        sectorDataBase.addAll(sector.getGroupIdustries());
        for (GroupIndustry group : sector.getGroupIdustries()) {
          sectorDataBase.addAll(group.getIndustries());
          for (Industry industry : group.getIndustries()) {
            sectorDataBase.addAll(industry.getSubIdustries());
          }
        }
      } else if (gics instanceof GroupIndustry) {
        GroupIndustry group = (GroupIndustry) gics;
        sectorDataBase.addAll(group.getIndustries());
        for (Industry industry : group.getIndustries()) {
          sectorDataBase.addAll(industry.getSubIdustries());
        }
      } else if (gics instanceof Industry) {
        Industry industry = (Industry) gics;
        sectorDataBase.addAll(industry.getSubIdustries());
      }
      sectorDataBase.add(gics);
    }
    for (GICS sector : sectorDataBase) {
      sectorFilter.add(sector.getId());
    }
    return sectorFilter;
  }

  public List<Long> getLocationFilter(List<Long> locationIds) {
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    Iterable<Location> locations = locationRepository.findAllById(locationIds);
    for (Location location : locations) {
      if (location instanceof Region) {
        Region region = (Region) location;
        locationDataBase.addAll(region.getSubRegions());
        for (SubRegion subRegion : region.getSubRegions()) {
          locationDataBase.addAll(subRegion.getCountries());
        }
      } else if (location instanceof SubRegion) {
        SubRegion subRegion = (SubRegion) location;
        locationDataBase.addAll(subRegion.getCountries());
      }
      locationDataBase.add(location);
    }
    for (Location location : locationDataBase) {
      locationFilter.add(location.getId());
    }
    return locationFilter;
  }

}
