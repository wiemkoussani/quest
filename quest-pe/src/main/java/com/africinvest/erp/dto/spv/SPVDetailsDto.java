package com.africinvest.erp.dto.spv;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.BankAccountDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SPVDetailsDto {

  private Long id;

  private List<DealDto> deals;

  private String legalName;

  private String shortName;

  private boolean active;

  private String juridiction;

  private String address;

  private String object;

  private List<AfricinvestEntityDto> directors;

  private List<AfricinvestEntityDto> authorizedSignatories;

  private String localAdministratorRole;

  private List<AfricinvestEntityDto> namesSignatoriesOnBankAccounts;

  private String descriptionSignatureRule;

  private List<BankAccountDto> bankAccounts;

  private List<DocumentDto> documents;

  private List<AfricinvestEntityDto> internalManagers;

  private String typeOfLicense;

  private boolean underOurControl;

  public SPVDetailsDto() {
    this.deals = new ArrayList<DealDto>();
    this.directors = new ArrayList<AfricinvestEntityDto>();
    this.authorizedSignatories = new ArrayList<AfricinvestEntityDto>();
    this.namesSignatoriesOnBankAccounts = new ArrayList<AfricinvestEntityDto>();
    this.bankAccounts = new ArrayList<BankAccountDto>();
    this.documents = new ArrayList<DocumentDto>();
    this.internalManagers = new ArrayList<AfricinvestEntityDto>();
  }
}
