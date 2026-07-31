package com.africinvest.erp.service.impl.globalSearch;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.enumerations.GlobalSearchEnum;
import com.africinvest.erp.service.Commons.IGlobalSearchService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GlobalSearchThread implements Runnable {

  private static String word;
  private static Map<String, List<Object>> result;
  private static IGlobalSearchService globalSearchService;
  private static boolean isPartial;
  private static AIUser user;
  private static InvestorPortalUser investorPortalUser;

  private static Investor activeInvestor;
  private GlobalSearchEnum type;

  public GlobalSearchThread(String wordSearch, IGlobalSearchService globalSearchService,
      GlobalSearchEnum type,
      boolean isParcial, InvestorPortalUser serssionInvestorUser, Investor activeInvestor) {
    word = wordSearch;
    GlobalSearchThread.globalSearchService = globalSearchService;
    this.type = type;
    GlobalSearchThread.isPartial = isParcial;
    investorPortalUser = serssionInvestorUser;
    result = new HashMap<String, List<Object>>();
    this.activeInvestor = activeInvestor;
  }

  public Map<String, List<Object>> getResult() {
    return result;
  }

  @Override
  public void run() {
    if (!isPartial) {
      if (this.type.equals(GlobalSearchEnum.AIUSER)) {
        result.put("AIUSER", globalSearchService.getAIUsers(word));
      } else if (this.type.equals(GlobalSearchEnum.COMPANY)) {
        if (investorPortalUser != null) {
          result.put("COMPANY", globalSearchService.getDealsByInvestor(word, activeInvestor));
        } else {
          result.put("COMPANY", globalSearchService.getDeals(word, user));
        }
      } else if (this.type.equals(GlobalSearchEnum.CONTACT)) {
        result.put("CONTACT", globalSearchService.getContacts(word));
      } else if (this.type.equals(GlobalSearchEnum.INVESTOR)) {
        result.put("INVESTOR", globalSearchService.getInvestors(word));
      } else if (this.type.equals(GlobalSearchEnum.FUND)) {
        if (investorPortalUser != null) {
          result.put("FUND", globalSearchService.getFundsByInvestor(word, activeInvestor));
        } else {
          result.put("FUND", globalSearchService.getFunds(word));
        }
      } else if (this.type.equals(GlobalSearchEnum.OTHER_COMPANY)) {
        result.put("OTHER_COMPANY", globalSearchService.getOtherCompany(word));
      } else if (this.type.equals(GlobalSearchEnum.FUND_RAISING)) {
        result.put("FUND_RAISING", globalSearchService.getFundRaisings(word));
      }
    } else {
      if (this.type.equals(GlobalSearchEnum.AIUSER)) {
        result.put("AIUSER", globalSearchService.getPartialAIUsers(word));
      } else if (this.type.equals(GlobalSearchEnum.COMPANY)) {
        result.put("COMPANY", globalSearchService.getPartialDeals(word, user));
      } else if (this.type.equals(GlobalSearchEnum.CONTACT)) {
        result.put("CONTACT", globalSearchService.getPartialContacts(word));
      } else if (this.type.equals(GlobalSearchEnum.INVESTOR)) {
        result.put("INVESTOR", globalSearchService.getPartialInvestors(word));
      } else if (this.type.equals(GlobalSearchEnum.FUND)) {
        result.put("FUND", globalSearchService.getPartialFunds(word));
      } else if (this.type.equals(GlobalSearchEnum.OTHER_COMPANY)) {
        result.put("OTHER_COMPANY", globalSearchService.getPartialOtherCompany(word));
      } else if (this.type.equals(GlobalSearchEnum.FUND_RAISING)) {
        result.put("FUND_RAISING", globalSearchService.getPartialFundRaisings(word));
      }
    }

  }

}
