package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.InvestmentTimelineDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.views.InvestmentEntityView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class})

public interface InvestmentEntityMapper {

  @Mapping(target = "id", ignore = true)
  InvestmentEntity updateInvestment(@MappingTarget InvestmentEntity investmentEntityToBeUpdated, InvestmentEntity investmentEntity);

  InvestmentEntityDto investmentEntityToInvestmentEntityDto(InvestmentEntity investmentEntity);

  InvestmentEntity investmentEntityDtoToInvestmentEntity(InvestmentEntityDto investmentEntityDto);

  InvestmentEntity investmentEntityViewToInvestmentEntity(InvestmentEntityView investmentEntityDto);

  InvestmentTimelineDTO CompanyKeyDateDtotoInvestmentTimelineDto (CompanyKeyDateDto timeline) ;


  @Mapping(target = "keyParameterValue", source = "companyKeyParameter.value")
  @Mapping(target = "yearDate",          source = "companyKeyParameter.yearDate")
  List<InvestmentTimelineDTO> CompanyKeyDateListDtotoInvestmentTimelineListDto (List<CompanyKeyDateDto> timeline) ;

}



