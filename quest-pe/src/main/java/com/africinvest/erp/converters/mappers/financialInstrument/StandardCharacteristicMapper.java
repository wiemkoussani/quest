package com.africinvest.erp.converters.mappers.financialInstrument;


import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.*;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.*;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class})
public interface StandardCharacteristicMapper {

  InstrumentTerm instrumentTermDtoToInstrumentTerm(InstrumentTermDto instrumentTermDto);

  InterestDueDate interestDueDateDtoToInterestDueDate(InterestDueDateDto interestDueDateDto);

  InvestVehicleVotingRight investVehicleVotingRightDtoToInvestVehicleVotingRight(InvestVehicleVotingRightDto investVehicleVotingRightDto);

  NominalValue nominalValueDtoToNominalValue(NominalValueDto nominalValueDto);

  InstrumentOption instrumentOptionDtoToInstrumentOption(InstrumentOptionDto optionDto);

  RepaymentDate repaymentDateDtoToRepaymentDate(RepaymentDateDto repaymentDateDto);

  SpecialRightsAndTerms specialRightsAndTermsDtoToSpecialRightsAndTerms(SpecialRightsAndTermsDto specialRightsAndTermsDto);

  VotingRight votingRightDtoToVotingRight(VotingRightDto votingRightDto);

  InstrumentTermDto instrumentTermToInstrumentTermDto(InstrumentTerm instrumentTerm);

  InterestDueDateDto interestDueDateToInterestDueDateDto(InterestDueDate interestDueDate);

  InvestVehicleVotingRightDto investVehicleVotingRightToInvestVehicleVotingRightDto(InvestVehicleVotingRight investVehicleVotingRight);

  NominalValueDto nominalValueToNominalValueDto(NominalValue nominalValue);

  InstrumentOptionDto instrumentOptionToInstrumentOptionDto(InstrumentOption option);

  RepaymentDateDto repaymentDateToRepaymentDateDto(RepaymentDate repaymentDate);

  SpecialRightsAndTermsDto specialRightsAndTermsToSpecialRightsAndTermsDto(SpecialRightsAndTerms specialRightsAndTerms);

  VotingRightDto votingRightToVotingRightDto(VotingRight votingRight);

  ConversionTerms conversionTermsDtoToConversionTerms(ConversionTermsDto conversionTermsDto);

  ConversionTermsDto conversionTermsToConversionTermsDto(ConversionTerms conversionTerms);

  GrantCharacteristics grantCharacteristicsDtoToGrantCharacteristics(GrantCharacteristicsDto grantCharacteristicsDto);

  GrantCharacteristicsDto grantCharacteristicsToGrantCharacteristicsDto(GrantCharacteristics grantCharacteristics);

  OtherInfo otherInfoDtoToOtherInfo(OtherInfoDto otherInfoDto);

  OtherInfoDto otherInfoToOtherInfoDto(OtherInfo otherInfo);


}
