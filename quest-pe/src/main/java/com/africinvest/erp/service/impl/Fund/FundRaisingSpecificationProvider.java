package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.FundRaisingSpecification;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundRaisingSpecificationProvider implements IFundRaisingSpecificationProvider {

  private final ParameterMapper parameterMapper;
  private final ParameterRepository parameterRepository;
  private final FundRepository fundRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;

  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("fundName.name", "fundName.shortName", "investor.shortName",
          "temperature.value",
          "fundRaisingStatus.value", "source.firstName", "source.lastName"));

  @Override
  public FundRaisingSpecification getFundRaisingSpecification(
      FundRaisingFilterDto filter, SpecificationConfig specificationConfig) {

    List<Long> funds = new ArrayList<>();
    List<Long> investors = new ArrayList<>();
    List<Long> investorVehicles = new ArrayList<>();
    List<Parameter> status = new ArrayList<>();
    List<Parameter> temperature = new ArrayList<>();

    specificationConfig.setSearchFields(searchFields);

    for (AfricinvestEntityDto dto : filter.getFund()) {
      if (dto.getId() != null) {
        funds.add(dto.getId());
      } else if (dto.getName() != null && !dto.getName().isBlank()) {
        // Resolve fund name to IDs using LIKE search (case-insensitive)
        List<Fund> found = fundRepository.findByWordSearch(dto.getName().trim());
        found.forEach(f -> funds.add(f.getId()));
      }
    }

    for (AfricinvestEntityDto dto : filter.getInvestor()) {
      if (dto.getId() != null) {
        investors.add(dto.getId());
      } else if (dto.getName() != null && !dto.getName().isBlank()) {
        // Resolve investor name to IDs using LIKE search
        List<Investor> found = investorRepository.findParcialByWordSearch(
            dto.getName().trim(), PageRequest.of(0, 100));
        found.forEach(i -> investors.add(i.getId()));
      }
    }

    for (InvestorVehicleDto dto : filter.getInvestorVehicle()) {
      if (dto.getId() != null) {
        investorVehicles.add(dto.getId());
      } else if (dto.getName() != null && !dto.getName().isBlank()) {
        // Resolve vehicle name to IDs using case-insensitive LIKE search
        List<InvestorVehicle> found = investorVehicleRepository
            .findByNameContainingIgnoreCase(dto.getName().trim());
        found.forEach(v -> investorVehicles.add(v.getId()));
      }
    }

    for (ParameterDto dto : filter.getFundRaisingStatus()) {
      if (dto.getId() != null) {
        status.add(parameterMapper.parameterDtoToParameter(dto));
      } else if (dto.getValue() != null && !dto.getValue().isBlank()) {
        // Resolve status value to Parameter (case-insensitive)
        resolveParameterByValue(dto.getValue().trim(), ParameterTypeEnum.FUND_RAISING_STATUS, status);
      }
    }

    for (ParameterDto dto : filter.getTemperature()) {
      if (dto.getId() != null) {
        temperature.add(parameterMapper.parameterDtoToParameter(dto));
      } else if (dto.getValue() != null && !dto.getValue().isBlank()) {
        // Resolve temperature value to Parameter (case-insensitive)
        resolveParameterByValue(dto.getValue().trim(), ParameterTypeEnum.HOT_DEAL, temperature);
      }
    }

    return new FundRaisingSpecification(funds, status, investors, investorVehicles, temperature);
  }

  /**
   * Resolves a string value to a Parameter by looking up all active parameters of the given type
   * and matching case-insensitively. Adds matched parameters to the result list.
   */
  private void resolveParameterByValue(String value, ParameterTypeEnum type, List<Parameter> result) {
    List<Parameter> allParams = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(type);
    allParams.stream()
        .filter(p -> p.getValue() != null && p.getValue().equalsIgnoreCase(value))
        .forEach(result::add);
  }
}
