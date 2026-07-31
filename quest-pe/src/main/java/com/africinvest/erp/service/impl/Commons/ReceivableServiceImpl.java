package com.africinvest.erp.service.impl.Commons;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.receivable.ReceivableEmailParams;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertCalendarEventDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.erp.dto.receivable.ReceivableParametersDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.EmailEmissionRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.loan.LoanPortionRepository;
import com.africinvest.erp.repository.receivable.ManualReceivableNotificationRepository;
import com.africinvest.erp.repository.receivable.ReceivableEmailParamsRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.specification.ReceivableSpecification;
import com.africinvest.erp.service.Commons.IAfricinvestEntityCompanyService;
import com.africinvest.erp.service.Commons.IAsynchronousReminderService;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.impl.Fund.FundUtilsService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import net.fortuna.ical4j.util.RandomUidGenerator;
import net.fortuna.ical4j.util.UidGenerator;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReceivableServiceImpl implements IReceivableService {

  private final ReceivableRepository receivableRepository;

  private final ReceivableMapper receivableMapper;

  private final IParameterService parameterService;

  private final CompanyRepository companyRepository;

  private final IFundService fundService;

  private final DealRepository dealRepository;

  private final SessionBean sessionBean;

  private final IFundCashflowService fundCashflowService;

  private final ICapitalCallAndDistService capitalCallAndDistService;

  private final FundCashflowRepository fundCashflowRepository;

  private final CapitalCallAndDistRepository capitalCallAndDistRepository;

  private final LoanPortionRepository loanPortionRepository;

  private final IAsynchronousReminderService asynchronousReminderService;

  private final IEmailService emailService;

  private final ManualReceivableNotificationRepository manualReceivableNotificationRepository;

  private final EmailEmissionRepository emailEmissionRepository;

  private final ReceivableEmailParamsRepository receivableEmailParamsRepository;

  private final AuditUtils auditUtils;

  private final CompanyMapper companyMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;


  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final FundUtilsService fundUtilsService;

  private final CurrencyMapper currencyMapper;

  private final CommonMapperService commonMapperService;

  private final FundRepository fundRepository;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final IForexService forexService;

  private final ForexMapper forexMapper;

  private final IAfricinvestEntityCompanyService africinvestEntityCompanyService;

  private final SpecificationUtilsService specificationUtilsService;


  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("company.name", "company.shortName", "fund.shortName", "fund.name", "currency.name", "description"));

  @Override
  public ResultListWrapper<ReceivableDto> getReceivablesPage(ReceivableFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, String receivableType, Integer revisionId) {
    Specification<Receivable> specification =
        getReceivableSpecification(filter, specificationConfig, receivableType).and(
            accessRightsSpecificationService.getReceivableSpecification());

    List<Receivable> receivables = getReceivablesPageFromRepository(
        specification,
        pageRequest,
        !filter.getBeneficiaries().isEmpty() ? filter.getBeneficiaries().get(0) : null,
        revisionId
    );

    List<ReceivableDto> receivableDto = getReceivableDtos(receivables);
    Long count = countReceivables(
        specification,
        !filter.getBeneficiaries().isEmpty() ? filter.getBeneficiaries().get(0) : null,
        revisionId
    );
    return new ResultListWrapper<>(count, receivableDto);
  }

  private List<ReceivableDto> getReceivableDtos(List<Receivable> receivables) {
    List<ReceivableDto> receivableDto = new ArrayList<>();

    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(receivables);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_ALERTS,
        AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);

    Map<Long, Long> capitalCallAndDistPrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        null, AccessRightsStaticSectionEnum.FUND_INVESTORS);
    Map<Long, Long> addCashflowPrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, null);

    Map<Long, Long> cashflowPrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);

    //HOTFIX: need rename refactor
    for (Receivable receivable : receivables) {
      ReceivableDto dto = companyMapper.receivableToReceivableDto(receivable);
      dto.setPermissionLevel(privilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      if (receivable.isPayable()) {
        Long capitalCallPermissionLevel = capitalCallAndDistPrivilegeMap.getOrDefault(receivable.getId(),
            PrivilegeLevelsConstants.NO_ACCESS);
        dto.setCapitalCallAndDistPermissionLevel(capitalCallPermissionLevel);
      } else {
        Long addCashflowPermissionLevel = addCashflowPrivilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS);
        Long cashflowPermissionLevel = cashflowPrivilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS);
        dto.setCashflowPermissionLevel(addCashflowPermissionLevel);
        dto.setEditCashflowPermissionLevel(cashflowPermissionLevel);
      }
      receivableDto.add(dto);
    }
    return receivableDto;
  }

  private Specification<Receivable> getReceivableSpecification(
      ReceivableFilterDto filter, SpecificationConfig specificationConfig, String receivableType) {
    Specification<Receivable> specification = null;
    if (specificationConfig != null) {
      specificationConfig.setSearchFields(searchFields);
      if (receivableType.equalsIgnoreCase("upComing")) {
        specificationConfig.setOrder("asc");
      }
      specification =
          Specification.where(
              new EntitySpecification<>(
                  getReceivableSpecification(filter, receivableType), specificationConfig));
    }
    return specification;
  }

  @Override
  public List<ReceivableDto> getAllReceivables(
      ReceivableFilterDto filter, SpecificationConfig specificationConfig, String receivableType) {
    Specification<Receivable> specification =
        getReceivableSpecification(filter, specificationConfig, receivableType).and(
            accessRightsSpecificationService.getReceivableSpecification());
    return this.getReceivableDtos(receivableRepository.findAll(specification));
  }

  private List<Receivable> getReceivablesPageFromRepository(Specification<Receivable> specification,
      PageRequest page, Long companyId,
      Integer revisionId) {
    if (revisionId == null) {
      return receivableRepository.findAll(specification, page).getContent();
    } else {
      return receivableRepository.findCompanyReceivablesPageAtSpecificRevision(companyId, page, revisionId);
    }
  }

  private Long countReceivables(Specification<Receivable> specification, Long companyId, Integer revisionId) {
    if (revisionId == null) {
      return receivableRepository.count(specification);
    } else {
      return receivableRepository.countCompanyReceivablesPageAtSpecificRevision(companyId, revisionId);
    }
  }

  @Override
  @Transactional
  public ReceivableDto getReceivable(Long receivableId, Integer revisionNumber) throws FundRaisingNotFoundException {
    Receivable receivable = findReceivableFromRepository(receivableId, revisionNumber);
    if (receivable == null) {
      throw new FundRaisingNotFoundException();
    }
    return companyMapper.receivableToReceivableDto(receivable);

  }

  private Receivable findReceivableFromRepository(Long receivableId, Integer revisionNumber) {
    Receivable receivable;
    if (revisionNumber == null) {
      receivable = receivableRepository.findById(receivableId).orElse(null);
    } else {
      receivable = receivableRepository.findRevision(receivableId, revisionNumber).get().getEntity();
    }
    return receivable;
  }

  private ReceivableSpecification getReceivableSpecification(ReceivableFilterDto filter, String receivableType) {
    List<Long> types = new ArrayList<>();
    List<Long> beneficiaries = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> lenders = new ArrayList<>();

    beneficiaries = filter.getBeneficiaries();

    for (ParameterDto type : filter.getTypes()) {
      types.add(type.getId());
    }

    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }

    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);
    lenders = filter.getLenders();

    return new ReceivableSpecification(filter, beneficiaries, types, lenders, locationFilter, receivableType);
  }

  @Override
  @Transactional
  public ResultListWrapper<ReceivableDto> getFiltredReceivables(ReceivableFilterDto receivableFilter, int pageNumber, int itemsPerPage) {
    List<ReceivableDto> receivables = new ArrayList<>();
    List<Long> types = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> funds = new ArrayList<>();

//    for (CompanyDto dto : receivableFilter.getCompanies()) {
//      companies.add(dto.getId());
//    }

    for (ParameterDto type : receivableFilter.getTypes()) {
      types.add(type.getId());
    }

    for (LocationDto location : receivableFilter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);

//    for (AfricinvestEntityDto dto : receivableFilter.getFunds()) {
//      funds.add(dto.getId());
//    }

    ResultListWrapper<Receivable> receivablesWrapper = receivableRepository.findReceivableCustom(receivableFilter, companies, types, funds,
        locationFilter, PageRequest.of(pageNumber - 1, itemsPerPage), true);
    for (Receivable receivable : receivablesWrapper.getResults()) {
      if (receivable != null) {
        receivables.add(receivableMapper.receivableToReceivableDto(receivable));
      }
    }

    return new ResultListWrapper<>(receivablesWrapper.getCount(), receivables);
  }

  @Override
  public ReceivableParametersDto getReceivableFilterParameter() {
    ReceivableParametersDto receivableParameters = new ReceivableParametersDto();
    receivableParameters.setReceivableTypes(parameterService.getReceivableTypeParams());
    receivableParameters.setPayableTypes(parameterService.getPayableType());
    List<Company> companies = CollectionUtils.toList(companyRepository.findInPortfolioCompanies());
    for (Company company : companies) {
      receivableParameters.getCompanies().add(companyMapper.companyToCompanyNameDto(company));
    }
    receivableParameters.setCountries(parameterService.getRegions());

    return receivableParameters;
  }

  @Override
  @Transactional
  public ResultListWrapper<ReceivableDto> getReceivables(int pageNumber, int itemPerPage, String sortParam,
      String displayReceivablesParam) {
    List<Receivable> receivables;
    Long count;
    if (displayReceivablesParam.equals("previous")) {
      receivables = receivableRepository.findPreviousReceivables(new Date(),
          PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)));
      count = receivableRepository.countPreviousReceivables(new Date());
    } else if (displayReceivablesParam.equals("upComing")) {
      receivables = receivableRepository.findUpComingReceivables(new Date(),
          PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)));
      count = receivableRepository.countUpcomingReceivables(new Date());
    } else if (displayReceivablesParam.equals("paid")) {
      receivables = receivableRepository.findByPaidTrue(PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)));
      count = receivableRepository.countByPaidTrue();
    } else if (displayReceivablesParam.equals("notPaid")) {
      receivables = receivableRepository.findByPaidFalse(PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)));
      count = receivableRepository.countByPaidFalse();
    } else {
      receivables = receivableRepository.findAll(PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)))
          .getContent();
      count = receivableRepository.countReceivables();
    }

    List<ReceivableDto> receivableDto = getReceivableDtos(receivables);
    return new ResultListWrapper<>(count, receivableDto);
  }

  @Override
  @Transactional
  public ReceivableParametersDto getReceivableParameters(Long fundId) {
    ReceivableParametersDto parameters = new ReceivableParametersDto();
    parameters.setReceivableTypes(parameterService.getReceivableTypeParams());
    parameters.setPayableTypes(parameterService.getPayableType());
    parameters.setFunds(fundService.getFundList(""));
    parameters.setCurrencies(parameterService.getCurrencies());
    if (fundId != null) {
      List<FundShareholding> fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevision(fundId,
          null);
      List<Long> investorShareholdingsIds = new ArrayList<>();
      investorShareholdingsIds = fundShareholdings.stream()
          .map(fundShareholder -> fundShareholder.getInvestor().getSummary().getId()).collect(Collectors.toList());
      if (!investorShareholdingsIds.isEmpty()) {
        List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository
            .findByFundShareholdersByTypeInAndActiveTrue(investorShareholdingsIds, Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
        parameters.getInvestorsShareholdersAndCompanies()
            .addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(entities));
      }

      parameters.getInvestorsShareholdersAndCompanies()
          .addAll(africinvestEntityCompanyService.getCompaniesByDealWithActiveReceivableAccess(fundId));
    } else {
      /** All shareholdings investor and companies combined to funds **/
      List<AfricinvestEntitySummary> fundShareholdingsSummaries = fundUtilsService.findShareholdings();
      parameters.getInvestorsShareholdersAndCompanies()
          .addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(fundShareholdingsSummaries));
      parameters.getInvestorsShareholdersAndCompanies().addAll(
          africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(
              africinvestEntitySummaryRepository.findAllByIdInCompaniesIds()));

      List<AfricinvestEntitySummary> companiesSummaries = africinvestEntitySummaryRepository.findDistinctByTypeAndCategory(
          AfricinvestEntityEnumType.COMPANY, AfricinvestEntityCategoryEnum.DEAL);
      parameters.getBeneficiaries()
          .addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(companiesSummaries));
      parameters.getLenders().addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(companiesSummaries));

      List<AfricinvestEntityEnumType> types = Arrays.asList(AfricinvestEntityEnumType.FUND, AfricinvestEntityEnumType.INVESTOR);
      List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findByTypeInAndActiveTrue(types);
      parameters.getBeneficiaries().addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(summaries));
      parameters.getLenders().addAll(africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(summaries));
    }

    return parameters;
  }

  @Override
  @Transactional
  public ReceivableDto saveReceivableAndNotifyDealTeam(Long dealId, ReceivableDto receivable) throws DealNotFoundException {
    Receivable savedReceivable = saveReceivable(dealId, receivable);
    Deal deal = dealRepository.findById(dealId).orElse(null);
    String lenderName = "";
    String senderName = deal != null ? deal.getCompany().getName() : "";
    if (receivable.isPayable()) {
      lenderName = receivable.getBeneficiary().getName();
    } else {
      lenderName = receivable.getPayer().getName();
    }
    if (savedReceivable.getWithReminder()) {
      sendNotificationToTeam(senderName, lenderName,
          asynchronousReminderService.extractEmailsListFromTeam(deal.getDynamicDealTeam()),
          deal.getDealName(), receivable, savedReceivable);
    }
    return companyMapper.receivableToReceivableDto(savedReceivable);
  }

  private void sendNotificationToTeam(String senderName, String lenderName, Set<String> teamEmails, String combinationName,
      ReceivableDto receivable, Receivable savedReceivable) {
    AIUser organizer = sessionBean.getUser();
    if (!savedReceivable.getValidated() && receivable.isReminderDateChanged()
        && !receivable.getPaid()) {
      emailService.sendNow("Receivable",
          () -> asynchronousReminderService.sendReceivableReminderMail(senderName, lenderName, teamEmails,
              combinationName, organizer,
              savedReceivable));
      Calendar dueDate = Calendar.getInstance();
      dueDate.setTime(savedReceivable.getPaymentDate());
      if (savedReceivable.getWithReminder()) {
        dueDate.add(Calendar.DAY_OF_MONTH, -savedReceivable.getReminderBefore());
      }
      if (receivable.getId() != null) {
        manualReceivableNotificationRepository.disjointByReceivableId(receivable.getId());
      }
      List<EmailEmission> existingEmailEmissions = emailEmissionRepository.fetchEmailEmissionByReceivable(savedReceivable.getId());
      if (receivable.getId() != null && !existingEmailEmissions.isEmpty()) {
        existingEmailEmissions.forEach(emailEmission -> {
          emailEmission.setScheduledDate(dueDate.getTime());
          EmailParams params = emailEmission.getDependencies().getParams();
          ((ReceivableEmailParams) params).setReceivable(savedReceivable);
        });
        emailEmissionRepository.saveAll(existingEmailEmissions);
      } else {
        EmailDependencies dependencies = new EmailDependencies(
            new ReceivableEmailParams(sessionBean.getUser(), savedReceivable), EmailSendingStrategyEnum.Receivable);
        emailService.addScheduledEmail(dependencies, dueDate.getTime());
      }
    }
  }

  @Transactional
  public Receivable saveReceivable(Long dealId, ReceivableDto receivable) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    auditUtils.activateDealAudit(deal.getCompany());
    Receivable receivableToSave = companyMapper.receivableDtoToReceivable(receivable);
    Fund fund;
    if (deal != null) {
      receivableToSave.setDeal(deal);
      if (receivable.isPayable()) {
        receivableToSave.setBeneficiary(
            africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(receivable.getBeneficiary()));
        receivableToSave.setPayer(
            receivable.getPayer() != null ? africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(
                receivable.getPayer()) : deal.getFirstInvestment().getInvestmentEntity());
        fund = fundRepository.findById(receivable.getPayer().getId()).orElse(null);
      } else {
        receivableToSave.setBeneficiary(
            receivable.getBeneficiary() != null ? africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(
                receivable.getBeneficiary()) :
                deal.getFirstInvestment().getInvestmentEntity());
        receivableToSave.setPayer(
            receivable.getPayer() != null ? africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(
                receivable.getPayer()) : deal.getCompany());
        fund = fundRepository.findById(receivable.getBeneficiary().getId()).orElse(null);
      }
      if (fund != null) {
        receivableToSave.setFund(fund);
      }
      if (receivable.getCashflow() != null) {
        FundCashflowDto cashflowDto = fundCashflowService.saveFundCashflow(receivable.getCashflow());
        receivableToSave.setCashflow(fundCashflowRepository.findById(cashflowDto.getId()).orElse(null));
      }
      if (receivable.getDistribution() != null) {
        CapitalCallAndDistDto capitalCallAndDistDto = capitalCallAndDistService.saveCapitalCallAndDist(
            receivable.getDistribution());
        receivableToSave.setCapitalCallAndDist(
            capitalCallAndDistRepository.findById(capitalCallAndDistDto.getId()).orElse(null));
      }
      manageReceivableCalendarEvent(receivableToSave);
      return receivableRepository.save(receivableToSave);

    } else {
      throw new DealNotFoundException();
    }
  }

  private void manageReceivableCalendarEvent(Receivable receivable) {
    AlertCalendarEventDto deps = null;
    if (receivable.getId() != null) {
      deps = receivableRepository.findCalendarUidAndSequenceById(receivable.getId());
    }
    if (deps != null) {
      receivable.setCalendarEventUID(deps.getUid());
      receivable.setCalendarEventSequence(deps.getSequence() + 1);
    } else {
      UidGenerator ug = new RandomUidGenerator();
      receivable.setCalendarEventUID(ug.generateUid().getValue());
    }
  }

  @Override
  @Transactional
  public ReceivableDto savePortfolioReceivableAndNotifyDealTeam(ReceivableDto receivable)
      throws DealNotFoundException {
    ReceivableDto dto;
    Deal deal = getRelatedDeal(receivable);
    if (deal != null) {
      dto = saveReceivableAndNotifyDealTeam(deal.getId(), receivable);
    } else {
      dto = saveInvestorsReceivables(receivable);
    }
    return dto;
  }

  public Deal getRelatedDeal(ReceivableDto receivable) {
    Deal deal;
    if (receivable.isPayable()) {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getPayer().getId(),
          receivable.getBeneficiary().getId());
    } else {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getBeneficiary().getId(),
          receivable.getPayer().getId());
    }
    return deal;
  }

  @Override
  @Transactional
  public ReceivableDto saveInvestorsReceivables(ReceivableDto receivable) {
    Receivable savedReceivable = saveInvestorsReceivable(receivable);
    String lenderName = "";
    String senderName = "";
    Fund fund = null;
    if (receivable.isPayable()) {
      lenderName = receivable.getBeneficiary().getName();
      senderName = receivable.getPayer().getName();
      fund = fundRepository.getById(receivable.getPayer().getId());
    } else {
      lenderName = receivable.getPayer().getName();
      senderName = receivable.getBeneficiary().getName();
      fund = fundRepository.getById(receivable.getBeneficiary().getId());
    }
    if (receivable.isWithReminder()) {
      sendNotificationToTeam(senderName, lenderName,
          asynchronousReminderService.extractEmailsListFromTeam(fund.getDynamicTeam()),
          fund.getName(), receivable, savedReceivable);
    }
    return companyMapper.receivableToReceivableDto(savedReceivable);
  }

  @Override
  public ReceivableDto convertAmountToFundCcyAmount(ReceivableDto receivable) {
    Currency fundCurrency = null;
    Currency loanCurrency = currencyMapper.currencyDtoToCurrency(receivable.getCurrency());
    double amount = receivable.getAmount();

    if (receivable.getBeneficiary() != null) {
      Fund fund = capitalCallAndDistService.getFundShareholdingFund(receivable.getBeneficiary().getId());
      if (fund == null) {
        fund = capitalCallAndDistService.getFundShareholdingFund(receivable.getPayer().getId());
      }
      fundCurrency = fund.getCurrency();
    }
    double amountConverted = this.convertPortionsValues(amount, commonMapperService.convertTimestampToDate(receivable.getPaymentDate()),
        fundCurrency, loanCurrency);
    receivable.setAmountFundCcy(amountConverted);
    return receivable;
  }

  private double convertPortionsValues(double commitment, Date substriptionDate, Currency fundCurrency,
      Currency loanCurrency) {
    Forex closestForex = forexMapper.forexDtoToForex(forexService.getClosestForex(substriptionDate));
    double conversionRate = capitalCallAndDistService.determineConversionRate(closestForex, fundCurrency, loanCurrency, true);
    return capitalCallAndDistService.convertPortionValues(commitment, conversionRate);
  }

  @Transactional
  public Receivable saveInvestorsReceivable(ReceivableDto receivable) {
    Receivable receivableToSave = companyMapper.receivableDtoToReceivable(receivable);
    receivableToSave.setBeneficiary(
        africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(receivable.getBeneficiary()));
    receivableToSave.setPayer(africinvestEntityMapper.africInvestEntityCommondetailsDtoToAfricInvestEntity(receivable.getPayer()));
    if (receivable.getCashflow() != null) {
      FundCashflowDto cashflowDto = fundCashflowService.saveFundCashflow(
          receivable.getCashflow());
      receivableToSave.setCashflow(
          fundCashflowRepository.findById(cashflowDto.getId()).orElse(null));
    }
    if (receivable.getDistribution() != null) {
      CapitalCallAndDistDto distributionDto = capitalCallAndDistService.saveCapitalCallAndDist(
          receivable.getDistribution());
      receivableToSave.setCapitalCallAndDist(
          capitalCallAndDistRepository.findById(distributionDto.getId()).orElse(null));
    }
    manageReceivableCalendarEvent(receivableToSave);
    Fund fund;
    Deal deal;
    if (receivable.isPayable()) {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getPayer().getId(), receivable.getBeneficiary().getId());
      fund = fundRepository.getById(receivable.getPayer().getId());
    } else {
      deal = dealRepository.findDealByFundIdAndCompanyId(receivable.getBeneficiary().getId(), receivable.getPayer().getId());
      fund = fundRepository.getById(receivable.getBeneficiary().getId());
    }
    if (deal != null) {
      receivableToSave.setDeal(deal);
    }
    if (fund != null) {
      receivableToSave.setFund(fund);
    }
    return receivableRepository.save(receivableToSave);

  }

  @Override
  @Transactional
  public ResultListWrapper<ReceivableDto> getDealReceivables(Long dealId, int pageNumber, int itemPerPage, String displayReceivablesParam)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    List<Receivable> receivables;
    Long count;
    if (deal != null) {
      Long companyId = deal.getCompany().getId();
      if (displayReceivablesParam.equals("previous")) {
        receivables = receivableRepository.findPreviousReceivablesByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage),
            companyId);
        count = receivableRepository.countPreviousReceivablesByCompany(new Date(), companyId);
      } else if (displayReceivablesParam.equals("upComing")) {
        receivables = receivableRepository.findUpComingReceivablesByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage),
            companyId);
        count = receivableRepository.countUpcomingReceivablesByCompany(new Date(), companyId);

      } else if (displayReceivablesParam.equals("paid")) {
        receivables = receivableRepository.findByPaidTrueAndCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage));
        count = receivableRepository.countByPaidTrueAndCompanyId(companyId);
      } else if (displayReceivablesParam.equals("notPaid")) {
        receivables = receivableRepository.findByPaidFalseAndCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage));
        count = receivableRepository.countByPaidFalseAndCompanyId(companyId);
      } else {
        receivables = receivableRepository.findByCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
        count = receivableRepository.countByCompanyId(companyId);
      }
    } else {
      throw new DealNotFoundException();
    }

    List<ReceivableDto> receivableDto = getReceivableDtos(receivables);
    return new ResultListWrapper<>(count, receivableDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<ReceivableDto> getCompanyReceivables(Long companyId, int pageNumber, int itemPerPage,
      String displayReceivablesParam) {
    List<Receivable> receivables;
    Long count;
    if (displayReceivablesParam.equals("previous")) {
      receivables = receivableRepository.findPreviousReceivablesByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage),
          companyId);
      count = receivableRepository.countPreviousReceivablesByCompany(new Date(), companyId);
    } else if (displayReceivablesParam.equals("upComing")) {
      receivables = receivableRepository.findUpComingReceivablesByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage),
          companyId);
      count = receivableRepository.countUpcomingReceivablesByCompany(new Date(), companyId);

    } else if (displayReceivablesParam.equals("paid")) {
      receivables = receivableRepository.findByPaidTrueAndCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage));
      count = receivableRepository.countByPaidTrueAndCompanyId(companyId);
    } else if (displayReceivablesParam.equals("notPaid")) {
      receivables = receivableRepository.findByPaidFalseAndCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage));
      count = receivableRepository.countByPaidFalseAndCompanyId(companyId);
    } else {
      receivables = receivableRepository.findByCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
      count = receivableRepository.countByCompanyId(companyId);
    }

    List<ReceivableDto> receivableDto = getReceivableDtos(receivables);
    return new ResultListWrapper<>(count, receivableDto);
  }

  @Override
  @Transactional
  public void deleteReceivable(Long id, Loan loan) {
    Receivable receivable = receivableRepository.findById(id).orElse(null);
    if (loan != null) {
      if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        if (receivable != null) {
          if (receivable.isPayable()) {
            auditUtils.activateDealAudit(companyRepository.findById(receivable.getBeneficiary().getId()).get());
          } else {
            auditUtils.activateDealAudit(companyRepository.findById(receivable.getPayer().getId()).get());
          }
        }
      }
    }

    LoanPortion portion = loanPortionRepository.findByReceivableId(id);
    if (portion != null) {
      portion.setReceivable(null);
    }
    cancelReceivableCalendarEvent(id);
    manualReceivableNotificationRepository.disjointByReceivableId(id);
    emailEmissionRepository.dissociateEmailEmissionByReceivable(id);
    receivableEmailParamsRepository.disjointByReceivableId(id);
    receivableRepository.dissociateCompanyAndFundByReceivableId(id);
    receivableRepository.deleteById(id);
  }

  private void cancelReceivableCalendarEvent(Long receivableId) {
    Deal deal;
    Receivable toBeDeletedReceivable = receivableRepository.findReceivableById(receivableId);
    if (toBeDeletedReceivable.isPayable()) {
      deal = dealRepository.findDealByFundIdAndCompanyId(toBeDeletedReceivable.getBeneficiary().getId(),
          toBeDeletedReceivable.getPayer().getId());
    } else {
      deal = dealRepository.findDealByFundIdAndCompanyId(toBeDeletedReceivable.getPayer().getId(),
          toBeDeletedReceivable.getBeneficiary().getId());
    }
    AIUser organizer = sessionBean.getUser();
    if (deal != null) {
      emailService.sendNow("Receivable",
          () -> asynchronousReminderService.sendReceivableReminderMail(deal.getCompany().getName(),
              toBeDeletedReceivable.isPayable() ? toBeDeletedReceivable.getBeneficiary().getSummary().getName() :
                  toBeDeletedReceivable.getPayer().getSummary().getName(),
              asynchronousReminderService.extractEmailsListFromTeam(deal.getDynamicDealTeam()),
              deal.getDealName(), organizer,
              toBeDeletedReceivable));
    }
  }

  @Override
  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate) {
    List<EventCalendarDto> eventsDto = new ArrayList<>();
    List<Receivable> receivables = receivableRepository.findBetweenDates(startDate, endDate);
    for (Receivable receivable : receivables) {
      eventsDto.add(companyMapper.receivableToEventCalendarDto(receivable));
    }
    return eventsDto;
  }
}
