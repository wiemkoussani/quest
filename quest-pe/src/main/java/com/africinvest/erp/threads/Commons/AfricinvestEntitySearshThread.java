package com.africinvest.erp.threads.Commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.service.Commons.IAfricinvestEntitySearsh;

import java.util.ArrayList;
import java.util.List;

public class AfricinvestEntitySearshThread implements Runnable {

  private String word;

  private AfricinvestEntityEnumType type;

  private List<AfricinvestEntityDto> result = new ArrayList<AfricinvestEntityDto>();

  private List<ContactNameDto> contacts = new ArrayList<ContactNameDto>();

  private List<FundNameDto> funds = new ArrayList<FundNameDto>();

  private List<InvestorDto> investors = new ArrayList<InvestorDto>();

  private List<AIUserDto> users = new ArrayList<AIUserDto>();

  private List<FundRaisingDto> fundRaisings = new ArrayList<FundRaisingDto>();

  private IAfricinvestEntitySearsh africinvestEntitySearsh;

  public AfricinvestEntitySearshThread() {

  }

  public AfricinvestEntitySearshThread(String word, AfricinvestEntityEnumType type,
                                       IAfricinvestEntitySearsh africinvestEntitySearsh) {
    this.word = word;
    this.type = type;
    this.africinvestEntitySearsh = africinvestEntitySearsh;
  }

  @Override
  public void run() {

    switch (type) {
      case COMPANY:
        result.addAll(africinvestEntitySearsh.getCompanies(word));
        break;
      case OTHER_COMPANY:
        result.addAll(africinvestEntitySearsh.getOtherCompanies(word));
        break;
      case INVESTOR:
        result.addAll(africinvestEntitySearsh.getInvestors(word));
        break;
      case CONTACT:
        result.addAll(africinvestEntitySearsh.getContacts(word));
        break;
      case USER:
        result.addAll(africinvestEntitySearsh.getUsers(word));
        break;
      case TAG:
        result.addAll(africinvestEntitySearsh.getTags(word));
        break;
      case FUND:
        result.addAll(africinvestEntitySearsh.getFund(word));
        break;
      case IN_PORTFOLIO_COMPANY:
        result.addAll(africinvestEntitySearsh.getInPortfolioCompanies(word));
        break;
      case CONTACT_NAME:
        contacts.addAll(africinvestEntitySearsh.getContactName(word));
        break;
      case FUND_NAME:
        funds.addAll(africinvestEntitySearsh.getFundName(word));
        break;
      case INVESTOR_NAME:
        investors.addAll(africinvestEntitySearsh.getInvestorName(word));
        break;
      case USER_NAME:
        users.addAll(africinvestEntitySearsh.getAIUser(word));
        break;
      case FUNDRAISING:
        result.addAll(africinvestEntitySearsh.getFundRaisingName(word));
        break;
      case SPV:
        result.addAll(africinvestEntitySearsh.getSPVName(word));
        break;
      default:
        break;
    }

  }

  public List<AfricinvestEntityDto> getResult() {
    return result;
  }

  public List<ContactNameDto> getContacts() {
    return contacts;
  }

  public List<FundNameDto> getFunds() {
    return funds;
  }

  public List<InvestorDto> getInvestors() {
    return investors;
  }

  public List<AIUserDto> getUsers() {
    return users;
  }

}
