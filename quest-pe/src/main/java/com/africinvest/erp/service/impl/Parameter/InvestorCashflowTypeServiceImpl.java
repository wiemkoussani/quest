package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.InvestorCashflowTypeMapper;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.repository.parameter.InvestorCashflowTypeRepository;
import com.africinvest.erp.service.Parameter.IInvestorCashflowTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestorCashflowTypeServiceImpl implements IInvestorCashflowTypeService {

  final InvestorCashflowTypeRepository investorCashflowTypeRepository;

  final InvestorCashflowTypeMapper investorCashflowTypeMapper;

  @Override
  public List<InvestorCashflowTypeDto> getAllInvestorCashflowTypes() {
    List<InvestorCashflowTypeDto> list = new ArrayList<>();
    for (InvestorCashflowType element : investorCashflowTypeRepository.findByActiveTrueOrderBySortRankAsc()) {
      list.add(investorCashflowTypeMapper.investorCashflowTypeToInvestorCashflowTypeDto(element));
    }
    return list;
  }

  private List<InvestorCashflowTypeDto> getInvestorCashflowTypesByType(
      InvestorCashflowTypeEnum type) {
    List<InvestorCashflowTypeDto> list = new ArrayList<>();
    for (InvestorCashflowType element : investorCashflowTypeRepository
        .findByActiveTrueAndTypeOrderBySortRankAsc(type)) {
      list.add(investorCashflowTypeMapper.investorCashflowTypeToInvestorCashflowTypeDto(element));
    }
    return list;
  }

  @Override
  public InvestorCashflowTypeDto saveInvestorCashflowType(InvestorCashflowTypeDto cfType) {
    InvestorCashflowType investorCfType;
    investorCfType = investorCashflowTypeRepository
        .save(investorCashflowTypeMapper.investorCashflowTypeDtoToInvestorCashflowType(cfType));
    return investorCashflowTypeMapper.investorCashflowTypeToInvestorCashflowTypeDto(investorCfType);
  }

  @Override
  public List<InvestorCashflowTypeDto> getInvestorCashflowTypes() {
    List<InvestorCashflowTypeDto> dtos = new ArrayList<>();
    dtos.addAll(getInvestorCashflowTypesByType(InvestorCashflowTypeEnum.CAPITAL_CALL));
    dtos.addAll(getInvestorCashflowTypesByType(InvestorCashflowTypeEnum.DISTRIBUTION));
    dtos.addAll(
        getInvestorCashflowTypesByType(InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS));
    return dtos;
  }

}
