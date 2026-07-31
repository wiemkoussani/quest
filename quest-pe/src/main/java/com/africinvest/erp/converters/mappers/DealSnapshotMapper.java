package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.deal.DealSnapshotDto;
import java.util.List;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {CompanyMapper.class, WorkflowDefinitionMapper.class,
    ParameterMapper.class, LocationMapper.class, CurrencyMapper.class, WorkflowDefinitionMapper.class, GICSMapper.class})

public interface DealSnapshotMapper {
  @Mapping(target = "dealName", source = "dealShortName")
  @Mapping(target = "companyName", source = "company")
  @Mapping(target = "sector", source = "company.africinvestSector")
  @Mapping(target = "countryHQ", source = "company.fullAddress.country")
  @Mapping(target = "businessDescription", source = "company.businessDescription")
  @Mapping(target = "fundInvestmentSize", source = "firstInvestment.investmentSize")
  @Mapping(target = "workflowDefinition", source = "dynamicLifeCycle.workflowDefinition")
  @Mapping(target = "currentStatus", source = "dynamicLifeCycle.workflowInstance.currentStatus.label")
  @Mapping(target = "investmentType", source = "investmentTypeParameter")
  @Mapping(target = "companyDescription", source = "company.description")
  @Mapping(target = "sectors", source = "company.companySector")
  @Mapping(target = "fundId", source = "firstInvestment.investmentEntity.id")
  DealSnapshotDto dealToDealSnapshotDto(Deal deal);

  @Mapping(target = "investmentType", ignore = true)
  Deal dealSnapShotDtoToDeal(DealSnapshotDto dealSnapshotDto);

  List<DealSnapshotDto> dealListToDealSnapshotDtoList(List<Deal> dealList);

}
