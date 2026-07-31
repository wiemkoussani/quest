package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.fund.*;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.fundRaising.FundShareholdingChartDTO;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.views.InvestmentEntityView.FundView;
import org.mapstruct.*;

import java.util.Calendar;
import java.util.Date;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class, ParameterMapper.class,
    InvestorMapper.class, BankAccountMapper.class, AIUserMapper.class,
    SubmittedFormMapper.class, CurrencyMapper.class,SubFundMapper.class,
    LocationMapper.class, CommonMapperService.class, InvestorVehicleMapper.class, DocumentMapper.class})
public interface FundMapper {


  FundDto fundToFundDto(Fund fund);



  @Mapping(target = "acComposition", ignore = true)
  @Mapping(target = "fundRegion", ignore = true)
  @Mapping(target = "icComposition", ignore = true)
  @Mapping(target = "keyPerson", ignore = true)
  @Mapping(target = "legalRepresentative", ignore = true)
  @Mapping(target = "managementCompany", ignore = true)
  @Mapping(target = "otherFund", ignore = true)
  @Mapping(target = "placementAgent", ignore = true)
  Fund fundDtoToFund(FundDto fund);


  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "name", source = "shortName")
  FundNameDto fundToFundNameDto(Fund fund);


  FundNameDto africinvestEntitySummaryToFundNameDto(AfricinvestEntitySummary fund);


  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "name", source = "fund", qualifiedByName = "getNameFromFund")
  @Mapping(target = "year", source = "firstClosingDate", qualifiedByName = "getYearFromDate")
  @Mapping(source = "employmentRatio", target ="regulatoryMinEmploymentRatio" ,qualifiedByName = "getValueFromParameter")
  @Mapping(source = "taxRatio", target = "fiscalMinEmploymentRatio",qualifiedByName = "getValueFromParameter")
  @Mapping(source = "offCatalogMaxEmploymentRatioParam", target ="offCatalogMaxEmploymentRatio" ,qualifiedByName = "getValueFromParameter")
  @Mapping(source = "freeMaxEmploymentRatioParam", target = "freeMaxEmploymentRatio",qualifiedByName = "getValueFromParameter")
  @Mapping(source = "ocaMaxEmploymentRatioParam", target ="ocaMaxEmploymentRatio" ,qualifiedByName = "getValueFromParameter")
  @Mapping(source = "ocaCatalogMaxEmploymentRatioParam", target = "ocaCatalogMaxEmploymentRatio",qualifiedByName = "getValueFromParameter")
  FundGridDto fundToFundGridDto(Fund fund);


  @Mapping(target = "currency", ignore = true)
  @Mapping(target = "fundRegion", ignore = true)
  Fund fundGridDtoToFund(FundGridDto fundGridDto);

  FundLiberationDto fundToFundLiberationDto(Fund fund);

  Fund fundLiberationDtoToFund(FundLiberationDto fundLiberationDto);


  @Mapping(target = "shortName", source = "name")
  @Mapping(target = "currency", ignore = true)
  public Fund fundNameDtoToFund(FundNameDto fundName);


  OtherFund otherFundDtoToOtherFund(OtherFundDto dto);


  OtherFundDto otherFundToOtherFundDto(OtherFund fund);

  @Mapping(target = "investorVehicle", ignore = true)
  FundShareholding fundShareholdingDtoToFundShareholding(FundShareholdingDto dto);

  @Mapping(target = "investor", ignore = true)
  FundShareholding fundShareholdingInvestorDtoToFundShareholding(FundShareholdingInvestorVehicleDto dto);

  @Mapping(target = "investorVehicle", ignore = true)
  FundShareholdingDto fundShareholdingToFundShareholdingDto(FundShareholding shareholding);

  @Mapping(target = "investorEntity", source = "shareholding.investor")
  FundShareholdingInvestorVehicleDto fundShareholdingToFundShareholdingInvestorVehicleDto(FundShareholding shareholding);


  @Mapping(target = "calculationDate", source = "valDto.calculationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "otherAssets", ignore = true)
  @Mapping(target = "otherLiabilities", ignore = true)
  ValuationHistory convertToValuationHistory(Long id, ValuationParametersDto valDto,
      FundPerformance fundPerformance);

  @AfterMapping
  default void convertToValuationHistoryAfterMapping(ValuationParametersDto valDto,
      FundPerformance fundPerformance, @MappingTarget ValuationHistory valuationHistory) {
    if (valDto.getOtherAssets() != 0 || valDto.getOtherLiabilities() != 0) {
      valuationHistory.setOtherAssets(valDto.getOtherAssets());
      valuationHistory.setOtherLiabilities(valDto.getOtherLiabilities());
    } else {
      valuationHistory.setOtherAssets(fundPerformance.getOtherAssets());
      valuationHistory.setOtherLiabilities(fundPerformance.getLiabilities());
    }

  }


  ValuationHistoryDto valuationHistoryToValuationHistoryDto(ValuationHistory val);


  @Mapping(target = "shortName", ignore = true)
  FundShareholdingChartDTO fundShareholdingToFundShareholdingChartDto(FundShareholding fund);


  OtherTeamDto otherTeamToOtherTeamDto(OtherTeam team);


  OtherTeam otherTeamDtoToOtherTeam(OtherTeamDto team);

  @Named("getNameFromFund")
  default String getNameFromFund(Fund fund) {
    if (fund.getName() != null) {
      return fundToFundNameDto(fund).getName();
    } else {
      return null;
    }
  }

  @Named("getYearFromDate")
  default int getYearFromDate(Date date) {
    if (date != null) {
      Calendar cal = Calendar.getInstance();
      cal.setTime(date);
      return cal.get(Calendar.YEAR);
    } else {
      return 0;
    }
  }

  @Named("getValueFromParameter")
  default String getValueFromParameter(Parameter parameter) {
    if (parameter != null) {

      return parameter.getValue();
    } else {
      return "";
    }
  }

  Fund fundViewToFund(FundView fundView);

  Fund fundModelDTOToFund(FundModelDTO fundModelDTO);
  FundModelDTO fundToFundModelDTO(Fund fund);
  // enums / parameters
  @Mapping(target = "fundName", source = "fund.name")

  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")

  // collections → flattened
  @Mapping(target = "regions", source = "fundRegion")
  FundMiniModelDTO fundToFundMiniModelDto(Fund fund);

  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  FundMainTermsModelDTO fundToFundMainTermsModelDTO(Fund fund);

  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  FundFeesModelDTO fundToFundFeesModelDTO(Fund fund);

  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  FundDatesModelDTO fundToFundDatesModelDTO(Fund fund);

  @Mapping(target = "fundName", source = "fund.name")

  // Financial information
  @Mapping(target = "currency", source = "currency.name")

  // Region information
  @Mapping(target = "regions", source = "fundRegion")
  @Mapping(target = "regionDescription", source = "regionDescription")

  // Legal & structure
  @Mapping(target = "fundJuridiction", source = "juridiction")
  @Mapping(target = "legalForm", source = "legalForm.value")
  @Mapping(target = "incorporationNumber", source = "incorporationNumber")
  @Mapping(target = "descriptionLegalForm", source = "legalFormDescription")

  // Related entities
  @Mapping(target = "legalRepresentatives", source = "legalRepresentative")
  @Mapping(target = "managementCompanies", source = "managementCompany")
  @Mapping(target = "placementAgents", source = "placementAgent")

  // Documentation
  @Mapping(target = "sharepointLink", source = "linkToDocument")

  // Classification
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "fundStatus", source = "fundStatus.value")

  // Contact / address
  @Mapping(target = "fullAddress", source = "address")

  // Service providers
  @Mapping(target = "auditor", source = "auditor")
  @Mapping(target = "administrator", source = "administrator")
  @Mapping(target = "legalCounsel", source = "legalCounsel")

  // Team / communication
  @Mapping(target = "teamEmail", source = "team.email")

  // Banking
  @Mapping(target = "bankAccount", source = "bankAccount.ibanNumber")

  FundDetailsModelDTO fundToFundDetailsModelDTO(Fund fund);

  @Mapping(target = "fundName", source = "fund.name")
  @Mapping(target = "description", source = "description")
  OtherFundNameDescriptionModelDTO otherFundToFundNameDescriptionModelDTO(OtherFund otherFund);

  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "overlappingFunds", source = "otherFund")

  FundOverlapModelDTO fundToFundOverlapModelDTO(Fund fund);

  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  // Region information
  @Mapping(target = "regions", source = "fundRegion")
  @Mapping(target = "regionDescription", source = "regionDescription")
  @Mapping(target = "bankBeneficiaryName", source = "bankAccount.beneficiaryName")
  FundProfileModelDTO fundToFundProfileModelDTO(Fund fund);
  @Mapping(target = "fundName", source = "name")
  @Mapping(target = "fundStatus", source = "fundStatusParameter.value")
  @Mapping(target = "fundType", source = "fundType.value")
  @Mapping(target = "currency", source = "currency.name")
  FundFiscalDataModelDTO fundToFundFiscalDataModelDTO(Fund fund);

}
