package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.domain.parameter.FinancialType;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import com.africinvest.erp.repository.parameter.FinancialTypeRepository;
import com.africinvest.erp.service.Parameter.IFinancialTypeSevice;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialTypeServiceImpl implements IFinancialTypeSevice {

  private final FinancialTypeRepository typeRepo;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  @Override
  public List<FinancialTypeDto> getAllFinancialTypes() {
    List<FinancialTypeDto> list = new ArrayList<>();
    for (FinancialType element : typeRepo.findByActiveTrueOrderBySortRankAsc()) {
      list.add(dealCompanyParametersMapper.financialTypeToFinancialTypeDto(element));
    }
    return list;
  }

  @Override
  public FinancialTypeDto saveFinancialType(FinancialTypeDto type) {
    return dealCompanyParametersMapper.financialTypeToFinancialTypeDto(
        typeRepo.save(dealCompanyParametersMapper.financialTypeDtoToFinancialType(type)));
  }

}
