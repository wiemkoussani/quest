package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.ImpactDataModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.impactData.*;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.impactData.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CompanyMapper.class, ParameterMapper.class,
    CurrencyMapper.class})
public interface ImpactDataMapper {


  ImpactDataDto impactDataToImpactDataDto(ImpactData impactData);


  @Mapping(target = "impactAccidents", ignore = true)
  ImpactData impactDataDtoToImpactData(ImpactDataDto impactDataDto);


  ImpactInsuranceDto impactInsuranceToImpactInsuranceDto(ImpactInsurance impactInsurance);


  ImpactInsurance impactInsuranceDtoToImpactInsurance(ImpactInsuranceDto impactInsuranceDto);


  ImpactBankingDto impactBankingToImpactBankingDto(ImpactBanking impactBanking);


  ImpactBanking impactBankingDtooImpactBanking(ImpactBankingDto impactBankingDto);


  ImpactClassicDto impactClassicToImpactClassicDto(ImpactClassic impactClassic);


  ImpactClassic impactClassicDtoToImpactClassic(ImpactClassicDto impactClassicDto);


  ImpactDataIndicatorDto impactDataIndicatorToImpactDataIndicatorDto(
      ImpactDataIndicator impactDataIndicator);


  ImpactDataIndicator impactDataIndicatorDtoToImpactDataIndicator(
      ImpactDataIndicatorDto impactDataIndicatorDto);


  ImpactDataIndicatorValue impactDataIndicatorValueDtoToImpactDataIndicatorValue(
      ImpactDataIndicatorValueDto impactDataIndicatorValueDto);


  ImpactDataIndicatorValueDto impactDataIndicatorValueToImpactDataIndicatorValueDto(
      ImpactDataIndicatorValue impactDataIndicatorValue);


  AccidentIndicator accidentIndicatorDtoToAccidentIndicator(
      AccidentIndicatorDto accidentIndicatorDto);


  AccidentIndicatorDto accidentIndicatorToAccidentIndicatorDto(AccidentIndicator accidentIndicator);


  ImpactAccidents impactAccidentsDtoToImpactAccidents(ImpactAccidentsDto impactAccidentsDto);


  ImpactAccidentsDto impactAccidentsToImpactAccidentsDto(ImpactAccidents impactAccidents);


  @Mapping(target = "value", source = "accidentType")
  ParameterDto accidentIndicatorToParameterDto(AccidentIndicator accidentIndicator);


  @Mapping(target = "accidentType", source = "value")
  @Mapping(target = "defaultType", source = "active")
  AccidentIndicator parameterDtoToAccidentIndicator(ParameterDto parameterDto);

  @Mapping(target="id" , ignore=true)
  ImpactDataDto ImpactDataToImpactDataNoId(ImpactDataDto impactDataDto) ;

  List<ImpactDataDto> ImpactDataListToImpactDataNoIdList(List<ImpactDataDto> impactDataDtoList);

  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "financialSector", source = "financialSector.value")
  @Mapping(target = "entryOrExit", source = "entryOrExit")
  @Mapping(target = "year", source = "year")
  @Mapping(target = "indicators", source = "otherIndicators")
  @Mapping(target = "accidents", source = "impactAccidents")
  ImpactDataModelDTO toImpactDataModelDto(ImpactData impactData);

  @Mapping(target = "name", source = "indicator.name")
  @Mapping(target = "value", source = "value")
  ImpactIndicatorModelDto toImpactIndicatorModelDto(ImpactDataIndicatorValue indicatorValue);

  @Mapping(target = "accidentType", source = "indicator.accidentType")
  @Mapping(target = "comment", source = "comment")
  @Mapping(target = "numberOfAccident", source = "numberOfAccident")
  ImpactAccidentModelDto toImpactAccidentModelDto(ImpactAccidents accident);
}
