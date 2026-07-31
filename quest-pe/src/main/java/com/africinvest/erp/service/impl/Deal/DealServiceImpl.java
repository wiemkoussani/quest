package com.africinvest.erp.service.impl.Deal;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.deal.DealMiniModelDTO;
import com.africinvest.erp.agentic.model.deal.DealWorkflowHistoryModelDTO;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.custom.DealSpecificationException;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.accessRights.SharingRuleRepository;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.company.AlertEmailParamsRepository;
import com.africinvest.erp.repository.company.ExitOutlookRepository;
import com.africinvest.erp.repository.complianceAlert.DealRuleAlertNotificationRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.loan.LoanPortionRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.receivable.ReceivableEmailParamsRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.searchHistory.SearchHistoryRepository;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.WatchListSpecification;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MoreInformationRequestRepository;
import com.africinvest.erp.repository.task.TaskFormDealFieldsRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Deal.*;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.UserManagement.IRoleService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.checklist.IChecklistInstanceService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.forum.IPostService;
import com.africinvest.erp.service.impl.Deal.DealWorkflowServiceImpl.WorkflowData;
import com.africinvest.erp.service.impl.importExcel.DealImportParameters;
import com.africinvest.erp.service.process.IDealProcessInstanceService;
import com.africinvest.erp.views.DealView;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.ProjectionService;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.hibernate.engine.spi.EntityEntry;
import org.hibernate.engine.spi.SessionImplementor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import java.lang.reflect.Field;
import java.util.*;

@Slf4j
@Service
@EnableAsync
@RequiredArgsConstructor
public class DealServiceImpl implements IDealService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final DealRepository dealRepository;
    private final FollowOnDealRepository followOnDealRepository;
    private final InvestmentEntityRepository investmentEntityRepository;
    private final ExitOutlookRepository exitOutlookRepository;
    private final FundCashflowRepository fundCashflowRepo;
    private final DealLifeCycleRepository dealLifeCycleRepository;
    private final FeesRepository feesRepository;
    private final CheckListRepository checkListRepository;
    private final StatusModificationRequestRepository statusModificationRepository;
    private final SessionBean sessionBean;
    private final ValidationRequestRepository validationRequestRepository;
    private final DocumentRepository documentRepository;
    private final FundRepository fundRepository;
    private final ParameterMapper parameterMapper;
    private final TeamMemberInstanceRepository teamMemberInstanceRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final DynamicDealTeamRepository dynamicDealTeamRepository;
    private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
    private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
    private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
    private final AIUserRepository aiUserRepository;
    private final ChecklistDataRepository checklistDataRepository;
    private final MoreInformationRequestRepository moreInformationRequestRepository;
    private final IcApprovalRepository icApprovalRepository;
    private final SubIcApprovalRepository subIcApprovalRepository;
    private final StakeholderRepository stakeholderRepository;
    private final ManualTaskRepository manualTaskRepository;
    private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
    private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
    private final RoleRepository roleRepository;
    private final ReceivableEmailParamsRepository receivableEmailParamsRepository;
    private final AlertEmailParamsRepository alertEmailParamsRepository;
    private final ReceivableRepository receivableRepository;
    private final LoanRepository loanRepository;
    private final MainTermsRepository mainTermsRepository;
    private final LoanPortionRepository loanPortionRepository;
    private final FundCashflowRepository fundCashflowRepository;
    private final ESGActionPlanRepository esgActionPlanRepository;
    private final CommitteeTopicRepository committeeTopicRepository;
    private final CommitteeFollowUpRepository committeeFollowUpRepository;
    private final CurrencyRepository currencyRepository;
    private final CompanyMapper companyMapper;
    private final CurrencyMapper currencyMapper;
    private final DealCompanyMapper dealCompanyMapper;
    private final DealMapper dealMapper;
    private final DealOverviewMapper dealOverviewMapper;
    private final DealSnapshotMapper dealSnapshotMapper;
    private final IComplianceRuleService ruleService;
    private final IDealTeamService dealTeamService;
    private final ISubmittedFormService submittedFormService;
    private final IDealSourceService dealSourceService;
    private final InvestmentEntityMapper investmentEntityMapper;
    private final IPostService postService;
    private final ITeamMapService teamMapService;
    private final DealCompanyParametersMapper dealCompanyParametersMapper;
    private final IAccessRightsSpecificationService accessRightsSpecificationService;
    private final UserDynamicLinkRepository userDynamicLinkRepository;
    private final IChecklistInstanceService checklistInstanceService;
    private final EntityViewManager entityViewManager;
    private final CriteriaBuilderFactory criteriaBuilderFactory;
    private final ProjectionService projectionService;
    private final DealPortfolioPerformanceHistoryRepository performanceHistoryRepository;
    private final DealSignatureAndApprovalRepository dealSignatureAndApprovalRepository;
    private final OtherDealParameterRepository otherDealParameterRepository;
    private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository;
    private final PresenceFormTopicRepository presenceFormTopicRepository;
    private final DynamicLifeCycleRepository dynamicLifeCycleRepository;
    private final AlertAssigneeRepository alertAssigneeRepository;
    private final CommitteeMeetingRepository committeeMeetingRepository;
    private final SignatureRepository signatureRepository;
    private final PresenceFormRepository presenceFormRepository;
    private final DealRuleAlertNotificationRepository dealRuleAlertNotificationRepository;
    private final HeldHistoryRepository heldHistoryRepository;
    private final DealDynamicParameterRepository dealDynamicParameterRepository;
    private final KeyFiguresRepository keyFiguresRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final PostRepository postRepository;
    private final ConditionFollowUpRepository conditionFollowUpRepository;

    @Lazy
    private final IWorkflowService workflowService;
    @Lazy
    private final WorkflowDefinitionMapper workflowDefinitionMapper;
    private final IMetricsAllocationRulesService metricsAllocationRulesService;
    @Lazy
    private final DealImportParameters dealImportParameters;
    @Lazy
    private final IDealSpecificationProviderService dealServiceProvider;
    @Lazy
    private final ICompanyDealService companyDealService;
    @Lazy
    private final IRoleService roleService;
    @Lazy
    private final IDealLifeCycleMailSenderFacadeService iMailSender;
    private final SharingRuleRepository sharingRuleRepository;
    private final PortfolioHistoryRepository portfolioHistoryRepository;
    private final PortfolioPerformanceSimulationHistoryRepository portfolioPerformanceSimulationHistoryRepository;
    private final DynamicLinkRepository dynamicLinkRepo;
    @Lazy
    private final IDealWorkflowService dealWorkflowService;
    @Lazy
    private final IComplianceAlertService complianceAlertService;
    private final IDealProcessInstanceService dealProcessInstanceService;
    private final SpecificationUtilsService specificationUtilsService;
    @Value("${application.globalFundBehavior}")
    private boolean isGlobalFundBehavior;
    @PersistenceContext
    private EntityManager entityManager;
    // Hotfix - get CompanyId From SummaryId
    private List<String> watchListSearchFields = new ArrayList<>(
            Arrays.asList("company.name", "company.shortName", "firstInvestment.investmentEntity.shortName", "company.sectors.genericName",
                    "company.country.genericName", "company.office.officeName", "sourceName"));

    public static Specification<Deal> hasDealNames(List<String> dealNames) {
        return (root, query, builder) -> {
            if (dealNames == null || dealNames.isEmpty()) {
                return builder.conjunction();
            }

            Join<Deal, Company> companyJoin = root.join("company", JoinType.LEFT);
            Join<Deal, InvestmentEntity> firstInvJoin = root.join("firstInvestment", JoinType.LEFT);
            Join<InvestmentEntity, InvestmentEntity> invEntityJoin =
                    firstInvJoin.join("investmentEntity", JoinType.LEFT);

            Expression<String> dealNameExpr = builder.concat(
                    builder.concat(
                            builder.coalesce(companyJoin.get("name"), ""),
                            "_"
                    ),
                    builder.coalesce(invEntityJoin.get("shortName"), "(Unspecified_Fund)")
            );

            return dealNameExpr.in(dealNames);
        };
    }

    public static Specification<Deal> hasDealTypes(List<DealTypeEnum> dealTypes) {
        return (root, query, builder) -> {
            if (dealTypes == null || dealTypes.isEmpty()) {
                return builder.conjunction();
            }

            Join<Deal, InvestmentTypeParameter> join =
                    root.join("investmentTypeParameter", JoinType.LEFT);

            return join.get("investmentType").in(dealTypes);
        };
    }

    @Override
    @Transactional
    public Deal saveNewDeal(CompanyDealTeamWrapperDto companyAndDeal)
            throws WorkflowDefinitionIsNotComplete, GlobalFundException, FundNotFoundException, WorkflowDefinitionNotFoundException {
        Company company = companyDealService.getCompanyFromDeal(companyAndDeal);
        companyDealService.updateCompanyAndAESCategory(company, AfricinvestEntityCategoryEnum.DEAL, false);
        DealDto dealDto = companyAndDeal.getDeal();
        Deal dealDom = dealMapper.dealDtoToDeal(dealDto);
        DealDetailsDto dealExcelImportDetails = companyAndDeal.getDealExcelImportDetails();
        if (dealExcelImportDetails != null) {
            dealDom = dealMapper.dealDetailsDtoToDeal(dealExcelImportDetails);
            //Save CustomFields
            dealDom.setCustomKeyFigures(this.saveDealCustomFields(dealExcelImportDetails.getCustomKeyFigures()));
            dealDom.setCustomDealInfo(this.saveDealCustomFields(dealExcelImportDetails.getCustomDealInfo()));
            dealDom.setSubmittedForm(this.saveDealCustomFields(dealExcelImportDetails.getCustomDealOverview()));
            dealDom.setCustomValuationAtEntry(this.saveDealCustomFields(dealExcelImportDetails.getCustomValuationAtEntry()));
            companyDealService.updateCompanyCountriesOfOperation(company, dealExcelImportDetails);
        }
        dealDom.setCreationDate(new Date());
        dealDom.setCompany(company);
        if (dealDto.getSubStatus() != null) {
            dealDom.setSubStatus(parameterMapper.parameterDtoToParameter(dealDto.getSubStatus()));
        }
        dealSourceService.saveDealSources(dealDom, dealDto.getDealSources());
        Deal deal = dealRepository.save(dealDom);
        if (dealExcelImportDetails != null) {
            //Save OverviewFields plus CustomValuationAtEntry
            dealImportParameters.setOverviewFields(companyAndDeal, deal, company);
        }
        // dynamic LifeCycle Mgt
        WorkflowData workflowData = dealWorkflowService.getWorkflowData(companyAndDeal, dealDto, deal);

        deal.setDynamicLifeCycle(workflowData.dynamicLifeCycle());
        deal.setDynamicDealTeam(workflowData.dynamicDealTeam());

        //init checklist data
        initNewDealChecklistData(workflowData.lastWorkflowDefinition(), workflowData.workflowInstance());

        // save investing entities
        if (companyAndDeal.getDealExcelImportDetails() == null) {
            saveInvestments(dealDto, deal);
        }
        if (isGlobalFundBehavior) {
            InvestmentEntity globalInvestment = new InvestmentEntity();
            List<Fund> globalFunds = fundRepository.findByGlobalTrue();
            if (globalFunds.size() != 1) {
                throw new GlobalFundException();
            }
            globalInvestment.setInvestmentEntity(globalFunds.get(0));
            globalInvestment.setInvestmentSize(deal.getTicketSize());
            deal.setFirstInvestment(investmentEntityRepository.save(globalInvestment));
        }

        if (companyAndDeal.getTeam() != null) {
            try {
                dealTeamService.saveDealTeam(deal.getId(), companyAndDeal.getTeam());
            } catch (DealNotFoundException e) {
                // TODO Auto-generated catch block
                logger.error("An error occurred", e);
            }
        }

        DynamicDealTeam dynamicDealTeamToSave = dealTeamService.saveDynamicDealTeam(companyAndDeal, deal);
        teamMapService.updateDealTeamMap(dynamicDealTeamToSave);
        metricsAllocationRulesService.applyTemplateAllocationRules(deal.getCompany());
        return deal;

    }

    public void saveInvestments(DealDto dealDto, Deal deal) {
        InvestmentEntity firstInvestment;
        if (dealDto.getInvestments().getFirstInvestment() != null) {
            firstInvestment = investmentEntityMapper.investmentEntityDtoToInvestmentEntity(dealDto.getInvestments().getFirstInvestment());
            firstInvestment = investmentEntityRepository.save(firstInvestment);
            deal.setFirstInvestment(firstInvestment);
            if (firstInvestment.getInvestmentEntity() != null) {
                Fund fund = fundRepository.findById(firstInvestment.getInvestmentEntity().getId()).orElse(null);
                List<String> emails = new ArrayList<>();
                if (fund.getTeam() != null) {
                    emails.add(fund.getTeam().getEmail());
                    iMailSender.sendEmailCreationDeal(companyMapper.companyToCompanyDto(deal.getCompany()), fund.getShortName(), emails);
                }
            }
        }
        if (dealDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)) {
            dealDto.getInvestments().getCoInvestments().forEach(secondInvestmentDto -> {
                InvestmentEntity secondInvestment;
                secondInvestment = investmentEntityMapper.investmentEntityDtoToInvestmentEntity(secondInvestmentDto);
                secondInvestment = investmentEntityRepository.save(secondInvestment);
                if (secondInvestment.getInvestmentEntity() != null) {
                    Fund fund = fundRepository.findById(secondInvestment.getInvestmentEntity().getId()).orElse(null);
                    List<String> emails = new ArrayList<>();
                    if (fund.getTeam() != null) {
                        emails.add(fund.getTeam().getEmail());
                        iMailSender.sendEmailCreationDeal(companyMapper.companyToCompanyDto(deal.getCompany()), fund.getShortName(), emails);
                    }
                }
                deal.getCoInvestments().add(secondInvestment);
            });
        }
    }

    @Override
    @Transactional
    public Deal saveNewDeal(TaskOpportunityDto opportunity)
            throws WorkflowDefinitionIsNotComplete, GlobalFundException, FundNotFoundException, WorkflowDefinitionNotFoundException {

        Company company = companyDealService.getCompanyFromDeal(opportunity);
        if (opportunity.getCompanyDetails() != null && opportunity.getCompanyDetails().getSubmittedForm() != null) {
            opportunity.getCompanyDetails().getSubmittedForm().setId(null);
            opportunity.getCompanyDetails().getSubmittedForm().setSubmittedAt(null);
            opportunity.getCompanyDetails().getSubmittedForm().setUpdatedAt(null);

            opportunity.getCompanyDetails().getSubmittedForm().getCustomFieldValues().forEach(customFieldValueDto -> {
                customFieldValueDto.getId().setSubmittedFormId(null);
                customFieldValueDto.getValues().forEach(field -> field.setId(null));
            });
            company.setSubmittedForm(this.saveDealCustomFields(opportunity.getCompanyDetails().getSubmittedForm()));
        }

        companyDealService.updateCompanyAndAESCategory(company, AfricinvestEntityCategoryEnum.DEAL, false);

        DealDetailsDto dealDetailsDto = opportunity.getDealDetails();

        Deal dealDom = dealMapper.dealDetailsDtoToDeal(dealDetailsDto);

        if (dealDetailsDto != null && dealDetailsDto.getCustomDealOverview() != null) {
            dealDetailsDto.getCustomDealOverview().setId(null);
            dealDetailsDto.getCustomDealOverview().setSubmittedAt(null);
            dealDetailsDto.getCustomDealOverview().setUpdatedAt(null);
            dealDetailsDto.getCustomDealOverview().getCustomFieldValues().forEach(customFieldValueDto -> {
                customFieldValueDto.getId().setSubmittedFormId(null);
                customFieldValueDto.getValues().forEach(field -> field.setId(null));
            });
            dealDom.setSubmittedForm(this.saveDealCustomFields(dealDetailsDto.getCustomDealOverview()));
        }
        dealDom.setCreationDate(new Date());

        dealDom.setCompany(company);
        if (dealDetailsDto.getSubStatus() != null) {
            dealDom.setSubStatus(parameterMapper.parameterDtoToParameter(dealDetailsDto.getSubStatus()));
        }

        Deal deal = dealRepository.save(dealDom);

        saveOverviewMainTerms(dealDetailsDto, deal);

        dealImportParameters.setOverviewFields(opportunity, deal, company);

        WorkflowData workflowData = dealWorkflowService.getWorkflowData(opportunity, deal);

        //init checklist data
        initNewDealChecklistData(workflowData.lastWorkflowDefinition(), workflowData.workflowInstance());

        if (isGlobalFundBehavior) {
            InvestmentEntity globalInvestment = new InvestmentEntity();
            List<Fund> globalFunds = fundRepository.findByGlobalTrue();
            if (globalFunds.size() != 1) {
                throw new GlobalFundException();
            }
            globalInvestment.setInvestmentEntity(globalFunds.get(0));
            globalInvestment.setInvestmentSize(deal.getTicketSize());
            deal.setFirstInvestment(investmentEntityRepository.save(globalInvestment));
        }
        dealTeamService.saveDynamicDealTeamWithoutDynamicLinks(opportunity.getTeamMemberInstanceList(), deal);
        metricsAllocationRulesService.applyTemplateAllocationRules(deal.getCompany());
        return deal;

    }

    private void saveOverviewMainTerms(DealDetailsDto dealDetailsDto, Deal deal) {
        if (dealDetailsDto.getOverviewMainTerms() != null && dealDetailsDto.getOverviewMainTerms().getMainTerms() != null
                && !dealDetailsDto.getOverviewMainTerms().getMainTerms().isEmpty()) {
            List<MainTerm> mainTerms = new ArrayList<>();
            for (MainTermDto mainTerm1 : dealDetailsDto.getOverviewMainTerms().getMainTerms()) {
                MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
                mainTerm.setDeal(deal);
                mainTerms.add(mainTerm);
            }
            deal.getMainTerms().clear();
            deal.getMainTerms().addAll(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));

        }
    }

    private SubmittedForm saveDealCustomFields(SubmittedFormDto submittedFormDto) {
        SubmittedForm submittedForm = null;
        if (submittedFormDto != null) {
            submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(submittedFormDto);
        }
        return submittedForm;
    }

    private void initNewDealChecklistData(WorkflowDefinition lastWorkflowDefinition, WorkflowInstance workflowInstance) {
        List<ChecklistData> checklistDataList = new ArrayList<>();
        Set<ChecklistInstance> checklistInstanceList = checklistInstanceService.getWorkflowDefinitionChecklistInstances(lastWorkflowDefinition);
        checklistInstanceList.forEach(checklistInstance -> {
            ChecklistData newChecklistData = new ChecklistData();
            newChecklistData.setChecklistInstance(checklistInstance);
            newChecklistData.setWorkflowInstance(workflowInstance);
            newChecklistData.setSubmission("{}");
            newChecklistData.setSubmissionTime(new Date());
            checklistDataList.add(newChecklistData);
        });

        checklistDataRepository.saveAll(checklistDataList);
    }

    @Transactional
    public ResultListWrapper<DealViewDto> getDealPage(DealFilterDto filter, PageRequest page,
                                                      SpecificationConfig specificationConfig, String dealType, String displayedFollowOn) {
        Specification<Deal> specification =
                Specification.where(
                        new EntitySpecification<>(
                                dealServiceProvider.getDealSpecification(
                                        filter, dealType, displayedFollowOn, specificationConfig),
                                specificationConfig));

        AccessRightsDealSpecification accessRightsDealSpecification = accessRightsSpecificationService.getDealSpecification(
                PrivilegeLevelsConstants.LIST_ACCESS);
        specification = specification.and(accessRightsDealSpecification);

        List<DealView> deals = getDealViewsByIdIn(specification, page);
        List<DealViewDto> dealsDto = new ArrayList<>();
        for (DealView deal : deals) {
            dealsDto.add(dealCompanyMapper.dealViewTodealViewDto(deal));
        }
        Long count = dealRepository.count(specification.and(accessRightsDealSpecification));

        return new ResultListWrapper<>(count, dealsDto);
    }

    @Override
    public ResponseEntity<ResultListWrapper<DealViewDto>> getDealPage(String sortField, String order, String groupByField,
                                                                      String searchTerm,
                                                                      String dealType, String displayedFollowOn, DealFilterDto filter, PageRequest pageRequest) {
        ResponseEntity<ResultListWrapper<DealViewDto>> result;
        if (filter.getRuleId() == -1) {
            SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order, groupByField, searchTerm);
            result = new ResponseEntity<>(getDealPage(filter, pageRequest, specificationConfig, dealType, displayedFollowOn), HttpStatus.OK);
        } else {
            ResultListWrapper<DealViewDto> deals = ruleService.applyRulePageByIdWithConvertion(filter.getRuleId(), pageRequest,
                    filter.isApplyAccessRights());
            result = new ResponseEntity<>(deals, HttpStatus.OK);
        }
        return result;
    }

    @Override
    public List<Deal> getDealForModel(@Nullable List<Long> companyIds, @Nullable List<DealTypeEnum> dealTypes,
                                      @Nullable List<String> dealNames, @Nullable DealFilterDto filter, @Nullable String dealStatus) {
        // build specification
        Specification<Deal> specification = buildDealSpecificationWithAccessRightsForModel(filter, dealStatus)
                .and(hasDealNames(dealNames)
                        .and(hasDealTypes(dealTypes)
                                .and(hasCompanies(companyIds))
                        )
                );
        // retrieve deals by specification
        return getDealBySpecification(specification);

    }

    private Specification<Deal> buildDealSpecificationWithAccessRightsForModel(@Nullable DealFilterDto filter, @Nullable String dealStatus) {

        if (filter == null) {
            filter = new DealFilterDto();
        }
        if (dealStatus == null) {
            dealStatus = "all";
        }

        String displayedFollowOn = "false";

        SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");
        Specification<Deal> specification =
                Specification.where(
                        new EntitySpecification<>(
                                dealServiceProvider.getDealSpecification(
                                        filter, dealStatus, displayedFollowOn, specificationConfig),
                                specificationConfig));
        AccessRightsDealSpecification accessRightsDealSpecification = accessRightsSpecificationService.getDealSpecification(
                PrivilegeLevelsConstants.LIST_ACCESS);
        specification = specification.and(accessRightsDealSpecification);
        return specification;
    }

    private List<Deal> getDealBySpecification(Specification<Deal> specification) {
        try {
            return dealRepository.findAll(specification).stream().toList();
        } catch (Exception e) {
            throw new DealSpecificationException("Failed to execute deal query using specifications.", e);
        }
    }

    @Override
    public List<String> getDealNamesForModel(@Nullable String dealStatus) {
        DealFilterDto filter = new DealFilterDto();

        return getDealForModel(null, null, null, filter, dealStatus)
                .stream()
                .map(Deal::getDealName)
                .toList();
    }

    @Override
    public List<String> getDealStatus() {
        Specification<Deal> specification = buildDealSpecificationWithAccessRightsForModel(null, null);

        return fetchDealStatus(specification);
    }

    private List<String> fetchDealStatus(Specification<Deal> specification) {

        jakarta.persistence.criteria.CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> query = cb.createQuery(String.class);

        Root<Deal> root = query.from(Deal.class);

        // joins (same as your mapping path)
        Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle", JoinType.LEFT);
        Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance", JoinType.LEFT);
        Join<WorkflowInstance, Status> status = workflowInstance.join("currentStatus", JoinType.LEFT);

        // convert Specification → Predicate
        Predicate predicate = specification.toPredicate(root, query, cb);

        query.select(status.get("label"))
                .distinct(true)
                .where(predicate);

        return entityManager.createQuery(query).getResultList();
    }

    private Specification<Deal> hasCompanies(List<Long> companyIds) {
        return (root, query, builder) -> {
            if (companyIds == null || companyIds.isEmpty()) {
                return builder.conjunction();
            }

            return root.get("company").get("id").in(companyIds);
        };
    }

    public DealSpecification getDealSpecification(DealFilterDto filter, String dealType, String displayedFollowOn) {
        AIUser currentUser = sessionBean.getUser();
        List<Long> locationFilter = specificationUtilsService.getLocationFilter(filter.getLocations());
        List<Long> sectorFilter = specificationUtilsService.getSectorFilter(filter.getSector());

        return new DealSpecification(currentUser, dealType, filter.getFunds(), sectorFilter, locationFilter, filter.getStatus(),
                filter.getOfficeInCharge(), filter.getDealTemperature(), filter.getAfricinvestSector(), workflowService, displayedFollowOn);
    }

    @Override
    @Transactional
    public ResultListWrapper<DealGridDto> getWatchListPage(PageRequest page, SpecificationConfig specificationConfig) {
        specificationConfig.setSearchFields(watchListSearchFields);
        Specification<Deal> specification = Specification.where(new EntitySpecification<>(new WatchListSpecification(), specificationConfig));
        List<Deal> deals = dealRepository.findAll(specification, page).getContent();
        List<DealGridDto> dealsDto = new ArrayList<>();

        for (Deal deal : deals) {
            dealsDto.add(dealCompanyMapper.dealToDealGridDto(deal));
        }
        Long count = dealRepository.count(specification);

        return new ResultListWrapper<>(count, dealsDto);
    }

    @Override
    @Transactional
    public DealHistoryDto getDealHistory(Long dealId) throws DealNotFoundException {
        DealHistoryDto result = new DealHistoryDto();
        Deal deal = dealRepository.findById(dealId).orElse(null);
        if (deal == null) {
            throw new DealNotFoundException();
        }
        deal.getProcess();
        result.setHistory(deal.getDynamicLifeCycle().getWorkflowInstance().getHistory());
        result.setStatusGroup(
                workflowDefinitionMapper.statusGroupToStatusGroupDto(
                        deal.getDynamicLifeCycle().getWorkflowDefinition().getStatusGroup()));
        return result;
    }


    @Override
    @Transactional
    public void deleteDeal(Long id) {

        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Deal not found: " + id));

        Long generatedRoleId = dynamicRoleBasedAccessConfigurationRepository
            .selectWhereEquals("generatedRole.id", Long.class, "relatedDeal.id", id)
            .stream()
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);

        Long companyId = deal.getCompany() != null ? deal.getCompany().getId() : null;

        Long firstInvestmentFundId =
                deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null
                        ? deal.getFirstInvestment().getInvestmentEntity().getId()
                        : null;

        Long workflowInstanceId = deal.getDynamicLifeCycle().getWorkflowInstance().getId();
        Long processId = deal.getProcess() != null ? deal.getProcess().getId() : null;
        Long dynamicDealTeamId = deal.getDynamicDealTeam() != null ? deal.getDynamicDealTeam().getId() : null;

        updateRelatedCompany(deal);
        deal.setInvestmentTypeParameter(null);
        if (dynamicDealTeamId != null) {
            teamMemberInstanceRepository.deleteByDynamicDealTeamId(dynamicDealTeamId);
            deal.getDynamicDealTeam().setDeal(null);
            deal.setDynamicDealTeam(null);
            dynamicDealTeamRepository.deleteById(dynamicDealTeamId);
            teamMapService.deleteFromDealTeamMap(id);
        }
        dynamicMoreInformationRequestRepository.deleteByWorkflowInstance(workflowInstanceId);
        dynamicValidationRequestRepository.deleteByWorkflowInstance(workflowInstanceId);


        dealProcessInstanceService.deleteProcessInstancesByDealId(id);

        List<Long> checklistDataIds =
            checklistDataRepository.selectWhereEquals(
                "id",
                Long.class,
                "workflowInstance.id",
                workflowInstanceId
            );

        if (!checklistDataIds.isEmpty()) {
            dynamicStatusModificationRequestRepository.deleteWhereIn("checkListData.id", checklistDataIds);
        }

        checklistDataRepository.deleteWhereEquals("workflowInstance.id", workflowInstanceId);
        dynamicLifeCycleRepository.deleteWhereEquals("deal.id", id);
        workflowInstanceRepository.deleteById(workflowInstanceId);


        if (processId != null) {
            dealLifeCycleRepository.deleteHistories(processId);
            moreInformationRequestRepository.deleteByProcess(processId);
            validationRequestRepository.deleteByProcess(processId);
        }

        // From here: avoid using lazy fields from "deal" after generic repo calls.

        mainTermsRepository.deleteWhereEquals("deal.id", id);
        List<Long> dynamicStatusModificationRequestIds =
                dynamicStatusModificationRequestRepository.selectWhereEquals("id", Long.class, "deal.id", id);

        if (!dynamicStatusModificationRequestIds.isEmpty()) {
            dynamicValidationRequestRepository.deleteWhereIn(
                    "dynamicStatusModificationRequest.id",
                    dynamicStatusModificationRequestIds
            );
        }
        dynamicStatusModificationRequestRepository.deleteWhereEquals("deal.id", id);
        feesRepository.deleteWhereEquals("deal.id", id);
        exitOutlookRepository.deleteWhereEquals("deal.id", id);

        checkListRepository.deleteWhereEquals("deal.id", id);
        statusModificationRepository.deleteWhereEquals("deal.id", id);

        List<Long> icApprovalIds =
                icApprovalRepository.selectWhereEquals("id", Long.class, "deal.id", id);

        subIcApprovalRepository.deleteWhereIn("icApprovalInstrumentType.id", icApprovalIds);
        icApprovalRepository.deleteWhereIn("id", icApprovalIds);

        List<Long> configIds =
                dynamicRoleBasedAccessConfigurationRepository.selectWhereEquals(
                        "id",
                        Long.class,
                        "relatedDeal.id",
                        id
                );

        roleBasedAccessConfigurationRepository.deleteWhereIn(
                "relatedConfiguration.id",
                configIds
        );

        roleRepository.deleteDealAssociation(id);

        detachGeneratedRoleFromDealContext(generatedRoleId);

        dynamicRoleBasedAccessConfigurationRepository.deleteWhereIn("id", configIds);
        dynamicRoleBasedAccessConfigurationRepository.deleteByEntityId(id);

        fundDocumentAccessConfigRepository.deleteWhereEquals("deal.id", id);
        documentRepository.nullifyWhereFkEquals("deal", id);
        receivableEmailParamsRepository.deleteWhereEquals("deal.id", id);
        alertEmailParamsRepository.deleteWhereEquals("deal.id", id);

        stakeholderRepository.deleteWhereEquals("deal.id", id);
        manualTaskRepository.deleteWhereEquals("relatedDeal.id", id);

        if (companyId != null && firstInvestmentFundId != null) {
            deleteLoansByDeal(companyId, firstInvestmentFundId);
        }

        List<Long> topicIds =
                committeeTopicRepository.selectWhereEquals("id", Long.class, "deal.id", id);

        List<Long> followUpIds =
                committeeFollowUpRepository.selectWhereIn(
                        "id",
                        Long.class,
                        "committeTopic.id",
                        topicIds
                );

        presenceFormTopicRepository.deleteWhereIn("committeeTopic.id", topicIds);
        if (!followUpIds.isEmpty()) {
            committeeFollowUpRepository.deleteConditionFollowUpUsersByCommitteeFollowUpIds(followUpIds);
            committeeFollowUpRepository.deleteCdFollowUpByCommitteeFollowUpIds(followUpIds);
            committeeFollowUpRepository.deleteWhereIn("id", followUpIds);
        }

        committeeTopicRepository.deleteWhereIn("id", topicIds);

        postService.deletePostsRelatedToDeal(id);

        userDynamicLinkRepository.deleteWhereEquals("deal.id", id);
        performanceHistoryRepository.deleteWhereEquals("deal.id", id);

        sharingRuleRepository.deleteDealSetByDeal_id(id);

        deletePortfolioHistoryByDealId(id);

        dynamicLinkRepo.deleteWhereEquals("deal.id", id);

        complianceAlertService.deleteComplianceAlertByDealId(id);

        deleteDealSignatureAndApprovalByDealId(id);

        otherDealParameterRepository.deleteWhereEquals("deal.id", id);
        List<Long> committeeMeetingIds =
                committeeMeetingRepository.selectWhereEquals("id", Long.class, "deal.id", id);

        presenceFormRepository.deleteWhereIn("committee.id", committeeMeetingIds);

        signatureRepository.deleteWhereIn("committee.id", committeeMeetingIds);
        committeeMeetingRepository.deleteWhereIn("id", committeeMeetingIds);
        alertAssigneeRepository.nullifyWhereFkEquals("deal", id);
        dealRuleAlertNotificationRepository.deleteWhereEquals("deal.id", id);
        heldHistoryRepository.deleteWhereEquals("deal.id", id);
        dealDynamicParameterRepository.deleteWhereEquals("deal.id", id);
        keyFiguresRepository.deleteWhereEquals("deal.id", id);
        searchHistoryRepository.deleteWhereEquals("deal.id", id);
        dealRepository.deleteDealSourcesAssociation(id);
        postRepository.deleteWhereEquals("deal.id", id);
        investmentEntityRepository.deleteByDealIdNative(id);
        dealRepository.deleteById(id);
    }

    private Object safeIdentifier(jakarta.persistence.PersistenceUnitUtil util, Object entity) {
        try {
            return util.getIdentifier(entity);
        } catch (Exception ex) {
            return "?";
        }
    }


    private void detachGeneratedRoleFromDealContext(Long generatedRoleId) {
        if (generatedRoleId == null) {
            return;
        }

        documentRepository.dissociateDocumentByRole(generatedRoleId);
        dynamicRoleBasedAccessConfigurationRepository.detachGeneratedRoleByRoleId(generatedRoleId);
    }

    public void deleteDealSignatureAndApprovalByDealId(Long id) {
        List<Long> idsToBeRemoved = dealSignatureAndApprovalRepository.findByDeal_Id(id);
        if (!idsToBeRemoved.isEmpty()) {
            dealSignatureAndApprovalRepository.deleteByDealSignatureAndApproval_IdIn(idsToBeRemoved);
            dealSignatureAndApprovalRepository.deleteByIdIn(idsToBeRemoved);
        }

    }

    public void deletePortfolioHistoryByDealId(Long dealId) {
        List<Long> portfolioHistories = portfolioHistoryRepository.findByDeal_Id(dealId);
        if (!portfolioHistories.isEmpty()) {
            portfolioPerformanceSimulationHistoryRepository.deleteByPortfolioHistory_IdIn(portfolioHistories);
        }
        portfolioHistoryRepository.deleteByDeal_Id(dealId);
    }



    private void deleteLoansByDeal(Long companyId, Long fundId) {
        List<Loan> loans = loanRepository.findAllByBeneficiaryIdAndLenderId(companyId, fundId);

        List<Receivable> receivables = receivableRepository.findByFundIdAndCompanyId(fundId, companyId);

        List<LoanPortion> loanPortions = loanPortionRepository.findByLoanInOrReceivableIn(loans, receivables);
        List<FundCashflow> cashflows = fundCashflowRepository.findAllByLoanIn(loans);

        fundCashflowRepository.deleteAll(cashflows);
        loanPortionRepository.deleteAll(loanPortions);
        loanRepository.deleteAll(loans);
        receivableRepository.deleteAll(receivables);
    }


    public void updateRelatedCompany(Deal deal) {
        if (dealRepository.countDealByCompanyId(deal.getCompany().getId()) == 1) {
            esgActionPlanRepository.deleteByCompany_Id(deal.getCompany().getId());
            companyDealService.updateCompanyAndAESCategory(deal.getCompany(), AfricinvestEntityCategoryEnum.OTHER, true);
        }
    }

    @Override
    public void updateRelatedEntitiesAfterChangeDealFirstInvestment(Deal deal, Long fundId) {
        Fund newFund = fundRepository.findById(fundId).orElse(null);
        Fund oldFund = deal.getFirstInvestment().getInvestmentEntity();
        Company company = deal.getCompany();
        if (oldFund != null && !Objects.equals(newFund.getId(), oldFund.getId())) {
            this.updateCashflowAfterChangeDealFirstInvestment(oldFund, company, newFund);
            this.updateReceivableAfterChangeDealFirstInvestment(oldFund, company, newFund);
            this.updateLoansAfterChangeDealFirstInvestment(oldFund, company, newFund);
        }

    }

    void updateCashflowAfterChangeDealFirstInvestment(Fund oldFund, Company company, Fund newFund) {
        List<FundCashflow> cashflowsFund = fundCashflowRepo.findByFundIdAndCompanyId(oldFund.getId(), company.getId());
        cashflowsFund.forEach(cashflow -> cashflow.setFund(newFund));
    }

    void updateReceivableAfterChangeDealFirstInvestment(Fund oldFund, Company company, Fund newFund) {
        List<Receivable> receivables = receivableRepository.findByFundIdAndCompanyId(oldFund.getId(), company.getId());
        receivables.forEach(receivable -> receivable.setFund(newFund));
    }

    void updateLoansAfterChangeDealFirstInvestment(Fund oldFund, Company company, Fund newFund) {
        List<Loan> loans = loanRepository.findAllByBeneficiaryIdAndLenderId(company.getId(), oldFund.getId());
        loans.forEach(loan -> loan.setLender(newFund));
    }

    @Override
    @Transactional
    public List<Deal> findByWordSearchByInvestor(Long investorId, String word) {
        return dealRepository.findByWordSearchByInvestor(workflowService.getAllPortfolioStatus(), investorId, word);
    }

    @Override
    public List<DealNameDto> getAllActiveDeals() {
        List<Status> allPipelineStatusList = workflowService.getAllPipelineStatus();
        List<Deal> deals = dealRepository.findActiveDeals(allPipelineStatusList, sessionBean.getUser());
        return deals.stream().map(deal -> dealOverviewMapper.dealToDealNameDto(deal)).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String getDealShortName(Long dealId) throws DealNotFoundException {
        Deal deal = dealRepository.findById(dealId).orElse(null);
        if (deal == null) {
            throw new DealNotFoundException();
        }
        return deal.getDealShortName();
    }

    @Override
    public List<DealSnapshotDto> findAllActiveDealsSnapshot(String dealType, String displayedFollowOn,
                                                            SpecificationConfig specificationConfig) {
        AIUser currentUser = sessionBean.getUser();
        List<DealSnapshotDto> result;
        Specification<Deal> specification = Specification.where(
                new EntitySpecification<>(new DealSpecification(dealType, displayedFollowOn, workflowService, new ArrayList<>(), currentUser),
                        specificationConfig));

        AccessRightsDealSpecification accessRightsDealSpecification = accessRightsSpecificationService.getDealSpecification(1l);
        List<Deal> deals = getDealBySpecification(specification.and(accessRightsDealSpecification));
        result = deals.stream().map(dealSnapshotMapper::dealToDealSnapshotDto).toList();

        return result;
    }

    public Deal findDealFromRepository(Long dealId, Integer revisionId) {
        if (revisionId == null) {
            return dealRepository.findById(dealId).orElse(null);
        } else {
            return dealRepository.findDealAtSpecificRevision(dealId, revisionId);
        }
    }


    @Override
    public DealMetricInfoDto getDealMetricInfo(Long dealId) {
        DealMetricInfoDto dealMetricInfo = null;
        boolean isDefaultCurrency = false;
        CurrencyDto firstFundCurrency = null;
        CurrencyDto secondFundCurrency = null;
        Deal deal = dealRepository.findById(dealId).orElse(null);
        if (deal != null) {
            CurrencyDto dealCurrency = deal.getCurrency() != null ?
                    currencyMapper.currencyToCurrencyDto(deal.getCurrency()) : null;
            CurrencyDto companyCurrency = deal.getCompany().getCurrency() != null ?
                    currencyMapper.currencyToCurrencyDto(deal.getCompany().getCurrency()) : null;
            Date companyClosingDate = deal.getCompany() != null ?
                    deal.getCompany().getClosingDate() : null;
            Boolean companyClosingDateDisabled = deal.getCompany() != null ?
                    deal.getCompany().getClosingDateDisabled() : null;
            if (isDefaultCurrency) {
                Currency defaultCurrency = currencyRepository.findByDefaultCurrencyTrueAndActiveTrue();
                CurrencyDto defaultCurrencyDto = defaultCurrency != null ?
                        currencyMapper.currencyToCurrencyDto(defaultCurrency) : null;
                dealMetricInfo = DealMetricInfoDto.builder()
                        .isFCY(false)
                        .dealCurrency(dealCurrency)
                        .firstFundCurrency(defaultCurrencyDto)
                        .secondFundCurrency(null)
                        .companyClosingDate(companyClosingDate)
                        .companyClosingDateDisabled(companyClosingDateDisabled)
                        .build();
            } else {
                firstFundCurrency = deal.getFirstInvestment() != null ?
                        this.getFundCurrency(deal.getFirstInvestment().getInvestmentEntity()) : null;
                secondFundCurrency = deal.getSecondInvestment() != null ?
                        this.getFundCurrency(deal.getSecondInvestment().getInvestmentEntity()) : null;
                dealMetricInfo = DealMetricInfoDto.builder()
                        .isFCY(false)
                        .dealCurrency(dealCurrency)
                        .firstFundCurrency(firstFundCurrency)
                        .secondFundCurrency(secondFundCurrency)
                        .companyClosingDate(companyClosingDate)
                        .companyClosingDateDisabled(companyClosingDateDisabled)
                        .build();
            }
            dealMetricInfo.setCompanyCurrency(companyCurrency);
        }
        return dealMetricInfo;
    }
//  @Override
//  public DealMetricInfoDto getDealMetricInfo(Long dealId) {
//    DealMetricInfoDto dealMetricInfo = null;
//    boolean isDefaultCurrency = false;
//    CurrencyDto firstFundCurrency = null;
//    CurrencyDto secondFundCurrency = null;
//    Deal deal = dealRepository.findById(dealId).orElse(null);
//    if (deal != null) {
//      CurrencyDto dealCurrency = deal.getCurrency() != null ? currencyMapper.currencyToCurrencyDto(deal.getCurrency()) : null;
//      CurrencyDto companyCurrency =
//          deal.getCompany().getCurrency() != null ? currencyMapper.currencyToCurrencyDto(deal.getCompany().getCurrency()) : null;
//      Date companyClosingDate = deal.getCompany() != null ? deal.getCompany().getClosingDate() : null;
//      Boolean companyClosingDateDisabled = deal.getCompany() != null ? deal.getCompany().getClosingDateDisabled() : null;
//      if (isDefaultCurrency) {
//        Currency defaultCurrency = currencyRepository.findByDefaultCurrencyTrueAndActiveTrue();
//        CurrencyDto defaultCurrencyDto = defaultCurrency != null ? currencyMapper.currencyToCurrencyDto(defaultCurrency) : null;
//        dealMetricInfo = DealMetricInfoDto.builder().isFCY(false).dealCurrency(dealCurrency).firstFundCurrency(defaultCurrencyDto)
//            .secondFundCurrency(null).companyClosingDate(companyClosingDate).companyClosingDateDisabled(companyClosingDateDisabled).build();
//
//      } else {
//        firstFundCurrency =
//            deal.getFirstInvestment() != null ? this.getFundCurrency(deal.getFirstInvestment().getInvestmentEntity()) : null;
//        secondFundCurrency =
//            deal.getSecondInvestment() != null ? this.getFundCurrency(deal.getSecondInvestment().getInvestmentEntity()) : null;
//        dealMetricInfo = DealMetricInfoDto.builder().isFCY(false).dealCurrency(dealCurrency).firstFundCurrency(firstFundCurrency)
//            .secondFundCurrency(secondFundCurrency).companyClosingDate(companyClosingDate)
//            .companyClosingDateDisabled(companyClosingDateDisabled).build();
//      }
//      dealMetricInfo.setCompanyCurrency(companyCurrency);
//    }
//    return dealMetricInfo;
//  }

    @Override
    @Transactional
    public Long getDealFundId(Long dealId) {
        Deal deal = this.dealRepository.findById(dealId).orElse(null);
        if (deal != null && deal.getFirstInvestment() != null) {
            return deal.getCoInvestedFund().getId();
        }
        return null;
    }

    private DealWorkflowHistoryModelDTO getDealHistoryModel(Deal deal) {

        DealWorkflowHistoryModelDTO result = new DealWorkflowHistoryModelDTO();
        result.setStatusTransitionHistory(deal.getDynamicLifeCycle().getWorkflowInstance().getHistory());
        result.setOrderedStatuses(
                workflowDefinitionMapper.statusListToStatusModelDtoList(
                        deal.getDynamicLifeCycle().getWorkflowDefinition().getStatusGroup().getStatus()));
        return result;
    }

  @Transactional(readOnly = true)
    @Override
    public List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>> getDealHistoriesByName(String dealName) {
        List<Deal> deals =
                findAllDealsByName(dealName);
        if (deals == null || deals.isEmpty()) {
            return List.of();
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>> results = new ArrayList<>();
        deals.forEach(deal -> {
            DealMiniModelDTO details = dealMapper.dealToDealMiniModelDTO(deal);
            DealWorkflowHistoryModelDTO history = getDealHistoryModel(deal);
            results.add(new EntityResponseModelDTO<>(details, history));
        });
        return results;
    }


    @Override
    public Deal getDealById(Long dealId) {
        return dealRepository.findById(dealId).orElseThrow(() -> {
            return new ResourceNotFoundException("Deal not found with id: " + dealId);
        });
    }


    @Override
    @Transactional(readOnly = true)
    public List<Deal> findAllDealsByName(String name) {
        SpecificationConfig spec = new SpecificationConfig("id", "DESC", "", "");
        AIUser currentUser = sessionBean.getUser();

        AccessRightsDealSpecification accessRightsDealSpecification =
                accessRightsSpecificationService.getDealSpecification(1L);

        List<String> allowedNames = dealRepository.findAll(accessRightsDealSpecification)
                .stream()
                .map(Deal::getName)
                .toList();
        List<String> resolvedNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                List.of(name),
                allowedNames, null
        );
        if (resolvedNames.isEmpty()) {
            return List.of();
        }
        Specification<Deal> specification = Specification.where(
                new EntitySpecification<>(
                        new DealSpecification("all", "", workflowService, new ArrayList<>(), currentUser),
                        spec));

        Specification<Deal> nameSpec = (root, query, cb) ->
                root.get("name").in(resolvedNames);

        return getDealBySpecification(specification.and(accessRightsDealSpecification).and(nameSpec));
    }


    private CurrencyDto getFundCurrency(Fund fund) {
        return (fund != null && fund.getCurrency() != null) ? currencyMapper.currencyToCurrencyDto(fund.getCurrency()) : null;
    }

    @Override
    public List<DealView> getDealViewsByIdIn(Specification specification, PageRequest page) {
        List<Long> ids = projectionService.getDealIds(specification, page);

        CriteriaBuilder<Deal> cb = criteriaBuilderFactory.create(entityManager, Deal.class);

        CriteriaBuilder<DealView> viewCriteriaBuilder = entityViewManager.applySetting(
                EntityViewSetting.create(DealView.class), cb);

        cb.where("id").in(ids);

        Set<DealView> dealViews = new HashSet<>(viewCriteriaBuilder.getResultList());
        Map<Long, DealView> dealViewMap = dealViews.stream()
                .collect(Collectors.toMap(DealView::getId, dealView -> dealView));

        List<DealView> sortedDealViews = ids.stream()
                .map(dealViewMap::get)
                .collect(Collectors.toList());

        return sortedDealViews;
    }


}
