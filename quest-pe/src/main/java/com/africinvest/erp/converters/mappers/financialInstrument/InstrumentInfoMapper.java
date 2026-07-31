package com.africinvest.erp.converters.mappers.financialInstrument;

import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.financialInstrument.*;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.NominalValue;
import com.africinvest.erp.dto.financialInstrument.*;

import java.util.List;

import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class, CompanyMapper.class, CurrencyMapper.class,
    StandardCharacteristicMapper.class})
public interface InstrumentInfoMapper {

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  InstrumentInfoDto instrumentInfoToInstrumentInfoDto(InstrumentInfo instrumentInfo);


  @Named("toInstrumentInfoModelDto")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "permissionLevel", ignore = true)
  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  InstrumentInfoDto instrumentInfoToInstrumentInfoModelDto(InstrumentInfo instrumentInfo);

  @Mapping(target = "companyName",   source = "company.name")
  @Mapping(target = "currencyName",  source = "currency.name")
  @Mapping(target = "issueDate",     source = "issueDate")
  @Mapping(target = "name",          source = "name")
  @Mapping(target = "instrumentType",source = "instrumentType")
  @Mapping(target = "shortCode",     source = "shortCode")
  @Mapping(target = "comment",       source = "comment")
  InstrumentModelDTO instrumentInfoToInstrumentModelDto(InstrumentInfo instrumentInfo);

    InstrumentInfoLiteDto instrumentInfoToInstrumentInfoLiteDto(InstrumentInfo instrumentInfo);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  InstrumentInfo instrumentInfoDtoToInstrumentInfo(InstrumentInfoDto instrumentInfoDto);


  InstrumentInfo instrumentInfoLiteDtoToInstrumentInfo(InstrumentInfoLiteDto instrumentInfoDto);


  InstrumentInfo instrumentInfoModelDTOToInstrumentInfo(InstrumentInfoModelDTO instrumentInfoModelDTO);
  InstrumentInfoModelDTO instrumentInfoToInstrumentInfoModelDTO(InstrumentInfo instrumentInfo);



  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  ActionInstrument instrumentInfoDtoToActionInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  BondInstrument instrumentInfoDtoToBondInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  GrantInstrument instrumentInfoDtoToGrantInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  InvestVehicleActionInstrument instrumentInfoDtoToInvestVehicleActionInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  LoanInstrument instrumentInfoDtoToLoanInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  ObligationInstrument instrumentInfoDtoToObligationInstrument(InstrumentInfoDto instrumentInfoDto);

  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  OffBalanceSheetInstrument instrumentInfoDtoToOffBalanceSheetInstrument(InstrumentInfoDto instrumentInfoDto);

  @Named("instrumentInfoToInstrumentDetailsDto")
  @Mapping(target = "convertible", ignore = true)
  @Mapping(target = "participatory", ignore = true)
  @Mapping(target = "preference", ignore = true)
  @Mapping(target = "nominalValue", source = "instrumentInfo", qualifiedByName = "getNominalValue")
  InstrumentDetailsDto instrumentInfoToInstrumentDetailsDto(InstrumentInfo instrumentInfo);

  @IterableMapping(qualifiedByName = "instrumentInfoToInstrumentDetailsDto")
  List<InstrumentDetailsDto> instrumentInfoListToInstrumentDetailsDtoList(List<InstrumentInfo> instrumentInfoList);


  @Named("getNominalValue")
  default NominalValue getNominalValue(InstrumentInfo instrumentInfo) {
    if (instrumentInfo instanceof ActionInstrument actionInstrument) {
      return actionInstrument.getNominalValues().isEmpty() ? null : actionInstrument.getNominalValues().toArray(new NominalValue[0])[0];
    }
    return null;
  }


}
