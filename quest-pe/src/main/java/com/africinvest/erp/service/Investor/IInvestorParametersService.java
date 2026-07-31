package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.fundRaising.FundRaisingParametersDto;
import com.africinvest.erp.dto.investor.*;

import java.util.List;

public interface IInvestorParametersService {

  public InvestorParametersDto getInvestorParameters(Long investorId);

  List<InvestorVehicleDto> getvehicles(Long investorId);

  public InvestorSearchParameterDto getInvestorSearchParameterDto();

  public InvestorProfileParametersDto getInvestorProfileParameters();

  public VehicleParametersDto getVehicleParameters() throws InterruptedException;

  public FundRaisingParametersDto getFundRaisingParameters(Long investorId);

  public InvestorRelationParametesDto getRelationParameters();

  public BankAccountParametersDto getBankAccountParameters(Long investorId);

  public BankAccountParametersDto getVehicleBankAccountParameters(Long investorVehicleId);

  public InvestorContactParametersDto getContactParameters();

  public List<String> getCategories();
}
