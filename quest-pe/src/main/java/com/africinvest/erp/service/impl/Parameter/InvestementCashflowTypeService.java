package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.service.Parameter.IInvestementCashflowTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestementCashflowTypeService implements IInvestementCashflowTypeService {

  final InvestementCashflowTypeRepository investementCashflowTypeRepo;
  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;

  @Override
  public List<InvestementCashflowTypeDto> getAllInvestementCashflowTypes() {
    List<InvestementCashflowTypeDto> list = new ArrayList<>();
    for (InvestementCashflowType element : investementCashflowTypeRepo.findByActiveTrueOrderBySortRankAsc()) {
      list.add(investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
          element));
    }
    return list;
  }

  @Override
  public InvestementCashflowTypeDto saveInvestementCashflowType(InvestementCashflowTypeDto invest) {
    InvestementCashflowType investement;
    investement = investementCashflowTypeRepo
        .save(investementCashflowTypeMapper.investementCashflowTypeDtoToInvestementCashflowType(
            invest));
    return investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
        investement);
  }

}
