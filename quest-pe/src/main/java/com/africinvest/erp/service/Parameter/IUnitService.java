package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.UnitDto;
import java.util.List;

public interface IUnitService {

  void deleteUnits(List<Long> ids);

  List<UnitDto> getUnitList();

  List<UnitDto> getActiveUnitList();

  void saveUnitList(List<UnitDto> unitDtoList);
}
