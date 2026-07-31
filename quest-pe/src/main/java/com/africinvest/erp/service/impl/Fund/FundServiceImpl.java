package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.fund.*;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.dto.task.ManualTaskFactoryWrapper;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsFundSpecification;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.dashboard.ReportingFilterRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.financial.FinancialStatementRepository;
import com.africinvest.erp.repository.fund.*;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.notice.DrawdownRepository;
import com.africinvest.erp.repository.notice.NoticeReportConfigurationRepository;
import com.africinvest.erp.repository.notice.NoticeRepository;
import com.africinvest.erp.repository.parameter.EntityConfigurationRepository;
import com.africinvest.erp.repository.parameter.FundStatusParameterRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.specification.FundAgentSpecification;
import com.africinvest.erp.repository.specification.FundSpecification;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.DynamicLink.IFundDynamicLinkService;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Fund.ISubFundService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.UserManagement.IRoleService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.forum.IPostService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.notice.INoticeService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.threads.roleBasedAccessManagement.DynamicFundTeamRoleCreationTask;
import com.africinvest.erp.views.DealView;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.africinvest.utils.formatters.NumericFormatter;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.africinvest.erp.service.impl.Fund.SubFundServiceImp.*;
@Slf4j
@Service
@RequiredArgsConstructor
public class FundServiceImpl implements IFundService {

  public static final int DAYS_TO_ADD = 7;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final NoticeReportConfigurationRepository noticeReportConfigurationRepository;
  private final IParameterTypesService parameterTypesService;
  private final FundRepository fundRepository;
  private final OtherFundRepository otherFundRepository;
  private final FundMapper fundMapper;
  private final IParameterService parameterService;
  private final IFundPerformanceSimulator fundSimulator;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final SessionBean sessionBean;
  private final FundCashflowRepository fundCashflowRepo;
  private final FundShareholdingRepository fundShareholdingRepo;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final FundContactsRepository fundContactsRepository;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final FundMeetingRepository fundMeetingRepository;
  private final AlertRepository alertRepository;
  private final NoticeRepository noticeRepository;
  private final ManagementFeesConfigurationPerYearRepository managementFeesConfigurationPerYearRepository;
  private final FinancialStatementRepository financialStatementRepository;
  private final ValuationHistoryRepository valuationHistoryRepository;
  private final CapitalCallAndDistRepository capitalCallAndDistRepository;
  private final INoticeService noticeService;
  private final AIUserRepository userRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  private final EntityConfigurationRepository deleteConfigurationReferredUserRepository;
  private final ManualTaskRepository manualTaskRepository;
  private final IPushNotificationService pushNotificationService;
  private final MessageNotificationRepository messageNotificationRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final RoleRepository roleRepository;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final IPortfolioService portfolioService;
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
  private final TaskFactoryService taskFactoryService;
  private final IRoleService roleService;
  private final DealRepository dealRepository;
  private final IInvestorService investorService;
  private final DocumentRepository documentRepository;
  private final ISubmittedFormService submittedFormService;
  private final FundStatusParameterRepository fundStatusParameterRepository;
  private final ParameterMapper parameterMapper;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final LocationMapper locationMapper;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final InvestorRepository investorRepository;
  private final IFundPerformanceSimulator fundPerformanceSimulator;
  private final IFundDynamicLinkService fundDynamicLinkService;
  private final DynamicLinkRepository dynamicLinkRepository;
  private final IPostService postService;
  private final BidirectionalRelationRepository bidirectionalRelationRepository;
  private final IWorkflowService workflowService;
  private final ITeamMapService teamMapService;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final UserDynamicLinkRepository userDynamicLinkRepository;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final ReportingFilterRepository reportingFilterRepository;
  private final EntityViewManager entityViewManager;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  private final IComplianceAlertService complianceAlertService;
  private final com.africinvest.erp.service.Company.IAlertService alertService;
  private final DealMapper dealMapper;
  private final FundGridHistoryRepository fundGridHistoryRepository;
  private final CapitalCallAndDistRepository capitalCallRepo;
  private final FundCashflowRepository fundCashflowRepository;
  private final ISubFundService subFundService;
  private final FundPerformanceAsyncService fundPerformanceAsyncService;
  private static final double THRESHOLD_AMOUNT = 100000;
  private final SubFundRepository subFundRepository;
  private final ActivityRepository activityRepository;
  private final IcApprovalRepository icApprovalRepository;



  List<String> searchFields =
      new ArrayList<>(Arrays.asList("name", "shortName", "fundStatus.value"));
  @PersistenceContext
  private EntityManager entityManager;
  private PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();

  @Override
  @Transactional
  public FundParametersDto getFundParameters() {
    FundParametersDto fundParameter = new FundParametersDto();
    fundParameter.setFundStatus(parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_STATUS));
    fundParameter.setEmploymentRatio(parameterTypesService.getCollectionByType(ParameterTypeEnum.EMPLOYMENT_RATIO));
    fundParameter.setTaxRatio(parameterTypesService.getCollectionByType(ParameterTypeEnum.TAX_RATIO));
    fundParameter.setOffCatalogMaxEmploymentRatioParam(parameterTypesService.getCollectionByType(ParameterTypeEnum.OFF_CATALOG_MAX_EMPLOYMENT_RATIO));
    fundParameter.setFreeMaxEmploymentRatioParam(parameterTypesService.getCollectionByType(ParameterTypeEnum.FREE_MAX_EMPLOYMENT_RATIO));
    fundParameter.setOcaMaxEmploymentRatioParam(parameterTypesService.getCollectionByType(ParameterTypeEnum.OCA_MAX_EMPLOYMENT_RATIO));
    fundParameter.setOcaCatalogMaxEmploymentRatioParam(parameterTypesService.getCollectionByType(ParameterTypeEnum.OCA_CATALOG_MAX_EMPLOYMENT_RATIO));
    fundParameter.setFundType(parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_TYPE));
    fundParameter.setLegalForm(parameterTypesService.getCollectionByType(ParameterTypeEnum.LEGAL_FORM));
    fundParameter.setRegions(parameterService.getRegions());
    fundParameter.setCurrency(parameterService.getCurrencies());
    fundParameter.setFundStatusParameters(
        fundStatusParameterRepository.findAll().stream().map(parameterMapper::fundStatusParameterToFundStatusParameterDto).toList());
    return fundParameter;
  }

  @Override
  @Transactional
  public FundDto saveFund(FundDto fund) {

    Fund fundDom = fundMapper.fundDtoToFund(fund);

    // Save Submitted Form :
    if (fund.getSubmittedForm() != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(fund.getSubmittedForm());
      fundDom.setSubmittedForm(submittedForm);
    }

    boolean newFund = fund.getId() == null;
    if (fund.getId() != null) {
      Fund fundD = fundRepository.findById(fund.getId()).orElse(null);
      fundDom.setDynamicTeam(fundD.getDynamicTeam());
      fundDom.setCreationDate(fundD.getCreationDate());
      fundDom.setDynamicRoleBasedAccessConfiguration(fundD.getDynamicRoleBasedAccessConfiguration());
      fundDom.setTeam(fundDom.getTeam());
    } else {
      fundDom.setCreationDate(new Date());
    }

    fundDom = fundRepository.save(fundDom);

    setFundRegion(fund, fundDom);

    setOtherFund(fund, fundDom);

    deleteOldOtherFund(fundDom);

    setLegalRepresentative(fund, fundDom);

    setPlacementAgent(fund, fundDom);

    setAcComposition(fund, fundDom);

    setIcComposition(fund, fundDom);

    setKeyPerson(fund, fundDom);

    setManagementCompany(fund, fundDom);

    Fund savedFund = fundRepository.save(fundDom);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.FUND, savedFund.getId());
    AfricinvestEntitySummary fundSummary = new AfricinvestEntitySummary(savedFund.getId(), fund.getShortName(),
        AfricinvestEntityEnumType.FUND, "FUND");
    fundSummary.setAfricinvestEntity(savedFund);
    africinvestEntitySummaryRepository.save(fundSummary);
    if (newFund) {
      DynamicFundTeamRoleCreationTask fundTeamCreationTask = new DynamicFundTeamRoleCreationTask(savedFund,
          roleBasedAccessManagementService);
      Thread t = new Thread(fundTeamCreationTask);
      t.run();
    } else {
      roleBasedAccessManagementService.updateGeneratedRole(savedFund.getDynamicRoleBasedAccessConfiguration(),
          "FT_" + savedFund.getShortName());
      updateGeneratedRoleFromDealFund(savedFund.getId());
    }
    fundDynamicLinkService.saveDynamicLinksForContactsAndFund(fund, savedFund);


      subFundService.addMissingSubFunds(savedFund.getSubFunds(),savedFund.getConstitutionDate()
              ,savedFund.getPreLiquidationOpeningDate(), fund.isAutoUpdateSubFunds());
      subFundService.removeSubFundsAfterPreLiquidationOpeningDate(savedFund.getSubFunds(),savedFund.getPreLiquidationOpeningDate(),
              fund.isAutoUpdateSubFunds());
      subFundService.removeSubFundsBeforeConstitutionDate(savedFund.getSubFunds(),savedFund.getConstitutionDate(),
              fund.isAutoUpdateSubFunds());
    savedFund.getSubFunds().forEach(subFund-> subFund.setFund(savedFund));
    subFundRepository.saveAll(savedFund.getSubFunds());



    return fundMapper.fundToFundDto(savedFund);
  }

  public void setManagementCompany(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> managementIterator = fund.getManagementCompany().iterator();
    AfricinvestEntity currentManagementCompany;
    fundDom.getManagementCompany().clear();
    while (managementIterator.hasNext()) {
      currentManagementCompany = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(managementIterator.next());
      fundDom.getManagementCompany().add(currentManagementCompany);
    }
  }

  public void setKeyPerson(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> personIterator = fund.getKeyPerson().iterator();
    AfricinvestEntity currentPerson;
    fundDom.getKeyPerson().clear();
    while (personIterator.hasNext()) {
      currentPerson = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(personIterator.next());
      fundDom.getKeyPerson().add(currentPerson);
    }
  }

  public void setIcComposition(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> icMemberIterator = fund.getIcComposition().iterator();
    AfricinvestEntity currentIcMember;
    fundDom.getIcComposition().clear();
    while (icMemberIterator.hasNext()) {
      currentIcMember = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(icMemberIterator.next());
      fundDom.getIcComposition().add(currentIcMember);
    }
  }

  public void setAcComposition(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> acMemberIterator = fund.getAcComposition().iterator();
    AfricinvestEntity currentAcMember;
    fundDom.setAcComposition(new HashSet<>());
    while (acMemberIterator.hasNext()) {
      currentAcMember = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(acMemberIterator.next());
      fundDom.getAcComposition().add(currentAcMember);
    }
  }

  public void setPlacementAgent(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> placementAgentIterator = fund.getPlacementAgent().iterator();
    AfricinvestEntity currentPlacementAgent;
    fundDom.getPlacementAgent().clear();
    while (placementAgentIterator.hasNext()) {
      currentPlacementAgent = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(placementAgentIterator.next());
      fundDom.getPlacementAgent().add(currentPlacementAgent);
    }
  }

  public void setLegalRepresentative(FundDto fund, Fund fundDom) {
    Iterator<AfricinvestEntityDto> contactIterator = fund.getLegalRepresentative().iterator();
    AfricinvestEntity currentContact;
    fundDom.getLegalRepresentative().clear();
    while (contactIterator.hasNext()) {
      currentContact = africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(contactIterator.next());
      fundDom.getLegalRepresentative().add(currentContact);
    }
  }

  public void deleteOldOtherFund(Fund fundDom) {
    Set<Long> otherFundIds = fundDom.getOtherFund().stream().map(OtherFund::getId).collect(Collectors.toSet());
    if (otherFundIds.isEmpty()) {
      otherFundIds.add(-1L);
    }
    otherFundRepository.deleteByPrincipalFundIdAndIdNotIn(fundDom.getId(), otherFundIds);
  }

  public void setOtherFund(FundDto fund, Fund fundDom) {
    Iterator<OtherFundDto> fundIterator = fund.getOtherFund().iterator();
    OtherFund currentFund;
    fundDom.getOtherFund().clear();
    while (fundIterator.hasNext()) {
      OtherFund otherFund = fundMapper.otherFundDtoToOtherFund(fundIterator.next());
      otherFund.setPrincipalFund(fundDom);
      currentFund = otherFundRepository.save(otherFund);
      fundDom.getOtherFund().add(currentFund);
    }
  }

  public void setFundRegion(FundDto fund, Fund fundDom) {
    Iterator<LocationDto> regionIterator = fund.getFundRegion().iterator();
    Location currentRegion;
    fundDom.getFundRegion().clear();
    while (regionIterator.hasNext()) {
      currentRegion = locationMapper.locationDtoToLocation(regionIterator.next());
      fundDom.getFundRegion().add(currentRegion);
    }
  }

  public void updateGeneratedRoleFromDealFund(Long fundId) {
    List<Deal> dealsByFund = dealRepository.findDealByInvestmentEntityId(fundId);
    dealsByFund.addAll(dealRepository.findDealBySecondInvestmentEntityId(fundId));
    List<Role> updatedRoles = new ArrayList<>();
    dealsByFund.stream().filter(deal -> deal.getDynamicRoleBasedAccessConfiguration() != null).forEach(deal -> {
      Role role = deal.getDynamicRoleBasedAccessConfiguration().getGeneratedRole();
      if (role != null) {
        role.setRole("DT_" + deal.getDealShortName());
        updatedRoles.add(role);
      }
    });
    roleRepository.saveAll(updatedRoles);
  }

  public Specification<Fund> getSpecificationFund(SpecificationConfig specificationConfig) {
    AIUser currentUser = sessionBean.getUser();
    FundSpecification fundSpecification = new FundSpecification(currentUser);
    if (currentUser == null) {
      return new EntitySpecification<>(fundSpecification, specificationConfig);
    }
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(currentUser,
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.FUND, PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(currentUser.getId(), PrivilegeLevelsConstants.LIST_ACCESS,
            AccessRightsModuleEnum.FUND));
    return new EntitySpecification<>(fundSpecification, specificationConfig).and(accessRightsFundSpecification);
  }

  @Transactional
  @Override
  public ResultListWrapper<FundGridDto> getFundPage(
      PageRequest page, SpecificationConfig specificationConfig, Long calculationDate) {
    Date date = getCalculationDate(calculationDate);
    specificationConfig.setSearchFields(searchFields);
    Specification<Fund> specification = getSpecificationFund(specificationConfig);
    List<Fund> funds = getContentFromPage(page, specification);
    Long count = fundRepository.count(specification);
    return this.calculateFundGrid(funds, count, date, false);
  }

  @Transactional
  @Override
  public ResultListWrapper<FundGridDto> getAllFunds(
      SpecificationConfig specificationConfig, Long calculationDate) {
    Date date = getCalculationDate(calculationDate);
    Specification<Fund> specification = getSpecificationFund(specificationConfig);
    specification = specification.and(accessRightsSpecificationService.getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Fund> funds = getAllContent(specification);
    Long count = fundRepository.count(specification);
    return this.calculateFundGrid(funds, count, date, true);
  }

  @Transactional
  @Override
  public List<Fund> getAllAccessibleFunds() {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<Fund> specification = getSpecificationFund(specificationConfig);
      return getContentFromPage(PageRequest.of(0, Integer.MAX_VALUE), specification);
  }

  public List<Fund> getContentFromPage(PageRequest page, Specification<Fund> specification) {
    return fundRepository.findAll(specification, page).getContent();
  }

  private List<Fund> getAllContent(Specification<Fund> specification) {
    return fundRepository.findAll(specification);
  }

  public Date getCalculationDate(Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = fundPerformanceSimulator.getLastValuationHistoryDate() == null ? new Date()
          : fundPerformanceSimulator.getLastValuationHistoryDate();
    } else {
      date = new Date(calculationDate);
    }
    return date;
  }

  @Override
  @Transactional
  public List<Fund> geAllFunds() {
    return fundRepository.findAll();
  }


  public ResultListWrapper<FundGridDto> calculateFundGrid(List<Fund> funds, Long count, Date calculationDate, boolean noThreads) {
    if (calculationDate == null) {
      calculationDate = getCalculationDate(null);
    }
    FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
    Vector<FundGridDto> fundsDto = new Vector<>(Collections.nCopies(funds.size(), null));

    PartialCashflow investorCashflow = null;

    List<Status> allPortfolioAndExitedStatusList = workflowService.getAllPortfolioAndExitedStatus();
    List<Deal> allDeals = getPublicPortfolioDeals(allPortfolioAndExitedStatusList);

    if (noThreads) {
      // Sequential execution
      int fundIndex = 0;
      for (Fund fund : funds) {
        List<Deal> deals = allDeals.stream().filter(deal -> deal!=null &&
                        deal.getFirstInvestment() != null &&
                        deal.getFirstInvestment().getInvestmentEntity() != null &&
                        deal.getFirstInvestment().getInvestmentEntity().getId() != null &&
                        fund != null &&
                        deal.getFirstInvestment().getInvestmentEntity().getId().equals(fund.getId()))
            .collect(Collectors.toList());
        FundPerformanceTask fundPerformanceTask = new FundPerformanceTask(calculationDate, usefulCollectionsWrapper, fundsDto, fund,
            fundIndex, investorCashflow, fundSimulator, deals);
        fundPerformanceTask.run();
        fundIndex++;
      }
    } else {
      // Multi-threaded execution
      List<CompletableFuture<FundGridDto>> futures = new ArrayList<>();
      final Date finalCalculationDate = calculationDate;

      int fundIndex = 0;
      for (Fund fund : funds) {
        List<Long> dealIds = allDeals.stream().filter(deal ->deal!=null &&
                        deal.getFirstInvestment() != null &&
                        deal.getFirstInvestment().getInvestmentEntity() != null &&
                        deal.getFirstInvestment().getInvestmentEntity().getId() != null &&
                        fund != null &&
                        deal.getFirstInvestment().getInvestmentEntity().getId().equals(fund.getId()))
            .map(Deal::getId)
            .collect(Collectors.toList());

        final int idx = fundIndex;
        CompletableFuture<FundGridDto> future = fundPerformanceAsyncService
            .calculateFundPerformanceAsync(
                funds,
                fund.getId(),
                finalCalculationDate,
                dealIds,
                usefulCollectionsWrapper,
                idx,
                investorCashflow
            )
            .thenApply(result -> {
              if (result != null) {
                fundsDto.set(idx, result);
              }
              return result;
            });

        futures.add(future);
        fundIndex++;
      }

      // Wait for all to complete
      try {
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
      } catch (Exception e) {
        logger.error("Error waiting for fund performance calculations", e);
      }
    }

    ResultListWrapper<FundGridDto> result = new ResultListWrapper<>(count, fundsDto);
    usefulCollectionsWrapper.addAllToAllCashflows(usefulCollectionsWrapper.getValuationEquityCashFlowMapValues());
    usefulCollectionsWrapper.addAllToAllCashflows(usefulCollectionsWrapper.getValuationDebtCashFlowMapValues());
    usefulCollectionsWrapper.sortAllCashflows(partialCashflowComparator);
    Double grossIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getAllCashflows());
    usefulCollectionsWrapper.addAllToInvestorCashflows(usefulCollectionsWrapper.getResidualInvestorCashflowMapValues());
    usefulCollectionsWrapper.sortInvestorCashflows(partialCashflowComparator);
    Double netIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getInvestorCashflows());
    result.getTotals().put("grossIrr", grossIrr);
    result.getTotals().put("netIrr", netIrr);

    updateFundLatestRatios(result,calculationDate.getTime());
    return result;
  }

  @Override
  @Transactional
  public FundDto getFundById(Long fundId, Integer revisionNumber) {

    Fund fund = findFundFromRepository(fundId, revisionNumber);
    FundDto fundDto = fundMapper.fundToFundDto(fund);
    Long numberDealsInPortfolioByFund = dealRepository.countPortfolioByFund(workflowService.getAllPortfolioStatus(),
        fundId);
    Long numberDealsExited = dealRepository.countPortfolioByFund(workflowService.getAllExitedStatus(), fundId);

    fundDto.setCompaniesNumberInPortfolio(numberDealsInPortfolioByFund);
    fundDto.setTotalCompaniesNumber(numberDealsInPortfolioByFund + numberDealsExited);
    return fundDto;
  }

  public Fund findFundFromRepository(Long fundId, Integer revisionId) {
    if (revisionId == null) {
      return fundRepository.findById(fundId).orElse(null);
    } else {
      return fundRepository.findFundAtSpecificRevision(fundId, revisionId);
    }
  }

  @Override
  @Transactional
  public AfricinvestEntityDto getSummaryOfundById(Long fundId) {
    AfricinvestEntitySummary fundSummary =
        this.africinvestEntitySummaryRepository.findById(fundId).orElse(null);
    if (fundSummary != null) {
      return this.africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(
          fundSummary);
    }
    return null;
  }



  @Override
  public Date getFundConstitutionDate(Long fundId, List<CapitalCallAndDist> capitalCallList)
  {
      Date constitutionDate=null;

      double totalAmount=0.0;
      for (CapitalCallAndDist capitalCall : capitalCallList) {
          if(capitalCall.getFund().getId().equals(fundId)){
              totalAmount+=capitalCall.getAmount();
          }

          if(totalAmount>= THRESHOLD_AMOUNT)
          {
              constitutionDate=capitalCall.getDate();
              break;
          }
      }

      return  constitutionDate;
  }


    public Date getLastSubscriptionDate(Long fundId,List<FundShareholding> fundShareholdings)
    {
        Date lastSubscriptionDate = null;

        for(FundShareholding fundShareholding : fundShareholdings) {
            if(fundShareholding.getFund().getId().equals(fundId)){
                lastSubscriptionDate=fundShareholding.getClosingDate();
                break;
            }

        }
        return lastSubscriptionDate;

    }



  @Transactional
  @Override
  public void initilizeFundListDates() {
    List<Fund> fundList=fundRepository.findAll();
    List<CapitalCallAndDist> capitalCallList=capitalCallRepo.findByTypeCashflow_TypeOrderByDateAsc(InvestorCashflowTypeEnum.CAPITAL_CALL);
    List<FundShareholding> fundShareholdings = fundShareholdingRepo.findAllByOrderByClosingDateDesc();

    for(Fund fund :fundList)
    {
      if(fund!=null && fund.getId()!=null)
      {
        Date constitutionDate=getFundConstitutionDate(fund.getId(),capitalCallList);
        Date afterConstitutionDate=addMonths(constitutionDate,18);
        Date lastSubscriptionDate=getLastSubscriptionDate(fund.getId(),fundShareholdings);
        Date preLiquidationOpeningDate=null;

        if(afterConstitutionDate!=null && lastSubscriptionDate!=null)
        {
          if(lastSubscriptionDate.before(afterConstitutionDate))
          {
            preLiquidationOpeningDate=addYears(constitutionDate,5);
          }
          else
          {
            preLiquidationOpeningDate=addYears(lastSubscriptionDate,5);
          }
        }

        fund.setConstitutionDate(constitutionDate);
        fund.setAfterConstitutionDate(afterConstitutionDate);
        fund.setLastSubscriptionDate(lastSubscriptionDate);
        if(!fund.isPreLiquidationOpeningDateFixed())
        {
          fund.setPreLiquidationOpeningDate(preLiquidationOpeningDate);
        }
      }


    }
    fundRepository.saveAll(fundList);

  }
    @Override
    @Transactional
    public void updateFundLatestRatios(ResultListWrapper<FundGridDto> gridDtoList,Long calculationDate)
    {
      List<FundCashflow> investmentCashflowList=
              fundCashflowRepository.findByTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc
                      (CashflowTypeEnum.INVESTMENT,-1L);
      List<FundCashflow> divestmentCashflowList=
              fundCashflowRepository.findByTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc
                      (CashflowTypeEnum.DIVESTMENT,1L);
      HashMap<Long,BigDecimal> regulatoryEffectiveEmploymentAmountMap = new HashMap<>();
      HashMap<Long,BigDecimal> fiscalEffectiveEmploymentAmountMap = new HashMap<>();
      HashMap<Long,BigDecimal> offCatalogEffectiveEmploymentAmountMap = new HashMap<>();
      HashMap<Long,BigDecimal> freeEffectiveEmploymentAmountMap = new HashMap<>();
      HashMap<Long,BigDecimal> ocaEffectiveEmploymentAmountMap = new HashMap<>();
      HashMap<Long,BigDecimal> ocaCatalogEffectiveEmploymentAmountMap = new HashMap<>();

      calculateEffectiveEmploymentAmountsByFund(regulatoryEffectiveEmploymentAmountMap,fiscalEffectiveEmploymentAmountMap ,
              offCatalogEffectiveEmploymentAmountMap,freeEffectiveEmploymentAmountMap,ocaEffectiveEmploymentAmountMap,
              ocaCatalogEffectiveEmploymentAmountMap,investmentCashflowList,CashflowTypeEnum.INVESTMENT,calculationDate);

      calculateEffectiveEmploymentAmountsByFund(regulatoryEffectiveEmploymentAmountMap,fiscalEffectiveEmploymentAmountMap ,
              offCatalogEffectiveEmploymentAmountMap,freeEffectiveEmploymentAmountMap,ocaEffectiveEmploymentAmountMap,
              ocaCatalogEffectiveEmploymentAmountMap,divestmentCashflowList,CashflowTypeEnum.DIVESTMENT,calculationDate);
      for( FundGridDto fund :gridDtoList.getResults())
      {
        if(fund==null)
          continue;


        BigDecimal regulatoryMinEmploymentRatioValue=null;
        BigDecimal fiscalMinEmploymentRatioValue=null;
        BigDecimal offCatalogMaxEmploymentRatioValue=null;
        BigDecimal freeMaxEmploymentRatioValue=null;
        BigDecimal ocaMaxEmploymentRatioValue=null;
        BigDecimal ocaCatalogMaxEmploymentRatioValue=null;

          if(fund.getRegulatoryMinEmploymentRatio()!=null)
          {
            regulatoryMinEmploymentRatioValue=parsePercentageToRatio(fund.getRegulatoryMinEmploymentRatio());
          }
          if(fund.getFiscalMinEmploymentRatio()!=null)
          {
            fiscalMinEmploymentRatioValue=parsePercentageToRatio(fund.getFiscalMinEmploymentRatio());
          }
        if(fund.getOffCatalogMaxEmploymentRatio()!=null)
        {
          offCatalogMaxEmploymentRatioValue=parsePercentageToRatio(fund.getOffCatalogMaxEmploymentRatio());
        }
        if(fund.getFreeMaxEmploymentRatio()!=null)
        {
          freeMaxEmploymentRatioValue=parsePercentageToRatio(fund.getFreeMaxEmploymentRatio());
        }
        if(fund.getOcaMaxEmploymentRatio()!=null)
        {
          ocaMaxEmploymentRatioValue=parsePercentageToRatio(fund.getOcaMaxEmploymentRatio());
        }
        if(fund.getOcaCatalogMaxEmploymentRatio()!=null)
        {
          ocaCatalogMaxEmploymentRatioValue=parsePercentageToRatio(fund.getOcaCatalogMaxEmploymentRatio());
        }



        if(regulatoryMinEmploymentRatioValue!=null  && fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null) {
          fund.setRegulatoryMinEmploymentAmount(regulatoryMinEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));
        }

        if(fiscalMinEmploymentRatioValue!=null && fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null) {
          fund.setFiscalMinEmploymentAmount(fiscalMinEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));
        }
        if(offCatalogMaxEmploymentRatioValue!=null && fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null)
        {
          fund.setOffCatalogMaxEmploymentAmount(offCatalogMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));

        }
        if(freeMaxEmploymentRatioValue !=null &&fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null)
        {
          fund.setFreeMaxEmploymentAmount(freeMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));
        }
        if(ocaMaxEmploymentRatioValue!=null && fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null)
        {
          fund.setOcaMaxEmploymentAmount(ocaMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));
        }
        if(ocaCatalogMaxEmploymentRatioValue !=null && fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null)
        {
          fund.setOcaCatalogMaxEmploymentAmount(ocaCatalogMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(fund.getFundPerformance().getPaidIn())));
        }

        if(fund.getId()!=null)
        {
          fund.setRegulatoryEffectiveEmploymentAmount(regulatoryEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
          fund.setFiscalEffectiveEmploymentAmount(fiscalEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
          fund.setOffCatalogEffectiveEmploymentAmount(offCatalogEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
          fund.setFreeEffectiveEmploymentAmount(freeEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
          fund.setOcaEffectiveEmploymentAmount(ocaEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
          fund.setOcaCatalogEffectiveEmploymentAmount(ocaCatalogEffectiveEmploymentAmountMap.getOrDefault(fund.getId(), BigDecimal.ZERO));
        }


        if(fund.getFundPerformance() !=null && fund.getFundPerformance().getPaidIn()!=null)
        {
          fund.setRegulatoryEffectiveEmploymentRatio(safeRatio(fund.getRegulatoryEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
          fund.setFiscalEffectiveEmploymentRatio(safeRatio(fund.getFiscalEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
          fund.setOffCatalogEffectiveEmploymentRatio(safeRatio(fund.getOffCatalogEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
          fund.setFreeEffectiveEmploymentRatio(safeRatio(fund.getFreeEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
          fund.setOcaEffectiveEmploymentRatio(safeRatio(fund.getOcaEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
          fund.setOcaCatalogEffectiveEmploymentRatio(safeRatio(fund.getOcaCatalogEffectiveEmploymentAmount(),fund.getFundPerformance().getPaidIn()));
        }


        if(fund.getRegulatoryMinEmploymentAmount()!=null && fund.getRegulatoryEffectiveEmploymentAmount()!=null)
        {
          fund.setRegulatoryRemainingToInvestAmount(fund.getRegulatoryMinEmploymentAmount().subtract(fund.getRegulatoryEffectiveEmploymentAmount()));
        }
        if(fund.getFiscalMinEmploymentAmount()!=null && fund.getFiscalEffectiveEmploymentAmount()!=null)
        {
          fund.setFiscalRemainingToInvestAmount(fund.getFiscalMinEmploymentAmount().subtract(fund.getFiscalEffectiveEmploymentAmount()));

        }
        if(fund.getOffCatalogMaxEmploymentAmount()!=null && fund.getOffCatalogEffectiveEmploymentAmount()!=null)
        {
          fund.setOffCatalogRemainingAvailableAmount(fund.getOffCatalogMaxEmploymentAmount().subtract(fund.getOffCatalogEffectiveEmploymentAmount()));
        }
        if(fund.getFreeMaxEmploymentAmount()!=null && fund.getFreeEffectiveEmploymentAmount()!=null)
        {
          fund.setFreeRemainingAvailableAmount(fund.getFreeMaxEmploymentAmount().subtract(fund.getFreeEffectiveEmploymentAmount()));
        }
        if(fund.getOcaMaxEmploymentAmount()!=null && fund.getOcaEffectiveEmploymentAmount()!=null)
        {
          fund.setOcaRemainingAvailableAmount(fund.getOcaMaxEmploymentAmount().subtract(fund.getOcaEffectiveEmploymentAmount()));
        }
        if(fund.getOcaCatalogMaxEmploymentAmount()!=null && fund.getOcaCatalogEffectiveEmploymentAmount()!=null)
        {
          fund.setOcaCatalogRemainingAvailableAmount(fund.getOcaCatalogMaxEmploymentAmount().subtract(fund.getOcaCatalogEffectiveEmploymentAmount()));
        }


      }
    }

  private void calculateEffectiveEmploymentAmountsByFund(HashMap<Long, BigDecimal> regulatoryEffectiveEmploymentAmountMap,
                                                         HashMap<Long, BigDecimal> fiscalEffectiveEmploymentAmountMap,
                                                         HashMap<Long, BigDecimal> offCatalogEffectiveEmploymentAmountMap,
                                                         HashMap<Long, BigDecimal> freeEffectiveEmploymentAmountMap,
                                                         HashMap<Long, BigDecimal> ocaEffectiveEmploymentAmountMap,
                                                         HashMap<Long, BigDecimal> ocaCatalogEffectiveEmploymentAmountMap,
                                                         List<FundCashflow> cashflowList, CashflowTypeEnum cashflowTypeEnum,
                                                         Long calculationDate) {
    cashflowList.forEach(cashflow -> {
      if(cashflow.getFund()!=null && cashflow.getFund().getId()!=null) {

        Long key=cashflow.getFund().getId();
        Date selectionDate=getSelectionDate(key,calculationDate);
        if(cashflow.getDate() != null && !cashflow.getDate().after(selectionDate))
        {
          InvestmentScopeEnum investmentScope= cashflow.getInvestmentScope();
          InstrumentTypeEnum  instrumentType=null;
          if(cashflow.getInstrument()!=null)
          {
            instrumentType= cashflow.getInstrument().getInstrumentType();
          }

          double cashflowAmount=getCashflowAmount(cashflow);
          if(cashflowTypeEnum.equals(CashflowTypeEnum.DIVESTMENT))
          {
            cashflowAmount=cashflowAmount* -1;
          }

          if(Math.abs(cashflowAmount) > EPSILON)
          {
            if(InvestmentScopeEnum.CATALOGUE.equals(investmentScope))
            {
              incrementEffectiveEmploymentAmount(regulatoryEffectiveEmploymentAmountMap,key,cashflowAmount);
              incrementEffectiveEmploymentAmount(fiscalEffectiveEmploymentAmountMap,key,cashflowAmount);

              if(InstrumentTypeEnum.OBLIGATION.equals(instrumentType)) {
                incrementEffectiveEmploymentAmount(ocaCatalogEffectiveEmploymentAmountMap,key,cashflowAmount);
              }
            } else if ( InvestmentScopeEnum.HORS_CATALOGUE.equals(investmentScope)) {
              incrementEffectiveEmploymentAmount(regulatoryEffectiveEmploymentAmountMap,key,cashflowAmount);
              incrementEffectiveEmploymentAmount(offCatalogEffectiveEmploymentAmountMap,key,cashflowAmount);

            } else if ( InvestmentScopeEnum.LIBRE.equals(investmentScope)) {
              incrementEffectiveEmploymentAmount(freeEffectiveEmploymentAmountMap,key,cashflowAmount);
            }

            if(InstrumentTypeEnum.OBLIGATION.equals(instrumentType)) {
              incrementEffectiveEmploymentAmount(ocaEffectiveEmploymentAmountMap,key,cashflowAmount);
            }
          }
        }

      }
    });
  }

  private Date getSelectionDate(Long fundId, Long calculationDate) {
    Date selectionDate=new Date();
    if(calculationDate!=null)
      selectionDate=new Date(calculationDate);
    Optional<ValuationHistory> lastValuationBeforeCalculationDate =
            valuationHistoryRepository.findFirstByFund_IdAndCalculationDateLessThanEqualOrderByCalculationDateDesc(fundId,selectionDate);
    if(lastValuationBeforeCalculationDate.isPresent())
      selectionDate=lastValuationBeforeCalculationDate.get().getCalculationDate();

    return selectionDate;
  }


  @Transactional
  @Override
  public void updateFundDates(Fund fund) {
        List<CapitalCallAndDist> capitalCallList=capitalCallRepo.findByFundIdAndTypeCashflow_TypeOrderByDateAsc(fund.getId(),InvestorCashflowTypeEnum.CAPITAL_CALL);
        List<FundShareholding> fundShareholdings = fundShareholdingRepo.findByFundIdOrderByClosingDateDesc(fund.getId());

        if(fund.getId() != null)
        {
          Date constitutionDate=getFundConstitutionDate(fund.getId(),capitalCallList);
          Date afterConstitutionDate=addMonths(constitutionDate,18);
          Date lastSubscriptionDate=getLastSubscriptionDate(fund.getId(),fundShareholdings);
          Date preLiquidationOpeningDate=null;

          if(afterConstitutionDate!=null && lastSubscriptionDate!=null)
          {
            if(lastSubscriptionDate.before(afterConstitutionDate))
            {
              preLiquidationOpeningDate=addYears(constitutionDate,5);
            }
            else
            {
              preLiquidationOpeningDate=addYears(lastSubscriptionDate,5);
            }
          }

          fund.setConstitutionDate(constitutionDate);
          fund.setAfterConstitutionDate(afterConstitutionDate);
          fund.setLastSubscriptionDate(lastSubscriptionDate);
          if(!fund.isPreLiquidationOpeningDateFixed())
          {
            fund.setPreLiquidationOpeningDate(preLiquidationOpeningDate);
          }

          fundRepository.save(fund);
        }
    }
    public static Date addMonths(Date date, int months) {
        if (date == null) {
            return null;
        }
        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate result = localDate.plusMonths(months);

        return Date.from(
                result.atStartOfDay(ZoneId.systemDefault()).toInstant()
        );
    }
    public static Date addYears(Date date, int years) {
        if (date == null) return null;

        LocalDate localDate = date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate result = localDate.plusYears(years);

        return Date.from(
                result.atStartOfDay(ZoneId.systemDefault()).toInstant()
        );
    }


  @Override
  @Transactional
  public List<FundNameDto> getFundList(String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "ASC", "", searchTerm);
    specificationConfig.setSearchFields(searchFields);
    Specification<Fund> specification = getSpecificationFund(specificationConfig);
    List<Fund> funds = fundRepository.findAll(specification);
    List<FundNameDto> fundsDto = new ArrayList<>();
    for (Fund fund : funds) {
      fundsDto.add(fundMapper.fundToFundNameDto(fund));
    }
    return fundsDto;
  }

  @Override
  public List<Fund> getFundForModel(@Nullable FundFilterCriteriaDto filter) {
    if(filter==null){
      filter = new FundFilterCriteriaDto();
    }

    SpecificationConfig specificationConfig =
            new SpecificationConfig("id", "ASC", "", "");

    specificationConfig.setSearchFields(searchFields);

    Specification<Fund> accessSpecification =
            getSpecificationFund(specificationConfig);

    Specification<Fund> filterSpecification =
            new FundAgentSpecification(filter);

    Specification<Fund> combined =
            Specification.where(accessSpecification)
                    .and(filterSpecification);
      try{
        return fundRepository.findAll(combined);

      } catch (Exception e) {
        throw new FundNotFoundException();
      }
  }

  @Override
  public List<String> getAvailableCountries() {

    List<Fund> funds = getFundForModel(null);

    return funds.stream()
            .flatMap(f -> f.getFundRegion().stream())
            .filter(Objects::nonNull)
            .map(location -> {
              if (location instanceof Region r) return r.getName();
              if (location instanceof Country c) return c.getName();
              if (location instanceof Governorate g) return g.getName();
              if (location instanceof Delegation d) return d.getName();
              return null;
            })
            .filter(Objects::nonNull)
            .map(String::trim)
            .distinct()
            .toList();
  }

  @Override
  public List<String> getFundNamesForModel(){
    FundFilterCriteriaDto filter = new FundFilterCriteriaDto();
    return getFundForModel(filter).stream().map(Fund::getName).toList();
  }


  @Override
  public boolean canAccessFund(Long fundId) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "ASC", "", "");
    specificationConfig.setSearchFields(searchFields);
    Specification<Fund> fundSpec = getSpecificationFund(specificationConfig);
    
    // Create specification that checks both fund ID and access rights
    Specification<Fund> idAndAccessSpec = (root, query, cb) -> 
        cb.and(cb.equal(root.get("id"), fundId), fundSpec.toPredicate(root, query, cb));
    
    return fundRepository.findOne(idAndAccessSpec).isPresent();
  }

  @Override
  @Transactional
  public List<FundNameDto> getFundListNoAccessRights(String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "ASC", "", searchTerm);
    specificationConfig.setSearchFields(searchFields);
    List<Fund> funds = fundRepository.findAll();
    List<FundNameDto> fundsDto = new ArrayList<>();
    for (Fund fund : funds) {
      fundsDto.add(fundMapper.fundToFundNameDto(fund));
    }
    return fundsDto;
  }

  @Override
  public List<ReportingDistributionPerStatusDto> getFundsPerStatus() {
    List<ReportingDistributionPerStatusDto> reportingDistributionPerStatusDtos = new ArrayList<>();

    List<ParameterDto> parameterDtos = parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_STATUS);
    for (ParameterDto parameterDto : parameterDtos) {
      reportingDistributionPerStatusDtos.add(
          new ReportingDistributionPerStatusDto(parameterDto.getValue(), fundRepository.getFundPerStatus(parameterDto.getId())));
    }
    return reportingDistributionPerStatusDtos;
  }

  @Override
  @Transactional
  public void deleteFund(Long id) {
    Fund fund = fundRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Fund not found: " + id));
    Long fundId = fund.getId();

    Long summaryId = fundRepository
            .selectWhereEquals("summary.id", Long.class, "id", fundId)
            .stream()
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);

    Long dynamicTeamId = fundRepository
            .selectWhereEquals("dynamicTeam.id", Long.class, "id", fundId)
            .stream()
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);

    Long generatedRoleId = fundRepository
            .selectWhereEquals(
                    "dynamicRoleBasedAccessConfiguration.generatedRole.id",
                    Long.class,
                    "id",
                    fundId
            )
            .stream()
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);

    List<Long> investorEntityIds = fundShareholdingRepository
            .selectWhereEquals("investor.id", Long.class, "fund.id", fundId);

    deleteAllRelationRelatedToFund(fundId, summaryId);
    committeeMeetingRepository.nullifyWhereFkEquals("fund", fundId);

    alertRepository.deleteWhereEquals("fund.id", fundId);

    fundRepository.deleteFundICComposition(fundId);
    fundRepository.deleteFundACComposition(fundId);
    fundRepository.deleteFundKeyPerson(fundId);
    fundRepository.deleteFundLegalRepresentatives(fundId);
    fundRepository.deleteFundManagementCompany(fundId);
    fundRepository.deleteCompanyProfileFunds(fundId);
    fundRepository.deleteFundEvent(fundId);
    List<Long> fundContactIds =
            fundContactsRepository.selectWhereEquals(
                    "id",
                    Long.class,
                    "fund.id",
                    fundId
            );

    dynamicLinkRepository.deleteWhereIn(
            "fundContacts.id",
            fundContactIds
    );
    fundContactsRepository.deleteWhereEquals("fund.id", fundId);
    fundShareholdingRepository.deleteWhereEquals("fund.id", fundId);

    documentRepository.deleteDocumentsByAfricinvestEntity_Id(fundId);

    otherFundRepository.deleteWhereEquals("fund.id", fundId);
    otherFundRepository.deleteWhereEquals("principalFund.id", fundId);

    List<Long> fundMeetingIds = fundMeetingRepository.findIdsByFundId(fundId);

    if (!fundMeetingIds.isEmpty()) {
      fundMeetingRepository.deleteRelatedToByMeetingIds(fundMeetingIds);
      fundMeetingRepository.deleteByFundId(fundId);
    }
    List<Long> noticeIds =
            noticeRepository.selectWhereEquals("id", Long.class, "fund.id", fundId);

    noticeIds.forEach(noticeService::deleteNotice);
    managementFeesConfigurationPerYearRepository.deleteWhereEquals("fund.id", fundId);
    financialStatementRepository.deleteWhereEquals("fund.id", fundId);
    valuationHistoryRepository.deleteWhereEquals("fund.id", fundId);
    capitalCallAndDistRepository.deleteWhereEquals("fund.id", fundId);

    fundDocumentAccessConfigRepository.nullifyWhereFkEquals("fund", fundId);

    roleRepository.deleteFundAssociation(fundId);
    noticeReportConfigurationRepository.deleteWhereEquals("fund.id", fundId);
    postService.deletePostsRelatedToEntity(fundId);
    userDynamicLinkRepository.deleteWhereEquals("fund.id", fundId);

    if (dynamicTeamId != null) {
      teamMemberInstanceRepository.deleteWhereEquals("dynamicFundTeam.id", dynamicTeamId);
      teamMapService.deleteFromFundTeamMap(fundId);
    }

    if (generatedRoleId != null) {
      roleService.deleteGeneratedRole(generatedRoleId);
    }

    dynamicRoleBasedAccessConfigurationRepository.deleteByEntityId(fundId);

    complianceAlertService.deleteComplianceAlert(fundId, AfricinvestEntityEnumType.FUND);
    reportingFilterRepository.removeFundFromReportingFilter(fundId);

    subFundRepository.deleteWhereEquals("fund.id", fundId);
    icApprovalRepository.deleteWhereEquals("fund.id", fundId);
    deleteAfricinvestEntityByIds(fundId, summaryId);

    updateInvestorEntityStatus(investorEntityIds);
  }


  public void deleteAllRelationRelatedToFund(Long fundId, Long summaryId) {
    if (summaryId != null) {
      dynamicLinkRepository.deleteWhereEquals("entitySummary.id", summaryId);
      bidirectionalRelationRepository.deleteWhereEquals("opposite.relationOwner.id", summaryId);
      bidirectionalRelationRepository.deleteWhereEquals("relationOwner.id", summaryId);
    }
    dynamicLinkRepository.deleteWhereEquals("fund.id", fundId);
  }

  public void deleteAfricinvestEntityByIds(Long entityId, Long summaryId) {
    if (summaryId != null) {
      activityRepository.deleteRelatedTo(summaryId);
      documentRepository.deleteRelatedToBySummaryId(summaryId);
      africinvestEntitySummaryRepository.deleteById(summaryId);
    }

    africinvestEntityRepository.deleteById(entityId);
  }

  public void updateInvestorEntityStatus(List<Long> investorEntityIds) {
    if (investorEntityIds == null || investorEntityIds.isEmpty()) {
      return;
    }

    List<InvestorVehicle> vehicles = investorVehicleRepository.findByIdIn(investorEntityIds);
    vehicles.forEach(vehicle ->
            investorService.updateVehicleParentInvestorStatus(
                    vehicle.getId(),
                    vehicle.getParentInvestor().getId()
            )
    );

    List<Investor> investors = investorRepository.findByIdIn(investorEntityIds).get();
    investors.forEach(investor ->
            investorService.updateInvestorStatus(investor.getId())
    );
  }

  @Override
  @Transactional
  public FundCompaniesMetricsDto getFundCompaniesMetricsByFundId(Long fundId, Date calculationDate, int lfcy){
    List<Deal> deals = portfolioService.findPortfolioByFundId(fundId);
    List<FundCashflow> fundCashflows = fundCashflowRepo.findByFundIdOrderByDateDesc(fundId);
    String cashflowType;
    Double totalInvestedAmount = 0.0;
    Double amountInFcy;
    for (FundCashflow fundCashflow : fundCashflows) {
      cashflowType = fundCashflow.getTransactionNature().getType().toString();
      if (cashflowType.equalsIgnoreCase("investment")) {
        amountInFcy = fundCashflow.getAmountInFcy();
        totalInvestedAmount += amountInFcy;
      }
    }
    double commitedCapital = 0.0;
    List<FundShareholding> fundShareholdingsList;
    fundShareholdingsList = fundShareholdingRepo.findByFundId(fundId);
    for (FundShareholding shareholding : fundShareholdingsList) {
      commitedCapital += shareholding.getCommitment();
    }
    Company company;
    FundCompaniesMetricsDto dto = new FundCompaniesMetricsDto();
    String companyName;
    List<String> companyList = new ArrayList<>();
    int ip = 0;
    int ex = 0;
    int nc = 0;
    for (Deal deal : deals) {
      // Company Metrics
      company = deal.getCompany();
      companyName = company.getShortName();
      if (!companyList.contains(companyName)) {
        companyList.add(companyName);
        switch (company.getDynamicCompanyStatus()) {
          case IN_PORTFOLIO:
            ip += 1;
            break;
          case EXITED:
            ex += 1;
            break;
          default:
            break;
        }
      }
    }
    nc = ip + ex;
    dto.setCompaniesNumber(nc);
    dto.setExitedNumber(ex);
    dto.setTotalInvested(totalInvestedAmount);
    dto.setInvestmentTicket(Math.round(totalInvestedAmount / nc));
    dto.setCommitedCapital(commitedCapital);
    dto.setSimulation(simulatePortfolioPerformance(fundId, calculationDate, lfcy));

    return dto;
  }

  private PortfolioPerformanceSimulationIRR simulatePortfolioPerformance(Long fundId, Date calculationDate, int lfcy){

    PortfolioPerformanceSimulationIRR portfolioPerformanceSimulationIRR, overallPortfolioPerformanceSimulationIRR;
    PortfolioPerformanceSimulation performance, overallPerformance;
    overallPerformance = new PortfolioPerformanceSimulation();
    overallPortfolioPerformanceSimulationIRR = new PortfolioPerformanceSimulationIRR();
    List<Deal> deals = portfolioService.findPortfolioByFundId(fundId);
    for (Deal deal : deals) {
      portfolioPerformanceSimulationIRR = portfolioSimulator.simulatePortfolioPerformance(deal, calculationDate, lfcy,
          DataFetchModeEnum.DB);
      performance = portfolioPerformanceSimulationIRR.getPortfolioPerformance();
      ;
      overallPerformance.setCostOfExited(performance.getCostOfExited() + overallPerformance.getCostOfExited());
      overallPerformance.setCostOfUnrealized(performance.getCostOfUnrealized() + overallPerformance.getCostOfUnrealized());
      overallPerformance.setCapitalGain(performance.getCapitalGain() + overallPerformance.getCapitalGain());
      overallPerformance.setUnrealizedCapitalGain(performance.getUnrealizedCapitalGain() + overallPerformance.getUnrealizedCapitalGain());
      overallPerformance.setOverallCapitalGain(performance.getOverallCapitalGain() + overallPerformance.getOverallCapitalGain());
      overallPerformance.setRealizedProceeds(performance.getRealizedProceeds() + overallPerformance.getRealizedProceeds());
      overallPerformance.setDividendsAndInterests(performance.getDividendsAndInterests() + overallPerformance.getDividendsAndInterests());
      overallPerformance.setCostOfExited(performance.getCostOfExited() + overallPerformance.getCostOfExited());
      overallPerformance.setFmv(performance.getFmv() + overallPerformance.getFmv());
      overallPerformance.setUnrealizedDividendsAndInterests(
          performance.getUnrealizedDividendsAndInterests() + overallPerformance.getUnrealizedDividendsAndInterests());
      overallPerformance.setCostOfUnrealized(performance.getCostOfUnrealized() + overallPerformance.getCostOfUnrealized());
      overallPortfolioPerformanceSimulationIRR.getPartialCashflows().addAll(portfolioPerformanceSimulationIRR.getPartialCashflows());
      overallPortfolioPerformanceSimulationIRR.getUnrealizedPartialCashflows()
          .addAll(portfolioPerformanceSimulationIRR.getUnrealizedPartialCashflows());
      overallPortfolioPerformanceSimulationIRR.getAllPartialCashflows().addAll(portfolioPerformanceSimulationIRR.getAllPartialCashflows());
    }
    overallPerformance.setCostMultiple(NumericFormatter.formatMultipleFloat(
        (overallPerformance.getRealizedProceeds() + overallPerformance.getDividendsAndInterests()) / overallPerformance.getCostOfExited()));
    overallPerformance.setUnrealizedCostMultiple(NumericFormatter.formatMultipleFloat(
        (overallPerformance.getFmv() + overallPerformance.getUnrealizedDividendsAndInterests())
            / overallPerformance.getCostOfUnrealized()));
    overallPerformance.setOverallCostMultiple(NumericFormatter.formatMultipleFloat(
        (overallPerformance.getRealizedProceeds() + overallPerformance.getDividendsAndInterests() + overallPerformance.getFmv()
            + overallPerformance.getUnrealizedDividendsAndInterests()) / (overallPerformance.getCostOfExited()
            + overallPerformance.getCostOfUnrealized())));
    overallPortfolioPerformanceSimulationIRR.setPortfolioPerformance(overallPerformance);

    Comparator<PartialCashflow> partialCashflowComparator = new PartialCashflowComparator();
    Collections.sort(overallPortfolioPerformanceSimulationIRR.getPartialCashflows(), partialCashflowComparator);
    Collections.sort(overallPortfolioPerformanceSimulationIRR.getUnrealizedPartialCashflows(), partialCashflowComparator);
    Collections.sort(overallPortfolioPerformanceSimulationIRR.getAllPartialCashflows(), partialCashflowComparator);

    Double grossIrr = CalculationUtils.calculateIRR(overallPortfolioPerformanceSimulationIRR.getPartialCashflows());
    Double unrealizedGrossIrr = CalculationUtils.calculateIRR(overallPortfolioPerformanceSimulationIRR.getUnrealizedPartialCashflows());
    Double overallGrossIrr = CalculationUtils.calculateIRR(overallPortfolioPerformanceSimulationIRR.getAllPartialCashflows());

    overallPortfolioPerformanceSimulationIRR.getPortfolioPerformance().setGrossIrr(grossIrr);
    overallPortfolioPerformanceSimulationIRR.getPortfolioPerformance().setUnrealizedGrossIrr(unrealizedGrossIrr);
    overallPortfolioPerformanceSimulationIRR.getPortfolioPerformance().setOverallGrossIrr(overallGrossIrr);

    return overallPortfolioPerformanceSimulationIRR;
  }

  @Override
  public List<String> getAllFundShortNames() {
    return fundRepository.findAll()
            .stream()
            .map(fund -> fund.getShortName())
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .sorted()
            .toList();
  }

  @Override
  public List<Long> findFundIdsByShortNames(List<String> shortNames) {
    return fundRepository.findAll()
            .stream()
            .filter(fund -> fund.getShortName() != null && shortNames.contains(fund.getShortName()))
            .map(fund -> fund.getId())
            .toList();
  }

  @Override
  public Optional<Long> findFundIdByShortName(String shortName) {
    return fundRepository.findAll()
            .stream()
            .filter(fund -> fund.getShortName() != null && fund.getShortName().equals(shortName))
            .map(fund -> fund.getId())
            .findFirst();
  }


  @Override
  @Transactional
  public void createDeleteManualTask(Long fundId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException {
    Fund fund = fundRepository.findById(fundId).orElse(null);
    AIUser currentUser = sessionBean.getUser();
    EntityConfiguration deleteConfiguration = deleteConfigurationReferredUserRepository.findByRelatedEntityType(
        AfricinvestEntityEnumType.FUND);
    if (deleteConfiguration == null || !deleteConfiguration.getDeleteValidationRequired()) {
      throw new UnrequiredDeleteValidationException();
    }
    if (currentUser == null || (deleteConfiguration.getDeleteValidationRequired() && deleteConfiguration.getDeletionReferredUsers()
        .isEmpty())) {
      throw new UserNotFoundException();
    }
    if (deleteConfiguration.getDeleteValidationRequired() && (deleteConfiguration.getDeletionReferredUsers().contains(currentUser)
        || userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0)) {
      throw new TaskValidatedException();
    }
    ManualTask deleteTask = manualTaskRepository.findByRelatedEntityAndCreatedByAndStatusAndSpecificType(fund, currentUser,
        TaskStatusEnum.NOT_ANSWERED, SpecificTaskTypeEnum.DELETE);
    if (deleteTask != null) {
      Calendar cal = Calendar.getInstance();
      deleteTask.setCreationDate(cal.getTime());
      cal.add(Calendar.DATE, DAYS_TO_ADD);
      deleteTask.setDeadline(cal.getTime());
    } else {
      List<AIUser> assignees = new ArrayList<>(deleteConfiguration.getDeletionReferredUsers());
      if (deleteConfiguration.getIncludeSuperAdminForDeleteValidation()) {
        assignees.removeIf(AIUser::isSuperAdmin);
        assignees.addAll(userRepository.findBySuperAdminTrueAndDisabledFalse());
      }
      ManualTaskFactoryWrapper wrapper = new ManualTaskFactoryWrapper(fund, currentUser, assignees);
      TaskFactory<ManualTaskFactoryWrapper> taskFactory = new TaskFactory<>(taskFactoryService);
      deleteTask = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.DELETE, wrapper);
      deleteTask.setRelatedEntity(fund);
    }
    ManualTask savedTask = manualTaskRepository.save(deleteTask);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
  }

  @Override
  public Set<AfricinvestEntityDto> getFundsByAssignedUsers(List<Long> userIds) {

    return teamMemberInstanceRepository.findAllByConcreteUsersList(userIds).stream()
        .map(teamMemberInstance -> teamMemberInstance.getDynamicFundTeam().getFund().toAfricinvestEntityDto()).collect(Collectors.toSet());
  }

  public List<Deal> getPublicPortfolioDeals(List<Status> portfolioAndExitedStatusList) {
    CriteriaBuilder<Deal> cb = criteriaBuilderFactory.create(entityManager, Deal.class);

    cb.where("dynamicLifeCycle.workflowInstance.currentStatus").in(portfolioAndExitedStatusList)
        .where("investmentTypeParameter.investmentType").notEq(DealTypeEnum.FOLLOWONINV)
        .whereOr()
        .where("confidential").eq(false)
        .where("confidential").eq(true)
        .endOr()
        .orderByAsc("company.name")
        .orderByDesc("creationDate");

    CriteriaBuilder<DealView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(DealView.class), cb);

    List<DealView> dealViews = viewCriteriaBuilder.getResultList();

    return dealViews.stream().map(dealMapper::dealViewDtoToDeal).collect(Collectors.toList());

  }

  // ==================== Fund Comparison Helpers ====================

  @Override
  public FundComparisonModelDTO buildFundComparison(FundDto fund1, FundDto fund2,
                                                    FundCompaniesMetricsDto metrics1,
                                                    FundCompaniesMetricsDto metrics2,
                                                    String fundName1, String fundName2) {
    DetailsComparison detailsComparison = buildDetailsComparison(fund1, fund2, fundName1, fundName2);
    MetricsComparison metricsComparison = buildMetricsComparison(metrics1, metrics2, fundName1, fundName2);
    GlobalComparison globalComparison = buildGlobalComparison(detailsComparison, metricsComparison);

    return FundComparisonModelDTO.builder()
        .detailsComparison(detailsComparison)
        .metricsComparison(metricsComparison)
        .globalComparison(globalComparison)
        .build();
  }

  @Override
  public DetailsComparison buildDetailsComparison(FundDto fund1, FundDto fund2, String fundName1, String fundName2) {
    String fund1Type = fund1.getFundType() != null ? fund1.getFundType().getValue() : "N/A";
    String fund2Type = fund2.getFundType() != null ? fund2.getFundType().getValue() : "N/A";

    String fund1Status = fund1.getFundStatus() != null ? fund1.getFundStatus().getValue() : "N/A";
    String fund2Status = fund2.getFundStatus() != null ? fund2.getFundStatus().getValue() : "N/A";

    String currency1 = fund1.getCurrency() != null ? fund1.getCurrency().getName() : "N/A";
    String currency2 = fund2.getCurrency() != null ? fund2.getCurrency().getName() : "N/A";

    return DetailsComparison.builder()
        .fund1Name(fundName1)
        .fund2Name(fundName2)
        .fund1Type(fund1Type)
        .fund2Type(fund2Type)
        .fund1Status(fund1Status)
        .fund2Status(fund2Status)
        .fund1Amount(fund1.getAmount())
        .fund2Amount(fund2.getAmount())
        .currencyFund1(currency1)
        .currencyFund2(currency2)
        .fund1FirstClosing(formatDate(fund1.getFirstClosingDate()))
        .fund2FirstClosing(formatDate(fund2.getFirstClosingDate()))
        .fund1CommitmentEnd(formatDate(fund1.getEndOfCommitmentPeriodDate()))
        .fund2CommitmentEnd(formatDate(fund2.getEndOfCommitmentPeriodDate()))
        .fund1FollowonEnd(formatDate(fund1.getEndOfFollowonPeriodDate()))
        .fund2FollowonEnd(formatDate(fund2.getEndOfFollowonPeriodDate()))
        .fund1TermDate(formatDate(fund1.getFundTermDate()))
        .fund2TermDate(formatDate(fund2.getFundTermDate()))
        .fund1CoInvestmentPolicy(fund1.getCoInvestmentPolicy() != null ? fund1.getCoInvestmentPolicy() : "N/A")
        .fund2CoInvestmentPolicy(fund2.getCoInvestmentPolicy() != null ? fund2.getCoInvestmentPolicy() : "N/A")
        .fund1CrossInvestmentPolicy(fund1.getCrossInvestmentPolicy() != null ? fund1.getCrossInvestmentPolicy() : "N/A")
        .fund2CrossInvestmentPolicy(fund2.getCrossInvestmentPolicy() != null ? fund2.getCrossInvestmentPolicy() : "N/A")
        .fund1HurdleRate(fund1.getHurdleRate() != null ? fund1.getHurdleRate() : "N/A")
        .fund2HurdleRate(fund2.getHurdleRate() != null ? fund2.getHurdleRate() : "N/A")
        .fund1CarriedInterest(fund1.getCarriedInterestArrangement() != null ? fund1.getCarriedInterestArrangement() : "N/A")
        .fund2CarriedInterest(fund2.getCarriedInterestArrangement() != null ? fund2.getCarriedInterestArrangement() : "N/A")
        .fund1CapOnFundExpenses(fund1.getCapOnFundExpenses() != null ? fund1.getCapOnFundExpenses() : "N/A")
        .fund2CapOnFundExpenses(fund2.getCapOnFundExpenses() != null ? fund2.getCapOnFundExpenses() : "N/A")
        .fund1CapOnOrgExpenses(fund1.getCapOnOrganisationalExpenses() != null ? fund1.getCapOnOrganisationalExpenses() : "N/A")
        .fund2CapOnOrgExpenses(fund2.getCapOnOrganisationalExpenses() != null ? fund2.getCapOnOrganisationalExpenses() : "N/A")
        .build();
  }

  @Override
  public MetricsComparison buildMetricsComparison(FundCompaniesMetricsDto metrics1,
                                                  FundCompaniesMetricsDto metrics2,
                                                  String fundName1, String fundName2) {
    int companiesNum1 = metrics1 != null ? metrics1.getCompaniesNumber() : 0;
    int companiesNum2 = metrics2 != null ? metrics2.getCompaniesNumber() : 0;
    int companiesDiff = companiesNum1 - companiesNum2;
    double companiesRatio = companiesNum2 != 0 ? (double) companiesNum1 / companiesNum2 : 0;

    int exitedNum1 = metrics1 != null ? metrics1.getExitedNumber() : 0;
    int exitedNum2 = metrics2 != null ? metrics2.getExitedNumber() : 0;
    int exitedDiff = exitedNum1 - exitedNum2;
    double exitedRatio = exitedNum2 != 0 ? (double) exitedNum1 / exitedNum2 : 0;

    double totalInvested1 = metrics1 != null ? metrics1.getTotalInvested() : 0;
    double totalInvested2 = metrics2 != null ? metrics2.getTotalInvested() : 0;
    double totalInvestedDiff = totalInvested1 - totalInvested2;
    double totalInvestedRatio = totalInvested2 != 0 ? totalInvested1 / totalInvested2 : 0;

    double avgTicket1 = metrics1 != null ? metrics1.getInvestmentTicket() : 0;
    double avgTicket2 = metrics2 != null ? metrics2.getInvestmentTicket() : 0;
    double avgTicketDiff = avgTicket1 - avgTicket2;
    double avgTicketRatio = avgTicket2 != 0 ? avgTicket1 / avgTicket2 : 0;

    double committedCap1 = metrics1 != null ? metrics1.getCommitedCapital() : 0;
    double committedCap2 = metrics2 != null ? metrics2.getCommitedCapital() : 0;
    double committedCapDiff = committedCap1 - committedCap2;
    double committedCapRatio = committedCap2 != 0 ? committedCap1 / committedCap2 : 0;

    return MetricsComparison.builder()
        .fund1Name(fundName1)
        .fund2Name(fundName2)
        .fund1CompaniesNumber(companiesNum1)
        .fund2CompaniesNumber(companiesNum2)
        .fund1ExitedNumber(exitedNum1)
        .fund2ExitedNumber(exitedNum2)
        .fund1TotalInvested(totalInvested1)
        .fund2TotalInvested(totalInvested2)
        .fund1InvestmentTicket(avgTicket1)
        .fund2InvestmentTicket(avgTicket2)
        .fund1CommittedCapital(committedCap1)
        .fund2CommittedCapital(committedCap2)
        .companiesNumberDifference(companiesDiff)
        .companiesNumberRatio(companiesRatio)
        .exitedNumberDifference(exitedDiff)
        .exitedNumberRatio(exitedRatio)
        .totalInvestedDifference(totalInvestedDiff)
        .totalInvestedRatio(totalInvestedRatio)
        .investmentTicketDifference(avgTicketDiff)
        .investmentTicketRatio(avgTicketRatio)
        .committedCapitalDifference(committedCapDiff)
        .committedCapitalRatio(committedCapRatio)
        .build();
  }

  @Override
  public GlobalComparison buildGlobalComparison(DetailsComparison details,
                                                MetricsComparison metrics) {
    String sizeComparison = buildSizeComparison(details, metrics);
    String portfolioMaturityComparison = buildPortfolioMaturityComparison(metrics);
    String investmentActivityComparison = buildInvestmentActivityComparison(metrics);
    String capitalEfficiencyComparison = buildCapitalEfficiencyComparison(metrics);
    String riskProfileComparison = buildRiskProfileComparison(details);
    String strategicFocusComparison = buildStrategicFocusComparison(details);
    String fund1Strengths = buildFundStrengths(details, metrics, true);
    String fund2Strengths = buildFundStrengths(details, metrics, false);
    String recommendations = buildRecommendations(metrics, details);
    String overallAssessment = buildOverallAssessment(metrics, details);

    return GlobalComparison.builder()
        .sizeComparison(sizeComparison)
        .portfolioMaturityComparison(portfolioMaturityComparison)
        .investmentActivityComparison(investmentActivityComparison)
        .capitalEfficiencyComparison(capitalEfficiencyComparison)
        .riskProfileComparison(riskProfileComparison)
        .strategicFocusComparison(strategicFocusComparison)
        .fund1KeyStrengths(fund1Strengths)
        .fund2KeyStrengths(fund2Strengths)
        .recommendations(recommendations)
        .overallAssessment(overallAssessment)
        .build();
  }

  @Override
  public String buildSizeComparison(DetailsComparison details,
                                    MetricsComparison metrics) {
    Double amount1 = details.getFund1Amount();
    Double amount2 = details.getFund2Amount();

    if (amount1 == null || amount2 == null) {
      return "Fund sizes: Unable to compare due to missing data.";
    }

    if (amount1.equals(amount2)) {
      return String.format("Both funds have the same target amount: %,.0f", amount1);
    }

    if (amount1 > amount2) {
      double ratio = (amount1 / amount2);
      double percentage = ((amount1 - amount2) / amount2) * 100;
      return String.format("%s is %,.0f (%%.1f%%) larger than %s. Ratio: %.2f:1",
              details.getFund1Name(), (amount1 - amount2), percentage, details.getFund2Name(), ratio).
          replace(".1f", ".1f");
    } else {
      double ratio = (amount2 / amount1);
      double percentage = ((amount2 - amount1) / amount1) * 100;
      return String.format("%s is %,.0f (%%.1f%%) larger than %s. Ratio: %.2f:1",
              details.getFund2Name(), (amount2 - amount1), percentage, details.getFund1Name(), ratio).
          replace(".1f", ".1f");
    }
  }

  @Override
  public String buildPortfolioMaturityComparison(MetricsComparison metrics) {
    int companies1 = metrics.getFund1CompaniesNumber();
    int exited1 = metrics.getFund1ExitedNumber();
    int companies2 = metrics.getFund2CompaniesNumber();
    int exited2 = metrics.getFund2ExitedNumber();

    double exitRatio1 = companies1 > 0 ? ((double) exited1 / companies1) * 100 : 0;
    double exitRatio2 = companies2 > 0 ? ((double) exited2 / companies2) * 100 : 0;

    StringBuilder sb = new StringBuilder();
    sb.append(String.format("%s has %d companies with %d exits (%.1f%% exit rate). ",
        metrics.getFund1Name(), companies1, exited1, exitRatio1));
    sb.append(String.format("%s has %d companies with %d exits (%.1f%% exit rate). ",
        metrics.getFund2Name(), companies2, exited2, exitRatio2));

    if (exitRatio1 > exitRatio2) {
      sb.append(String.format("%s shows higher portfolio maturity with a %.1f%% higher exit rate.",
          metrics.getFund1Name(), (exitRatio1 - exitRatio2)));
    } else if (exitRatio2 > exitRatio1) {
      sb.append(String.format("%s shows higher portfolio maturity with a %.1f%% higher exit rate.",
          metrics.getFund2Name(), (exitRatio2 - exitRatio1)));
    } else {
      sb.append("Both funds have similar portfolio maturity levels.");
    }

    return sb.toString();
  }

  @Override
  public String buildInvestmentActivityComparison(MetricsComparison metrics) {
    double invested1 = metrics.getFund1TotalInvested();
    double invested2 = metrics.getFund2TotalInvested();
    int companies1 = metrics.getFund1CompaniesNumber();
    int companies2 = metrics.getFund2CompaniesNumber();

    StringBuilder sb = new StringBuilder();
    sb.append(String.format("%s has invested %,.0f across %d companies. ",
        metrics.getFund1Name(), invested1, companies1));
    sb.append(String.format("%s has invested %,.0f across %d companies. ",
        metrics.getFund2Name(), invested2, companies2));

    double ratio = invested2 != 0 ? invested1 / invested2 : 0;
    if (ratio > 1.1) {
      sb.append(String.format("%s demonstrates %.1f%% higher investment activity.",
          metrics.getFund1Name(), ((ratio - 1) * 100)));
    } else if (ratio < 0.9) {
      sb.append(String.format("%s demonstrates %.1f%% higher investment activity.",
          metrics.getFund2Name(), ((1 / ratio - 1) * 100)));
    } else {
      sb.append("Both funds have comparable investment activity levels.");
    }

    return sb.toString();
  }

  @Override
  public String buildCapitalEfficiencyComparison(MetricsComparison metrics) {
    if (metrics.getFund1CompaniesNumber() == 0 || metrics.getFund2CompaniesNumber() == 0) {
      return "Unable to assess capital efficiency due to insufficient portfolio data.";
    }

    double capPerCompany1 = metrics.getFund1TotalInvested() / metrics.getFund1CompaniesNumber();
    double capPerCompany2 = metrics.getFund2TotalInvested() / metrics.getFund2CompaniesNumber();

    StringBuilder sb = new StringBuilder();
    sb.append(String.format("%s invests an average of %,.0f per company. ",
        metrics.getFund1Name(), capPerCompany1));
    sb.append(String.format("%s invests an average of %,.0f per company. ",
        metrics.getFund2Name(), capPerCompany2));

    double ratio = capPerCompany2 != 0 ? capPerCompany1 / capPerCompany2 : 0;
    if (ratio > 1.1) {
      sb.append(String.format("%s demonstrates higher capital per investment opportunity (%.1f%% higher).",
          metrics.getFund1Name(), ((ratio - 1) * 100)));
    } else if (ratio < 0.9) {
      sb.append(String.format("%s demonstrates higher capital per investment opportunity (%.1f%% higher).",
          metrics.getFund2Name(), ((1 / ratio - 1) * 100)));
    } else {
      sb.append("Both funds have similar capital efficiency ratios.");
    }

    return sb.toString();
  }

  @Override
  public String buildRiskProfileComparison(DetailsComparison details) {
    StringBuilder sb = new StringBuilder();

    String coInvest1 = details.getFund1CoInvestmentPolicy();
    String coInvest2 = details.getFund2CoInvestmentPolicy();
    String crossInvest1 = details.getFund1CrossInvestmentPolicy();
    String crossInvest2 = details.getFund2CrossInvestmentPolicy();

    sb.append(String.format("%s co-investment policy: %s. ", details.getFund1Name(), coInvest1));
    sb.append(String.format("%s co-investment policy: %s. ", details.getFund2Name(), coInvest2));

    if (!crossInvest1.equals("N/A")) {
      sb.append(String.format("%s cross-investment policy: %s. ", details.getFund1Name(), crossInvest1));
    }
    if (!crossInvest2.equals("N/A")) {
      sb.append(String.format("%s cross-investment policy: %s. ", details.getFund2Name(), crossInvest2));
    }

    return sb.toString();
  }

  @Override
  public String buildStrategicFocusComparison(DetailsComparison details) {
    StringBuilder sb = new StringBuilder();

    String hurdle1 = details.getFund1HurdleRate();
    String hurdle2 = details.getFund2HurdleRate();
    String carried1 = details.getFund1CarriedInterest();
    String carried2 = details.getFund2CarriedInterest();

    sb.append(String.format("%s hurdle rate: %s. ", details.getFund1Name(), hurdle1));
    sb.append(String.format("%s hurdle rate: %s. ", details.getFund2Name(), hurdle2));

    if (!carried1.equals("N/A")) {
      sb.append(String.format("%s carried interest: %s. ", details.getFund1Name(), carried1));
    }
    if (!carried2.equals("N/A")) {
      sb.append(String.format("%s carried interest: %s. ", details.getFund2Name(), carried2));
    }

    return sb.toString();
  }

  @Override
  public String buildFundStrengths(DetailsComparison details,
                                   MetricsComparison metrics,
                                   boolean isFund1) {
    StringBuilder strengths = new StringBuilder();
    String fundName = isFund1 ? details.getFund1Name() : details.getFund2Name();

    int companies = isFund1 ? metrics.getFund1CompaniesNumber() : metrics.getFund2CompaniesNumber();
    int exited = isFund1 ? metrics.getFund1ExitedNumber() : metrics.getFund2ExitedNumber();
    double invested = isFund1 ? metrics.getFund1TotalInvested() : metrics.getFund2TotalInvested();
    Double amount = isFund1 ? details.getFund1Amount() : details.getFund2Amount();

    strengths.append("- ").append(fundName).append(" strengths: ");

    if (amount != null && amount > 0) {
      strengths.append(String.format("Target raise of %,.0f. ", amount));
    }

    if (companies > 0) {
      strengths.append(String.format("Active portfolio of %d companies. ", companies));
    }

    if (exited > 0) {
      double exitRate = (double) exited / companies * 100;
      strengths.append(String.format("Demonstrated exit capability with %d successful exits (%.1f%% exit rate). ", exited, exitRate));
    }

    if (invested > 0) {
      strengths.append(String.format("Significant capital deployment: %,.0f invested.", invested));
    }

    return strengths.toString();
  }

  @Override
  public String buildRecommendations(MetricsComparison metrics,
                                     DetailsComparison details) {
    StringBuilder recommendations = new StringBuilder();

    int companies1 = metrics.getFund1CompaniesNumber();
    int companies2 = metrics.getFund2CompaniesNumber();

    if (companies1 == 0 && companies2 == 0) {
      recommendations.append("Both funds are in early stage. Monitor portfolio development.");
    } else if (companies1 > companies2) {
      recommendations.append(String.format("%s has a more developed portfolio. Consider it for established fund characteristics.",
          metrics.getFund1Name()));
    } else if (companies2 > companies1) {
      recommendations.append(String.format("%s has a more developed portfolio. Consider it for established fund characteristics.",
          metrics.getFund2Name()));
    }

    return recommendations.toString();
  }

  @Override
  public String buildOverallAssessment(MetricsComparison metrics,
                                       DetailsComparison details) {
    StringBuilder assessment = new StringBuilder();

    assessment.append("Overall Assessment: ");
    assessment.append(String.format("Both %s and %s are active investment vehicles in the portfolio. ",
        details.getFund1Name(), details.getFund2Name()));

    double ratio1 = metrics.getTotalInvestedRatio();
    if (ratio1 > 1.2) {
      assessment.append(String.format("%s demonstrates significantly higher capital deployment and portfolio size.",
          metrics.getFund1Name()));
    } else if (ratio1 < 0.833) {
      assessment.append(String.format("%s demonstrates significantly higher capital deployment and portfolio size.",
          metrics.getFund2Name()));
    } else {
      assessment.append("Both funds operate at comparable scales with balanced portfolios.");
    }

    return assessment.toString();
  }

  // ==================== Utility Helpers ====================

  @Override
  public String formatDate(Date date) {
    if (date == null) {
      return "N/A";
    }
    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
    return sdf.format(date);
  }

  @Override
  public String buildRegionString(List<LocationDto> locations) {
    if (locations == null || locations.isEmpty()) {
      return "N/A";
    }
    
    StringBuilder regions = new StringBuilder();
    boolean hasValidRegion = false;
    
    for (int i = 0; i < locations.size(); i++) {
      String locationName = locations.get(i).getName();
      if (locationName != null && !locationName.trim().isEmpty()) {
        if (hasValidRegion) regions.append(", ");
        regions.append(locationName.trim());
        hasValidRegion = true;
      }
    }
    
    return hasValidRegion ? regions.toString() : "N/A";
  }

  @Override
  public String getRegionStringWithFallback(List<LocationDto> dtoLocations, Long fundId) {
    String regionString = buildRegionString(dtoLocations);
    if (!regionString.equals("N/A")) {
      return regionString;
    }
    
    if (fundId != null && fundId > 0) {
      try {
        Fund fund = fundRepository.findById(fundId).orElse(null);
        List<String> regionNames = new ArrayList<>();
        
        if (fund != null && fund.getFundRegion() != null) {
          for (Location location : fund.getFundRegion()) {
            if (location != null) {
              LocationDto locationDto = location.toLocationDto();
              if (locationDto != null && locationDto.getName() != null) {
                regionNames.add(locationDto.getName().trim());
              }
            }
          }
        }
        
        if (!regionNames.isEmpty()) {
          return String.join(", ", regionNames);
        }
      } catch (Exception e) {
        logger.debug("Error fetching regions from repository for fund ID: {}", fundId, e);
      }
    }
    
    return "N/A";
  }

  @Override
  @Transactional(readOnly = true)
  public Long getFundIdFromName(String fundName) {
    try {
      List<FundNameDto> funds = getFundList(fundName);
      if (!funds.isEmpty()) {
        return funds.get(0).getId();
      }
    } catch (Exception e) {
      logger.warn("Error retrieving fund ID for name: {}", fundName, e);
    }
    return null;
  }

  @Override
  public List<String> filterFundsByRegionUsingDTOs(FundFilterCriteriaDto filterCriteria) {
    List<String> result = new ArrayList<>();
    
    List<FundNameDto> allFunds = getFundList("");
    
    logger.debug("filterFundsByRegionUsingDTOs: Starting filter with {} all funds and regions: {}", 
                  allFunds.size(), filterCriteria.getCountries());
    
    for (FundNameDto fundNameDto : allFunds) {
      if (!canAccessFund(fundNameDto.getId())) {
        continue;
      }
      
      FundDto fundDto = getFundById(fundNameDto.getId(), null);
      if (fundDto == null) {
        continue;
      }
      
      List<String> fundRegionNames = new ArrayList<>();
      if (fundDto.getFundRegion() != null && !fundDto.getFundRegion().isEmpty()) {
        for (LocationDto locationDto : fundDto.getFundRegion()) {
          if (locationDto.getName() != null) {
            fundRegionNames.add(locationDto.getName().trim());
          }
        }
      }
      
      if (fundRegionNames.isEmpty()) {
        try {
          Fund fund = fundRepository.findById(fundNameDto.getId()).orElse(null);
          if (fund != null && fund.getFundRegion() != null) {
            for (Location location : fund.getFundRegion()) {
              if (location != null) {
                LocationDto locationDto = location.toLocationDto();
                if (locationDto != null && locationDto.getName() != null) {
                  fundRegionNames.add(locationDto.getName().trim());
                }
              }
            }
          }
        } catch (Exception e) {
          logger.debug("Error fetching regions from repository for fund ID: {}", fundNameDto.getId(), e);
        }
      }
      
      logger.debug("Fund '{}' (ID: {}) has regions: {}", fundNameDto.getName(), fundNameDto.getId(), fundRegionNames);
      
      if (!matchesRegionFilter(fundRegionNames, filterCriteria.getCountries())) {
        logger.debug("Fund '{}' does not match region criteria", fundNameDto.getName());
        continue;
      }
      
      logger.debug("Fund '{}' MATCHED region criteria", fundNameDto.getName());
      result.add(fundNameDto.getName());
    }
    
    logger.debug("filterFundsByRegionUsingDTOs: Returned {} results", result.size());
    return result;
  }

  @Override
  public boolean matchesRegionFilter(List<String> fundRegionNames, List<String> regionFilters) {
    if (regionFilters == null || regionFilters.isEmpty()) {
      return true;
    }
    
    if (fundRegionNames == null || fundRegionNames.isEmpty()) {
      logger.debug("matchesRegionFilter: Fund has no regions");
      return false;
    }
    
    for (String fundRegionName : fundRegionNames) {
      if (fundRegionName != null) {
        for (String filterRegion : regionFilters) {
          if (filterRegion != null) {
            boolean matches = fundRegionName.equalsIgnoreCase(filterRegion.trim());
            logger.debug("matchesRegionFilter: Comparing '{}' with '{}' = {}", 
                          fundRegionName, filterRegion.trim(), matches);
            if (matches) {
              return true;
            }
          }
        }
      }
    }
    
    logger.debug("matchesRegionFilter: No matching regions found");
    return false;
  }

  @Override
  public boolean matchesStringList(String value, List<String> filters) {
    if (value == null || filters == null || filters.isEmpty()) {
      return value == null ? filters == null || filters.isEmpty() : false;
    }
    
    for (String filter : filters) {
      if (filter != null && value.equalsIgnoreCase(filter.trim())) {
        return true;
      }
    }
    return false;
  }

  @Override
  public String getFundStatusValue(FundDto fund) {
    if (fund.getFundStatus() != null && fund.getFundStatus().getValue() != null) {
      return fund.getFundStatus().getValue();
    }
    if (fund.getFundStatusParameter() != null && fund.getFundStatusParameter().getValue() != null) {
      return fund.getFundStatusParameter().getValue();
    }
    return null;
  }

  @Override
  public List<AlertDto> getAlertsForFund(String fundName, String alertType) {
    if (fundName == null || fundName.trim().isEmpty()) {
      logger.error("getAlertsForFund: fund name cannot be null or empty");
      return new ArrayList<>();
    }

    List<FundNameDto> funds = getFundList(fundName);
    if (funds.isEmpty()) {
      logger.warn("getAlertsForFund: no fund found with name '{}'", fundName);
      return new ArrayList<>();
    }
    if (funds.size() > 1) {
      logger.warn("getAlertsForFund: multiple funds found with name '{}', using first match", fundName);
    }

    FundNameDto fundNameDto = funds.get(0);
    Long fundId = fundNameDto.getId();

    if (!canAccessFund(fundId)) {
      logger.warn("getAlertsForFund: user does not have access to fund '{}'", fundName);
      return new ArrayList<>();
    }

    AlertFilter filter = new com.africinvest.erp.domain.company.AlertFilter();
    ResultListWrapper<com.africinvest.erp.dto.company.AlertDto> result =
        alertService.getAlertsPage(filter, PageRequest.of(0, 5000), new SpecificationConfig(), alertType);

    if (result == null || result.getResults() == null || result.getResults().isEmpty()) {
      return new ArrayList<>();
    }

    List<com.africinvest.erp.dto.company.AlertDto> fundAlerts = new ArrayList<>();
    for (com.africinvest.erp.dto.company.AlertDto alert : result.getResults()) {
      if (alert.getRelatedTo() != null) {
        for (com.africinvest.erp.dto.crm.AfricinvestEntityDto entity : alert.getRelatedTo()) {
          if (fundId.equals(entity.getId())) {
            fundAlerts.add(alert);
            break;
          }
        }
      }
    }

    logger.info("getAlertsForFund: retrieved {} alerts for fund '{}' (type: {})", fundAlerts.size(), fundName, alertType);
    return fundAlerts;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ValuationHistoryDto> getValuationHistoryDtos(Long fundId) {
    List<com.africinvest.erp.domain.fund.ValuationHistory> histories =
        valuationHistoryRepository.findByFundId(fundId);
    if (histories == null || histories.isEmpty()) {
      return new ArrayList<>();
    }
    histories.sort((v1, v2) -> v1.getCalculationDate().compareTo(v2.getCalculationDate()));
    List<ValuationHistoryDto> dtos = new ArrayList<>();
    for (com.africinvest.erp.domain.fund.ValuationHistory v : histories) {
      dtos.add(fundMapper.valuationHistoryToValuationHistoryDto(v));
    }
    return dtos;
  }

}
