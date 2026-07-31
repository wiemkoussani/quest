package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.MetricOperation;
import com.africinvest.erp.agentic.model.deal.DealMetricInfoModelDTO;
import com.africinvest.erp.dto.userManagement.MetricOperationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})
public interface MetricOperationMapper {

  MetricOperation metricOperationDtoToMetricOperation(MetricOperationDto metricOperationDto);

  MetricOperationDto metricOperationToMetricOperationDto(MetricOperation metricOperation);

  Set<MetricOperationDto> metricOperationSetToMetricOperationDtoSet(Set<MetricOperation> metricOperation);

  Set<MetricOperation> metricOperationDtoSetToMetricOperationSet(Set<MetricOperationDto> metricOperationDto);

  @Mapping(target = "dealCurrency", source = "currency.name")
  @Mapping(target = "companyCurrency", source = "company.currency.name")
  @Mapping(target = "firstFundCurrency", source = "firstInvestment.investmentEntity.currency.name")
  @Mapping(target = "secondFundCurrency", source = "secondInvestment.investmentEntity.currency.name")
  @Mapping(target = "companyClosingDate", source = "company.closingDate")
  DealMetricInfoModelDTO dealToDealMetricInfoModelDTO(Deal deal);

}
