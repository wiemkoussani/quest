package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.investor.BankAccountModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class, FundRaisingMapper.class, InvestorMapper.class})

public abstract class BankAccountMapper {

  @Autowired
  private InvestorVehicleMapper investorVehicleMapper;
  @Autowired
  private InvestorVehicleRepository investorVehicleRepository;

  @Mapping(target = "investorVehicle", source = "investor", qualifiedByName = "getInvestorVehicle")
  public abstract BankAccountDto bankAccountToBankAccountDto(BankAccount bankAccount);

  @Mapping(target = "fundRaising", source = "fundRaising", qualifiedByName = "fundRaisingToFundRaisingGridDto")
  @Mapping(target = "investorVehicle", source = "investor", qualifiedByName = "getInvestorVehicleName")
  public abstract BankAccountGridDto bankAccountToBankAccountGridDto(BankAccount bankAccount);

  public abstract BankAccount bankAccountDtoToBankAccount(BankAccountDto bankAccountDto);

  @Named("getInvestorVehicle")
  protected InvestorVehicleDto getInvestorVehicle(Investor investor) {
    if (investor instanceof InvestorVehicle) {
      InvestorVehicle vehicle = investorVehicleRepository.findById(investor.getId()).get();
      return investorVehicleMapper.investorVehicleToInvestorVehicleDto(vehicle);
    }
    return null;
  }

  @Named("getInvestorVehicleName")
  protected InvestorVehicleNameDto getInvestorVehicleName(Investor investor) {
    if (investor instanceof InvestorVehicle) {
      InvestorVehicle vehicle = investorVehicleRepository.findById(investor.getId()).get();
      return investorVehicleMapper.investorVehicleToInvestorVehicleNameDto(vehicle);
    }
    return null;
  }

  @Mapping(target = "fundName",    source = "fundRaising.fundName.name")
  @Mapping(target = "vehicleName", source = "fundRaising.investorVehicle.name")
  @Mapping(target = "investorName",source = "investor.investorEntity.name")
  public abstract BankAccountModelDTO bankAccountToBankAccountModelDto(BankAccount bankAccount);

}
