package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class BankAccountDto {

  private String ibanNumber;

  private String adress;

  private String beneficiaryName;

  private String beneficiaryBank;

  private String codeSWIFT;

  private List<DocumentDto> documents;

  private FundRaisingDto fundRaising;

  private Long id;

  private InvestorNameDto investor;

  private InvestorVehicleDto investorVehicle;

  private String correspondentBank;

  private String correspondentBankAddress;

  private String correspondentBankCodeSWIFT;

  // Additional fields for fund profile
  private String accountNumber;

  private String bankName;

  private String country;

  private String currency;

  private String iban;

  private String swift;

  public BankAccountDto() {
    this.documents = new ArrayList<DocumentDto>();
  }


}

