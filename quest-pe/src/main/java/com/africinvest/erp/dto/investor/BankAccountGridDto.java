package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.fundRaising.FundRaisingGridDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BankAccountGridDto {

  private String ibanNumber;

  private String adress;

  private String beneficiaryName;

  private String beneficiaryBank;

  private String codeSWIFT;

  private FundRaisingGridDto fundRaising;

  private Long id;

  private InvestorVehicleNameDto investorVehicle;

  private String correspondentBank;

  private String correspondentBankAddress;

  private String correspondentBankCodeSWIFT;
}
