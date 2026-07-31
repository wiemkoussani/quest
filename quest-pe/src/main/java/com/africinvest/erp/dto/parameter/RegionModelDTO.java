package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Region;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RegionModelDTO{

    private String name;
    private List<SubRegionModelDTO> subRegions;

}

