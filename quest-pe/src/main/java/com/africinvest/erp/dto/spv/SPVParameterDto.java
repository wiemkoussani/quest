package com.africinvest.erp.dto.spv;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SPVParameterDto {

  List<RegionDto> regions = new ArrayList<RegionDto>();

  List<CurrencyDto> currencies = new ArrayList<CurrencyDto>();

}
