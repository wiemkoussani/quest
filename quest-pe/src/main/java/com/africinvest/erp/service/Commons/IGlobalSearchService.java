package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;

public interface IGlobalSearchService {

  public List<Object> getAIUsers(String word);

  public List<Object> getDeals(String word, AIUser user);

  public List<Object> getContacts(String word);

  public List<Object> getFunds(String word);

  public List<Object> getInvestors(String word);

  public List<Object> getOtherCompany(String word);

  public List<Object> getFundRaisings(String word);

  public List<Object> getPartialAIUsers(String word);

  public List<Object> getPartialDeals(String word, AIUser user);

  public List<Object> getPartialContacts(String word);

  public List<Object> getPartialFunds(String word);

  public List<Object> getPartialInvestors(String word);

  public List<Object> getPartialOtherCompany(String word);

  public List<Object> getPartialFundRaisings(String word);

  public List<Object> getFundsByInvestor(String word, Investor activeInvestor);

  public List<Object> getDealsByInvestor(String word, Investor activeInvestor);

  public List<Object> getCompanies(String word);

}
