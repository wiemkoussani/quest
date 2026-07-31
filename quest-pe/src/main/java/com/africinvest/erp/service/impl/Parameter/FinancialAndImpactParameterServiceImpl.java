package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.impactData.AccidentIndicator;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.financial.FinancialAndImpactParametersDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.service.Parameter.IFinancialAndImpactParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialAndImpactParameterServiceImpl implements IFinancialAndImpactParameterService {

  private final IParameterService parameterService;

  private final ParameterMapper parameterMapper;

  private final AccidentIndicatorRepository accidentIndicatorRepository;

  private final ImpactDataMapper impactDataMapper;

  private final DealRepository dealRepository;

  private final CompanyRepository companyRepository;

  private final IParameterTypesService parameterTypesService;


  @Override
  @Transactional
  public FinancialAndImpactParametersDto getFinancialAndImpactParameters(Long dealId) {
    FinancialAndImpactParametersDto param = new FinancialAndImpactParametersDto();
    param.setCurrencies(parameterService.getCurrencies());
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Parameter financialSector = deal.getCompany().getFinancialESGSector();
      if (financialSector != null) {
        param.setFinancialSector(parameterMapper.parameterToParameterDto(financialSector));
      }
    }
    param.setFinancialStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_STATUS));
    param.setFinancialType(parameterService.getFinancialType());
    List<AccidentIndicator> indicators = CollectionUtils
        .toList(
            accidentIndicatorRepository.findByDefaultTypeTrueOrderBySortRankAsc());
    for (AccidentIndicator indic : indicators) {
      param.getImpactAccidentIndicators()
          .add(impactDataMapper.accidentIndicatorToAccidentIndicatorDto(indic));
    }

    return param;
  }

  @Override
  @Transactional
  public FinancialAndImpactParametersDto getFinancialAndImpactParametersByCompany(Long companyId) {
    FinancialAndImpactParametersDto param = new FinancialAndImpactParametersDto();
    param.setCurrencies(parameterService.getCurrencies());
    Parameter financialSector = companyRepository.findById(companyId).orElse(null)
        .getFinancialESGSector();
    if (financialSector != null) {
      param.setFinancialSector(parameterMapper.parameterToParameterDto(financialSector));
    }
    param.setFinancialStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_STATUS));
    param.setFinancialType(parameterService.getFinancialType());
    List<AccidentIndicator> indicators = CollectionUtils
        .toList(
            accidentIndicatorRepository.findByDefaultTypeTrueOrderBySortRankAsc());
    for (AccidentIndicator indic : indicators) {
      param.getImpactAccidentIndicators()
          .add(impactDataMapper.accidentIndicatorToAccidentIndicatorDto(indic));
    }

    return param;
  }
}
