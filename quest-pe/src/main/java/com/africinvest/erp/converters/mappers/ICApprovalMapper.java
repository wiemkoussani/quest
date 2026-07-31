package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.deal.SubIcApproval;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.SubIcApprovalDto;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.util.Collections;
import java.util.Comparator;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, FundMapper.class})

public abstract class ICApprovalMapper {

  private static Comparator<ParameterDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Autowired
  ParameterRepository parameterRepository;


  @Mapping(target = "subInstrumentType", ignore = true)
  public abstract ICApprovalInstrumentType icApprovalInstrumentTypeDtoToICApprovalInstrumentType(
      ICApprovalInstrumentTypeDto icApprovalInstrumentTypeDto);


  public abstract ICApprovalInstrumentTypeDto icApprovalInstrumentTypeToICApprovalInstrumentTypeDto(
      ICApprovalInstrumentType icApprovalInstrumentType);

  @AfterMapping
  void icApprovalInstrumentTypeToICApprovalInstrumentTypeDtoAfterMapping(
      @MappingTarget ICApprovalInstrumentTypeDto dto) {
    Collections.sort(dto.getSubInstrumentType(), paramComparator);
  }


  public abstract IcApprovalDto icApprovalToIcApprovalDto(IcApproval icApproval);


  public abstract IcApproval icApprovalDtoToIcApproval(IcApprovalDto icApprovalDto);


  @Mapping(target = "icApprovalInstrumentType", ignore = true)
  public abstract SubIcApprovalDto subIcApprovalToSubIcApprovalDto(SubIcApproval subIcApproval);


  @Mapping(target = "icApprovalInstrumentType", ignore = true)
  public abstract SubIcApproval subIcApprovalDtoToSubIcApproval(SubIcApprovalDto subIcApprovalDto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "dealOpportunity", ignore = true)
  @Mapping(target = "icApprovalInstrumentType", ignore = true)
  public abstract void updateExistingIcApproval(@MappingTarget IcApproval icApprovalToUpdate, IcApproval icApproval);
}
