package com.africinvest.erp.service.impl.exportExcelCSV;

import static com.africinvest.utils.ExportUtils.sort;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsFundSpecification;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityCompanyService;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.ExportParamsRepoListService;
import com.africinvest.erp.views.CompanyImportView;
import com.africinvest.erp.views.ContactImportView;
import com.africinvest.erp.views.FundImportView;
import com.africinvest.erp.views.InvestorImportView;
import com.africinvest.utils.ProjectionService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExportParamsRepoListServiceImpl implements ExportParamsRepoListService {

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ParameterRepository parameterRepository;
  private final CurrencyRepository currencyRepository;
  private final CompanyRepository companyRepository;
  private final OfficeRepository officeRepository;
  private final CountryRepository countryRepository;
  private final AIUserRepository userRepository;
  private final SPVRepository spvRepository;
  private final LoanRepository loanRepository;
  private final SectorRepository sectorRepository;
  private final EntityViewManager entityViewManager;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  private final ProjectionService projectionService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IAfricinvestEntityCompanyService africinvestEntityCompanyService;
  private final IAfricinvestEntityService africinvestEntityService;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  final FundCashflowRepository fundCashflowRepository;
  private final InstrumentInfoRepository instrumentInfoRepository;



  @PersistenceContext
  private EntityManager entityManager;


  @Override
  public List<String> getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType africinvestEntityEnumType) {
    return sort(africinvestEntitySummaryRepository.findNameByTypeAndActiveTrue(africinvestEntityEnumType));
  }

  public List<String> getCompaniesShortNamesByCategory(List<AfricinvestEntityCategoryEnum> categories) {
    List<Long> ids = projectionService.getCompanyIds(
        accessRightsSpecificationService.getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS), null);

    CriteriaBuilder<Company> cb = criteriaBuilderFactory.create(entityManager, Company.class);
    CriteriaBuilder<CompanyImportView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(CompanyImportView.class), cb);

    cb.where("id").in(ids);

    if (categories != null && !categories.isEmpty()) {
      cb.where("category").in(categories);
    }

    return viewCriteriaBuilder.getResultList().stream().map(CompanyImportView::getShortName).sorted().toList();
  }

  public List<String> getCompaniesShortNamesByCategoryNotInvestor() {
    return getCompaniesShortNamesByCategory(
        Arrays.stream(AfricinvestEntityCategoryEnum.values())
            .filter(category -> category != AfricinvestEntityCategoryEnum.INVESTOR)
            .toList()
    );
  }

  @Override
  public List<String> getCompaniesShortNamesByCategoryInvestor() {
    return getCompaniesShortNamesByCategory(Collections.singletonList(AfricinvestEntityCategoryEnum.INVESTOR));
  }

  @Override
  public List<String> getCompaniesShortNamesByCategoryOther() {
    return getCompaniesShortNamesByCategory(Collections.singletonList(AfricinvestEntityCategoryEnum.OTHER));
  }


  @Override
  public List<String> getCompaniesShortNames() {
    return getCompaniesShortNamesByCategory(null);
  }

  @Override
  public List<String> getDealCompaniesShortNames() {
    List<AfricinvestEntityCategoryEnum> companyCategories = new ArrayList<>(Arrays.asList(AfricinvestEntityCategoryEnum.DEAL));
    return getCompaniesShortNamesByCategory(companyCategories);
  }


  @Override
  public List<String> getContactNames() {
    List<Long> ids = projectionService.getContactIds(
        accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS), null);

    CriteriaBuilder<Contact> cb = criteriaBuilderFactory.create(entityManager, Contact.class);

    CriteriaBuilder<ContactImportView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(ContactImportView.class), cb);

    cb.where("id").in(ids);

    Set<ContactImportView> contactViews = new HashSet<>(viewCriteriaBuilder.getResultList());

    List<String> contactNames = contactViews.stream().map(contact -> contact.getFirstName() + " " + contact.getLastName()).sorted()
        .toList();

    return contactNames;
  }

  @Override
  public List<String> getUserNames() {
    return sort(userRepository.findAllNames());
  }

  @Override
  public List<String> getInvestorShortNames() {
    List<Long> ids = projectionService.getInvestorIds(
        accessRightsSpecificationService.getInvestorSpecification(PrivilegeLevelsConstants.LIST_ACCESS), null);

    CriteriaBuilder<Investor> cb = criteriaBuilderFactory.create(entityManager, Investor.class);

    CriteriaBuilder<InvestorImportView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(InvestorImportView.class), cb);

    cb.where("id").in(ids).where("entitySubType").notEq("Vehicle");

    Set<InvestorImportView> investorViews = new HashSet<>(viewCriteriaBuilder.getResultList());

    List<String> investorNames = investorViews.stream().map(investorView -> investorView.getInvestorEntity().getName()).sorted().toList();

    return investorNames;
  }

  @Override
  public List<String> getFundShortNames() {
    List<Long> ids = projectionService.getFundIds(
        accessRightsSpecificationService.getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS), null);

    CriteriaBuilder<Fund> cb = criteriaBuilderFactory.create(entityManager, Fund.class);

    CriteriaBuilder<FundImportView> viewCriteriaBuilder = entityViewManager.applySetting(EntityViewSetting.create(FundImportView.class),
        cb);

    cb.where("id").in(ids);

    Set<FundImportView> fundViews = new HashSet<>(viewCriteriaBuilder.getResultList());

    List<String> fundNames = fundViews.stream().map(FundImportView::getName).sorted().toList();

    return fundNames;
  }

  public List<Deal> getDealsWithEditPortfolioLoanPermission() {
    List<Deal> deals = africinvestEntityCompanyService.geDealWithActiveLoanAccess(null).stream().filter(
            deal -> deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null && deal.getCompany() != null)
        .toList();

    return deals;
  }

  public List<FundImportView> getFundsWithEditPortfolioManagementPermission() {
    AccessRightsFundSpecification accessRightsFundSpecification = accessRightsSpecificationService.getAccessRightsFundSpecificationWithPortfolioManagementEditPermission();
    List<Long> ids = projectionService.getFundIds(accessRightsFundSpecification, null);

    CriteriaBuilder<Fund> cb = criteriaBuilderFactory.create(entityManager, Fund.class);

    CriteriaBuilder<FundImportView> viewCriteriaBuilder = entityViewManager.applySetting(EntityViewSetting.create(FundImportView.class),
        cb);

    cb.where("id").in(ids);

    Set<FundImportView> fundViews = new HashSet<>(viewCriteriaBuilder.getResultList());
    return fundViews.stream().toList();
  }

  @Override
  public List<String> getFundShortNamesRelatedToCapitallCall() {
    List<Long> ids = projectionService.getFundIds(
        accessRightsSpecificationService.getAccessRightsFundSpecificationWithCapitalCallEditPermission(), null);

    CriteriaBuilder<Fund> cb = criteriaBuilderFactory.create(entityManager, Fund.class);

    CriteriaBuilder<FundImportView> viewCriteriaBuilder = entityViewManager.applySetting(EntityViewSetting.create(FundImportView.class),
        cb);

    cb.where("id").in(ids);

    Set<FundImportView> fundViews = new HashSet<>(viewCriteriaBuilder.getResultList());

    List<String> fundNames = fundViews.stream().map(FundImportView::getName).sorted().toList();

    return fundNames;
  }

  @Override
  public List<String> getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum parameterTypeEnum) {
    return sort(parameterRepository.findParameterValuesByTypeAndActiveTrue(parameterTypeEnum));
  }

  @Override
  public List<String> getAllActiveOfficeNames() {
    return sort(officeRepository.findAllActiveOfficeNames());
  }

  @Override
  public List<String> getSpvNames() {
    return sort(spvRepository.findAllShortNames());
  }

  @Override
  public List<String> getCountryNames() {
    return sort(countryRepository.findAllNames());
  }

  @Override
  public List<String> getCurrencyNames() {
    return sort(currencyRepository.findActiveCurrencyNames());
  }

  @Override
  public List<String> getSectorNames() {
    return sort(sectorRepository.findByActiveTrueOrderBySortRankAsc().stream().map(Sector::getName).toList());
  }

  @Override
  public List<Deal> getDealsRelatedToCashflowOrValuation(boolean isCashFlowRelated) {
    List<Deal> deals;
    if (isCashFlowRelated) {
      deals = africinvestEntityCompanyService.getDealWithActiveFundCashflowAccess(null);
    } else {
      deals = africinvestEntityCompanyService.getDealWithActiveValuationAccess(null);
    }
    return deals;
  }
  @Override
  public Map<String, List<String>> generateFundCompaniesRelatedToCashflowOrValuation( List<Deal> deals) {
    Map<String, List<String>> fundCompanies = new HashMap<>();
    for (Deal deal : deals) {
      String fundName = "";
      if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
        fundName = deal.getFirstInvestment().getInvestmentEntity().getShortName();
        if (fundCompanies.containsKey(fundName)) {
          List<String> companies = fundCompanies.get(fundName);
          companies.add(deal.getCompany().getShortName());
          fundCompanies.put(fundName, companies);
        } else {
          List<String> companies = new ArrayList<>(Collections.singleton(deal.getCompany().getShortName()));
          fundCompanies.put(fundName, companies);
        }
      }

    }
    return fundCompanies.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
  @Override
  public Map<String, List<String>> generateDealCommittieesRelatedToCashflowOrValuation( List<Deal> deals) {
    Map<String, List<String>> dealCommittiees = new HashMap<>();
    List<Long> dealIds;

      dealIds =deals.stream().map(Deal::getId).toList();

    List<CommitteeMeeting> committiees=  committeeMeetingRepository.findAllByDealIdIn(dealIds);
    for (CommitteeMeeting committiee : committiees) {
      Deal deal=committiee.getDeal();
      if(deal!= null)
      {

        if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
          String fundName = deal.getFirstInvestment().getInvestmentEntity().getShortName();
          String companyName = deal.getCompany().getShortName();
          String key =fundName+"_"+companyName;
          String value=committiee.getCommitteeMemberType().getValue()+"_"+formatDate(committiee.getDate());

          if (dealCommittiees.containsKey(key)) {
            List<String> committieeList = dealCommittiees.get(key);
            committieeList.add(value);
            dealCommittiees.put(key, committieeList);
          } else {
            List<String> committieeList = new ArrayList<>(Collections.singleton(value));
            dealCommittiees.put(key, committieeList);
          }
        }
      }
    }
    return dealCommittiees.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
  @Override
  public Map<String, List<FundCashflow>> generateDealCashflowsRelatedToCashflowOrValuation(List<Deal> deals) {
    Map<String, List<FundCashflow>> dealCashflows = new HashMap<>();
    List<Long> dealIds;

    dealIds =deals.stream().map(Deal::getId).toList();

    List<FundCashflow> cashflows=  fundCashflowRepository.findAllByDealIdIn(dealIds);
    for (FundCashflow cashflow : cashflows) {
      Deal deal=cashflow.getDeal();
      if(deal!= null)
      {

        if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
          String fundName = deal.getFirstInvestment().getInvestmentEntity().getShortName();
          String companyName = deal.getCompany().getShortName();
          String key =fundName+"_"+companyName;


          if (dealCashflows.containsKey(key)) {
            List<FundCashflow> cashflowList = dealCashflows.get(key);
            cashflowList.add(cashflow);
            dealCashflows.put(key, cashflowList);
          } else {
            List<FundCashflow> cashflowList = new ArrayList<>(Collections.singleton(cashflow));
            dealCashflows.put(key, cashflowList);
          }
        }
      }
    }
    return dealCashflows.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
  @Override
  public Map<String, List<FundCashflow>> generateInstrumentCashflowsRelatedToCashflowOrValuation(List<Deal> deals) {
    Map<String, List<FundCashflow>> instrumentCashflows = new HashMap<>();
    List<Long> dealIds;

    dealIds =deals.stream().map(Deal::getId).toList();

    List<FundCashflow> cashflows=  fundCashflowRepository.findAllByDealIdIn(dealIds);
    for (FundCashflow cashflow : cashflows) {
      InstrumentInfo instrument=cashflow.getInstrument();
      if(instrument!= null)
      {
        String key =instrument.getName();
        if (instrumentCashflows.containsKey(key)) {
          List<FundCashflow> cashflowList = instrumentCashflows.get(key);
          cashflowList.add(cashflow);
          instrumentCashflows.put(key, cashflowList);
        } else {
          List<FundCashflow> cashflowList = new ArrayList<>(Collections.singleton(cashflow));
          instrumentCashflows.put(key, cashflowList);
        }
      }
    }
    return instrumentCashflows.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
  @Override
  public Map<String, List<String>> generateCompanyInstrumentsRelatedToCashflowOrValuation( List<Deal> deals) {
    Map<String, List<String>> companyInstruments = new HashMap<>();
    List<Long> companyIds;

      companyIds = deals.stream().map(deal -> deal.getCompany().getId()).toList();

    List<InstrumentInfo> instruments=instrumentInfoRepository.findInstrumentInfoByCompany_IdIn(companyIds);
    for (InstrumentInfo instrument : instruments) {
      Company company=instrument.getCompany();
      if(company!= null)
      {
        String key= company.getShortName();
        String value=instrument.getName();
          if (companyInstruments.containsKey(key)) {
            List<String> instrumentList = companyInstruments.get(key);
            instrumentList.add(value);
            companyInstruments.put(key, instrumentList);
          } else {
            List<String> instrumentList = new ArrayList<>(Collections.singleton(value));
            companyInstruments.put(key, instrumentList);
          }

      }
    }
    return companyInstruments.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
  public String formatDate(Date date) {
    if (date == null) {
      return null;
    }

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    return sdf.format(date);
  }
  @Override
  public Map<String, List<String>> generateFundSubFundsRelatedToCashflowOrValuation( List<Deal> deals) {
    Map<String, List<String>> fundSubFunds = new HashMap<>();

    for (Deal deal : deals) {
      String fundName = "";
      if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
        fundName = deal.getFirstInvestment().getInvestmentEntity().getShortName();
        if (!fundSubFunds.containsKey(fundName)) {
          List<String> subFunds = deal.getFirstInvestment().getInvestmentEntity().getSubFunds().stream()
                  .filter(SubFund::isActive)
                  .map(subFund -> String.valueOf(subFund.getReleaseYear())).toList();
          fundSubFunds.put(fundName, subFunds);
        }
      }

    }
    return fundSubFunds.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }


  @Override
  public Map<String, List<String>> generateFundCompaniesRelatedToPortfolioLoan() {
    Map<String, List<String>> fundCompanies = new HashMap<>();
    List<Deal> deals = getDealsWithEditPortfolioLoanPermission();

    for (Deal deal : deals) {
      String fundName = "";
      if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
        fundName = deal.getFirstInvestment().getInvestmentEntity().getShortName();
      }
      if (fundCompanies.containsKey(fundName)) {
        List<String> companies = fundCompanies.get(fundName);
        companies.add(deal.getCompany().getShortName());
        fundCompanies.put(fundName, companies);
      } else {
        List<String> companies = new ArrayList<>(Collections.singleton(deal.getCompany().getShortName()));
        fundCompanies.put(fundName, companies);
      }
    }
    // Filter out funds that have at least one associated company in the portfolio
    fundCompanies.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    // Ensure funds with edit access to portfolio management are included, even if they have no associated companies
    //Request made by BA team
    List<FundImportView> funds = getFundsWithEditPortfolioManagementPermission();
    for (FundImportView fund : funds) {
      fundCompanies.putIfAbsent(fund.getName(), new ArrayList<>());
    }

    return fundCompanies;
  }

  @Override
  public Map<String, List<String>> generateFundInvestorsRelatedToInvestorLoan() {
    Map<String, List<String>> fundInvestors = new HashMap<>();
    List<FundImportView> funds = getFundsWithEditPortfolioManagementPermission();

    for (FundImportView fund : funds) {
      List<AfricinvestEntityDto> investors = africinvestEntityService.getEntitySummariesByFundAndTypes(fund.getId(), false, "",
          Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
      fundInvestors.put(fund.getName(), investors.stream().map(AfricinvestEntityDto::getName).collect(Collectors.toList()));
    }
    return fundInvestors.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }


  @Override
  public Map<String, List<String>> generateCompanyLoans(Collection<List<String>> companiesShortNamesList) {
    Map<String, List<String>> companyLoans = new HashMap<>();
    List<String> companiesNames = companiesShortNamesList.stream().flatMap(List::stream).toList();
    for (String name : companiesNames) {
      Company company = (companyRepository.findByShortName(name).isEmpty() || companyRepository.findByShortName(name).size() > 1) ? null
          : companyRepository.findByShortName(name).get(0);
      if (company != null) {
        companyLoans.put(company.getShortName(), loanRepository.findAllByBeneficiary(company).stream().map(Loan::getName).toList());
      }
    }
    return companyLoans.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
  }
}
