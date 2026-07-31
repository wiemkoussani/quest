package com.africinvest.erp.service.impl.globalSearch;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IGlobalSearchService;
import com.africinvest.erp.service.Deal.IDealService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GlobalSearchServiceImpl implements IGlobalSearchService {

  private final AIUserRepository aiUserRepo;
  private final ContactRepository contactRepo;
  private final DealRepository dealRepo;
  private final FundRepository fundRepo;
  private final InvestorRepository investorRepo;
  private final OtherCompanyRepository otherCompanyRepo;
  private final FundMapper fundMapper;
  private final FundRaisingMapper fundRaisingMapper;
  private final InvestorMapper investorMapper;
  private final OtherCompanyMapper otherCompanyMapper;
  private final IDealService dealService;
  private final SessionBean sessionBean;
  private final CompanyRepository companyRepository;
  private final AIUserMapper aiUserMapper;
  private final ContactMapper contactMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private static final int PAGE_SIZE = 2;

  @Override
  @Transactional
  public List<Object> getAIUsers(String word) {
    List<Object> result = new ArrayList<Object>();
    for (AIUser user : aiUserRepo.findByWordSearch(word)) {
      result.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getDeals(String word, AIUser user) {
    List<Object> result = new ArrayList<Object>();
    result = dealRepo.findGlobalSearchDealByName(word, user).getResults().stream()
        .map(dealOverviewMapper::dealToDealNameDto).collect(Collectors.toList());
    return result;
  }

  @Override
  @Transactional
  public List<Object> getContacts(String word) {
    List<Object> result = new ArrayList<Object>();
    AIUser currentUser = sessionBean.getUser();
    result = contactRepo.findGlobalSearchContactByName(word, currentUser).getResults().stream()
        .map(contact -> africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(contact)).collect(Collectors.toList());
    return result;
  }

  @Override
  @Transactional
  public List<Object> getFunds(String word) {
    List<Object> result = new ArrayList<Object>();
    AIUser currentUser = sessionBean.getUser();
    result = fundRepo.findGlobalSearchFundByName(word, currentUser).getResults().stream()
        .map(fund -> africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fund)).collect(Collectors.toList());
    return result;
  }

  @Override
  @Transactional
  public List<Object> getInvestors(String word) {
    List<Object> result = new ArrayList<Object>();
    AIUser currentUser = sessionBean.getUser();
    result = investorRepo.findGlobalSearchInvestorByName(word, currentUser).getResults().stream()
        .map(investor -> africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(investor)).collect(Collectors.toList());
    return result;
  }

  @Override
  @Transactional
  public List<Object> getOtherCompany(String word) {
    List<Object> result = new ArrayList<Object>();
    for (OtherCompany company : otherCompanyRepo.findByWordSearch(word)) {
      result.add(otherCompanyMapper.otherCompanyToOtherCompanyDto(company));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialAIUsers(String word) {
    List<Object> result = new ArrayList<Object>();
    for (AIUser user : aiUserRepo.findParcialByWordSearch(word, PageRequest.of(0, PAGE_SIZE))) {
      result.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialDeals(String word, AIUser user) {
    List<Object> result = new ArrayList<Object>();
    for (Deal company : dealRepo.findPartialByWordSearch(user, word, PageRequest.of(0, PAGE_SIZE))) {
      result.add(dealOverviewMapper.dealToDealNameDto(company));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialContacts(String word) {
    List<Object> result = new ArrayList<Object>();
    for (Contact contact : contactRepo.findParcialByWordSearch(word, PageRequest.of(0, PAGE_SIZE))) {
      result.add(contactMapper.contactToContactNameDto(contact));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialFunds(String word) {
    List<Object> result = new ArrayList<Object>();
    for (Fund fund : fundRepo.findParcialByWordSearch(word, PageRequest.of(0, PAGE_SIZE))) {
      result.add(fundMapper.fundToFundDto(fund));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialInvestors(String word) {
    List<Object> result = new ArrayList<Object>();
    for (Investor investor : investorRepo.findParcialByWordSearch(word,
        PageRequest.of(0, PAGE_SIZE))) {
      result.add(investorMapper.investorToInvestorNameDto(investor));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialOtherCompany(String word) {
    List<Object> result = new ArrayList<Object>();
    for (OtherCompany company : otherCompanyRepo.findParcialByWordSearch(word,
        PageRequest.of(0, PAGE_SIZE))) {
      result.add(otherCompanyMapper.otherCompanyToOtherCompanyDto(company));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getFundRaisings(String word) {
    List<Object> result = new ArrayList<Object>();
    List<Fund> byWordSearch = fundRepo.findByWordSearch(word);
    for (Fund fund : byWordSearch) {
      for (FundRaising fundRaising : fund.getFundRaising()) {
        result.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fundRaising));
      }
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getPartialFundRaisings(String word) {
    List<Object> result = new ArrayList<Object>();
    List<Object> partialResult = new ArrayList<Object>();
    for (Fund fund : fundRepo.findParcialByWordSearch(word, PageRequest.of(0, PAGE_SIZE))) {
      for (FundRaising fundRaising : fund.getFundRaising()) {
        result.add(fundRaisingMapper.fundRaisingToFundRaisingNameDto(fundRaising));
      }
    }
    if (result.size() > PAGE_SIZE) {
      partialResult.add(result.get(0));
      partialResult.add(result.get(1));
    }
    return partialResult;
  }

  @Override
  @Transactional
  public List<Object> getFundsByInvestor(String word, Investor activeInvestor) {
    Long investorId = activeInvestor.getId();
    List<Object> result = new ArrayList<Object>();
    for (Fund fund : fundRepo.findByWordByInvestor(word, investorId)) {
      result.add(fundMapper.fundToFundDto(fund));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getDealsByInvestor(String word, Investor activeInvestor) {
    List<Object> result = new ArrayList<Object>();
    Long investorId = activeInvestor.getId();
    for (Deal company : dealService.findByWordSearchByInvestor(investorId, word)) {
      result.add(dealOverviewMapper.dealToDealNameDto(company));
    }
    return result;
  }

  @Override
  @Transactional
  public List<Object> getCompanies(String word) {
    List<Object> result = new ArrayList<Object>();
    AIUser currentUser = sessionBean.getUser();
    result = companyRepository.findGlobalSearchCompanyByName(word, currentUser).getResults()
        .stream()
        .map(company -> africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company)).collect(Collectors.toList());
    return result;
  }
}
