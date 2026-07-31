package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.DealDynamicParameter;
import com.africinvest.erp.domain.deal.KeyFigures;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.FinancialType;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.deal.DealDynamicParameterDto;
import com.africinvest.erp.dto.deal.KeyFiguresDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.views.OfficeView;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, WorkflowDefinitionMapper.class})

public interface DealCompanyParametersMapper {


  FinancialType financialTypeDtoToFinancialType(FinancialTypeDto dto);


  FinancialTypeDto financialTypeToFinancialTypeDto(FinancialType type);


  @Mapping(target = "deal", ignore = true)
  MainTermDto mainTermToMainTermDto(MainTerm mainTerm);


  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "dealOpportunity", ignore = true)
  MainTerm mainTermDtoToMainTerm(MainTermDto dto);


  @Mapping(target = "company", ignore = true)
  CompanyKeyDate companyKeyDateDtoToCompanyKeyDate(CompanyKeyDateDto dto);


  @Mapping(target = "company", ignore = true)
  CompanyKeyDateDto companyKeyDateToCompanyKeyDateDto(CompanyKeyDate companyKeyDate);


  CompanyKeyDateParameter companyKeyDateParameterDtoToCompanyKeyDateParameter(
      CompanyKeyDateParameterDto dto);


  CompanyKeyDateParameterDto companyKeyDateParameterToCompanyKeyDateParameterDto(
      CompanyKeyDateParameter companyKeyDate);


  @Mapping(target = "deal", ignore = true)
  KeyFiguresDto keyFiguresToKeyFiguresDto(KeyFigures keyFigures);


  @Mapping(target = "deal", ignore = true)
  KeyFigures keyFiguresDtoToKeyFigures(KeyFiguresDto dto);


  OfficeDto officeToOfficeDto(Office office);

  Office officeViewToOffice(OfficeView officeView);

  Office officeDtoToOffice(OfficeDto officeDto);

  List<Office> officeDtoListToOfficeList(List<OfficeDto> officesDto);

  @Mapping(target = "deal", ignore = true)
  DealDynamicParameter dealDynamicParameterDtoToDealDynamicParameter(
      DealDynamicParameterDto dto);


  @Mapping(target = "deal", ignore = true)
  DealDynamicParameterDto dealDynamicParameterToDealDynamicParameterDto(
      DealDynamicParameter dealDynamicParameter);


  @Named("copyMainterm")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "dealOpportunity", ignore = true)
  MainTerm copyMainterm(MainTerm mainTerm);

}
