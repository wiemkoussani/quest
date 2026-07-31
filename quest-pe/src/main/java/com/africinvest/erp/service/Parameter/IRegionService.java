package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.RegionModelDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IRegionService {

  List<RegionDto> getAllRegions();

  RegionDto saveRegion(RegionDto Region);

    @Transactional
    List<RegionModelDTO> getRegionsForModel();
}
