package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.UnitMapper;
import com.africinvest.erp.domain.parameter.Unit;
import com.africinvest.erp.dto.parameter.UnitDto;
import com.africinvest.erp.repository.parameter.UnitRepository;
import com.africinvest.erp.service.Parameter.IUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UnitServiceImpl implements IUnitService {

  private final UnitRepository unitRepository;
  private final UnitMapper unitMapper;

  @Override
  public void deleteUnits(List<Long> ids) {
    unitRepository.deleteUnits(ids);
  }

  @Override
  public List<UnitDto> getUnitList() {
    List<Unit> unitList = this.unitRepository.findAllByOrderBySortRankAsc();
    List<UnitDto> unitDtoList = new ArrayList<>();
    for (Unit unit : unitList) {
      unitDtoList.add(unitMapper.unitToUnitDto(unit));
    }
    return unitDtoList;
  }

  @Override
  public List<UnitDto> getActiveUnitList() {
    List<Unit> unitList = this.unitRepository.findByActiveTrueOrderBySortRank();
    List<UnitDto> unitDtoList = new ArrayList<>();
    for (Unit unit : unitList) {
      unitDtoList.add(unitMapper.unitToUnitDto(unit));
    }
    return unitDtoList;
  }

  @Override
  public void saveUnitList(List<UnitDto> unitDtoList) {
    List<Unit> unitToSave = new ArrayList<>();
    for (UnitDto unitDto : unitDtoList) {
      Unit unit = new Unit();
      unit.setId(unitDto.getId());
      unit.setName(unitDto.getValue());
      unit.setSortRank(unitDto.getSortRank());
      unitToSave.add(unit);
    }
    unitRepository.saveAll(unitToSave);
  }
}
