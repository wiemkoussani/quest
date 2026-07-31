package com.africinvest.erp.service.Commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;

public interface IAfricinvestEntitySearsh {

  public List<AfricinvestEntityDto> getCompanies(String word);

  public List<AfricinvestEntityDto> getInvestors(String word);

  public List<AfricinvestEntityDto> getOtherCompanies(String word);

  public List<AfricinvestEntityDto> getContacts(String word);

  public List<AfricinvestEntityDto> getUsers(String word);

  public List<AfricinvestEntityDto> getTags(String word);

  public List<AfricinvestEntityDto> getFund(String word);

  public List<AfricinvestEntityDto> getInPortfolioCompanies(String word);

  public List<FundNameDto> getFundName(String word);

  public List<InvestorDto> getInvestorName(String word);

  public List<ContactNameDto> getContactName(String word);

  public List<AIUserDto> getAIUser(String word);

  public List<AfricinvestEntityDto> getFundRaisingName(String word);

  public List<AfricinvestEntityDto> getSPVName(String word);

  public List<AfricinvestEntityDto> getInvestorsContacts(String word) throws InterruptedException;

}
