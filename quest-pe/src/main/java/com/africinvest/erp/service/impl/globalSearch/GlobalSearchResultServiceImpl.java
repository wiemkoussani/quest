package com.africinvest.erp.service.impl.globalSearch;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.GlobalSearchEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.service.Commons.IGlobalSearchResultService;
import com.africinvest.erp.service.Commons.IGlobalSearchService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GlobalSearchResultServiceImpl implements IGlobalSearchResultService {

  private static final ArrayList<AfricinvestEntityEnumType> EXCLUDED_ENTITY_TYPES = new ArrayList<AfricinvestEntityEnumType>() {
    {
      add(AfricinvestEntityEnumType.COMPANY);
      add(AfricinvestEntityEnumType.FUND);
      add(AfricinvestEntityEnumType.INVESTOR);
      add(AfricinvestEntityEnumType.CONTACT);
    }
  };
  public static final int MAX_RESULTS_LIMIT = 2;

  private final IGlobalSearchService globalSearchService;

  private final SessionBean sessionBean;

  private final InvestorPortalSession investorPortalSession;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  @Override
  public Map<String, List<Object>> getResultOfGlobalSearch(String name, boolean isPartial,
      boolean investorPortalSearch) throws InterruptedException {

    if (investorPortalSearch) {
      return getResultOfInvestorPortalGlobalSearch(name, isPartial);

    } else {
      Map<String, List<Object>> result = new HashMap<String, List<Object>>();
      List<Object> deals = globalSearchService.getDeals(name, sessionBean.getUser());
      List<Object> funds = globalSearchService.getFunds(name);
      List<Object> fundRaisings = globalSearchService.getFundRaisings(name);
      List<Object> investors = globalSearchService.getInvestors(name);
      List<Object> companies = globalSearchService.getCompanies(name);
      List<Object> contacts = globalSearchService.getContacts(name);
      List<AfricinvestEntitySummary> entitySummaries = africinvestEntitySummaryRepository.findByWordSearch(
              name)
          .stream().filter(summary -> !EXCLUDED_ENTITY_TYPES.contains(summary.getType()))
          .collect(Collectors.toList());
      if (isPartial) {
        for (AfricinvestEntitySummary africinvestEntitySummary : entitySummaries) {
          //Skip this entity if active==false.
          if (!africinvestEntitySummary.isActive()) {
            continue;
          }
          addAfricinvestEntitySummaryToResult(africinvestEntitySummary, result, true);
        }
      } else {
        for (AfricinvestEntitySummary africinvestEntitySummary : entitySummaries) {
          addAfricinvestEntitySummaryToResult(africinvestEntitySummary, result, false);
        }
      }
      if (!deals.isEmpty()) {
        addSearchResult(result, "DEAL", deals, isPartial);
      }
      if (!funds.isEmpty()) {
        addSearchResult(result, "FUND", funds, isPartial);
      }
      if (!fundRaisings.isEmpty()) {
        addSearchResult(result, "FUNDRAISING", fundRaisings, isPartial);
      }
      if (!investors.isEmpty()) {
        addSearchResult(result, "INVESTOR", investors, isPartial);
      }
      if (!companies.isEmpty()) {
        addSearchResult(result, "COMPANY", companies, isPartial);
      }
      if (!contacts.isEmpty()) {
        addSearchResult(result, "CONTACT", contacts, isPartial);
      }
      return result;
    }

  }

  public void addAfricinvestEntitySummaryToResult(AfricinvestEntitySummary africinvestEntitySummary, Map<String, List<Object>> result,
      boolean isPartial) {
    String key = africinvestEntitySummary.getType().toString();
    if (result.containsKey(key)) {
      if (result.get(key).size() < MAX_RESULTS_LIMIT || !isPartial) {
        result.get(key).add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(africinvestEntitySummary));
      }
    } else {
      result.put(key, new ArrayList<Object>());
      result.get(key).add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(africinvestEntitySummary));
    }
  }

  public void addSearchResult(Map<String, List<Object>> result, String entityName, List<Object> entities, boolean isPartial) {
    result.put(entityName, new ArrayList<Object>());
    if (entities.size() > MAX_RESULTS_LIMIT && isPartial) {
      result.get(entityName).addAll(entities.subList(0, MAX_RESULTS_LIMIT));
    } else {
      result.get(entityName).addAll(entities);
    }
  }

  public Map<String, List<Object>> getResultOfInvestorPortalGlobalSearch(String name, boolean isPartial) throws InterruptedException {
    GlobalSearchThread aiUserThread = new GlobalSearchThread(name, globalSearchService,
        GlobalSearchEnum.AIUSER,
        isPartial, investorPortalSession.getUser(), investorPortalSession.getActiveInvestor());
    Thread aiUser = new Thread(aiUserThread);
    aiUser.start();

    GlobalSearchThread companyThread = new GlobalSearchThread(name, globalSearchService,
        GlobalSearchEnum.COMPANY, isPartial, investorPortalSession.getUser(),
        investorPortalSession.getActiveInvestor());
    Thread company = new Thread(companyThread);
    company.start();

    GlobalSearchThread fundThread = new GlobalSearchThread(name, globalSearchService,
        GlobalSearchEnum.FUND,
        isPartial, investorPortalSession.getUser(), investorPortalSession.getActiveInvestor());
    Thread fund = new Thread(fundThread);
    fund.start();

    aiUser.join();
    company.join();
    fund.join();

    return fundThread.getResult();
  }

  @Override
  public Map<String, List<Object>> getResultOfInvestorGlobalSearch(String name, boolean isPartial)
      throws InterruptedException {

    InvestorPortalGlobalSearchThread companyThread = new InvestorPortalGlobalSearchThread(name,
        globalSearchService,
        GlobalSearchEnum.COMPANY, isPartial, investorPortalSession.getUser(),
        investorPortalSession.getActiveInvestor());
    Thread company = new Thread(companyThread);
    company.start();

    InvestorPortalGlobalSearchThread fundThread = new InvestorPortalGlobalSearchThread(name,
        globalSearchService,
        GlobalSearchEnum.FUND, isPartial, investorPortalSession.getUser(),
        investorPortalSession.getActiveInvestor());
    Thread fund = new Thread(fundThread);
    fund.start();

    company.join();
    fund.join();

    return fundThread.getResult();
  }

}
