package com.africinvest.erp.service.impl.dealAndCompany;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.company.*;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.TeamMemberRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.utils.CollectionUtils;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyDealServiceImpl implements ICompanyDealService {


  private final CompanyRepository companyRepository;

  private final GICSParticipationRepository gicsParticipationRepository;

  private final LocationParticipationRepository locationParticipationRepository;

  private final DealRepository dealRepository;

  private final DealLifeCycleRepository dealLifeCycleRepository;

  private final AIUserRepository userRepository;

  private final InvestmentEntityRepository investmentEntityRepository;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Lazy
  private final IDealLifeCycleMailSenderFacadeService iMailSender;

  private final FundRepository fundRepository;

  private final DynamicLifeCycleRepository dynamicLifeCycleRepository;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final WorkflowInstanceRepository workflowInstanceRepository;

  private final CompanyKeyDateRepository companyKeyDateRepository;

  private final ParameterRepository parameterRepository;

  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;

  @Lazy
  private final IDealService dealService;

  private final FicheESGRepository ficheESGRepository;

  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final TeamMemberInstanceRepository teamMemberInstanceRepository;

  private final AIUserRepository aiUserRepository;

  private final TeamMemberRepository teamMemberRepository;

  private final ICompanyUpdateService companyUpdateService;

  private final IMetricUtilsService metricUtilsService;

  private final IMetricsAllocationRulesService metricsAllocationRulesService;

  private final ISubmittedFormService submittedFormService;

  private final CompanyMapper companyMapper;

  private final DealCompanyMapper dealCompanyMapper;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  private final DealMapper dealMapper;

  private final DocumentMapper documentMapper;

  private final GICSMapper gICSMapper;

  private final LocationMapper locationMapper;

  private final InvestmentEntityMapper investmentEntityMapper;

  private static final String DIRECT_INVESTMENT_COMPANY = "Direct Investment Company";

  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;

  private Long summaryIdToEntityId(Long summaryId) {
    AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(summaryId)
        .orElse(null);
    return summary.getAfricinvestEntity().getId();
  }

  @Override
  @Transactional
  public DealCompanyOverviewDto getDealCompanyOverview(Long dealId, Integer revisionId,
      Principal principal)
      throws CompanyNotFoundException, DealNotFoundException, UserNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (principal == null) {
      throw new UserNotFoundException();
    }
    AIUser user = userRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    if (deal.getCompany() == null) {
      throw new CompanyNotFoundException();
    }
    DealCompanyOverviewDto c = dealCompanyMapper.dealToDealCompanyOverviewDto(deal);
    if (deal != null) {
      List<Status> followOnStatus = deal.getDynamicLifeCycle().getWorkflowDefinition()
          .getFollowOnEnableStatus();
      if (deal.getDynamicLifeCycle() != null) {
        if (deal.getDynamicLifeCycle().getWorkflowInstance() != null) {
          Status status = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus();
          if (status != null) {
            c.setEnabledFollowOn(followOnStatus.contains(status));
          }
        }
      }

    }
    return c;
  }


  @Override
  @Transactional
  public DealGridDto saveRelatedDeal(Long dealId, CompanyDealTeamWrapperDto companyAndDeal)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      Deal dealTemp;
      DealGridDto dto = null;
      Deal relatedDeal;
      dealTemp = dealMapper.dealDtoToDeal(companyAndDeal.getDeal());
      dealTemp.setCreationDate(new Date());
      dealTemp.setCompany(deal.getCompany());
      relatedDeal = dealRepository.save(dealTemp);

      // dynamic LifeCycle Mgt
      WorkflowDefinition mainDealorkflowDefinition = deal.getDynamicLifeCycle()
          .getWorkflowDefinition();
      DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
      WorkflowInstance workflowInstance = new WorkflowInstance();
      Status initStat = mainDealorkflowDefinition.getStatusGroup().getFirst();
      System.out.println(initStat.getLabel());
      // init currentStatus then save workflowInstance;
      workflowInstance.setCurrentStatus(initStat);
      workflowInstanceRepository.save(workflowInstance);
      dynamicLifeCycle.setWorkflowInstance(workflowInstance);
      dynamicLifeCycle.setDeal(relatedDeal);
      dynamicLifeCycle.setWorkflowDefinition(mainDealorkflowDefinition);
      dynamicLifeCycleRepository.save(dynamicLifeCycle);

      DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();
      dynamicDealTeam.setDeal(relatedDeal);
      dynamicDealTeam.setTeamDefinition(mainDealorkflowDefinition
          .getCustomWorkflow()
          .getTeamDefinition()
      );
      relatedDeal.setDynamicDealTeam(dynamicDealTeam);
      dynamicDealTeamRepository.save(dynamicDealTeam);

      InvestmentEntity firstInvestment = null;
      if (companyAndDeal.getDeal().getInvestments().getFirstInvestment() != null) {
        firstInvestment = investmentEntityMapper
            .investmentEntityDtoToInvestmentEntity(
                companyAndDeal.getDeal().getInvestments().getFirstInvestment());
        firstInvestment = investmentEntityRepository.save(firstInvestment);
        relatedDeal.setFirstInvestment(firstInvestment);
      }
      // save dynamic deal team
      List<TeamMemberInstance> teamMemberInstanceList = workflowDefinitionMapper.teamMemberInstanceDtoListToTeamMemberInstanceList(
          companyAndDeal.getTeamMemberInstanceList());
      for (TeamMemberInstance teamMemberInstance : teamMemberInstanceList) {
        TeamMember teamMember = teamMemberRepository.findById(
            teamMemberInstance.getTeamMember().getId()).orElse(null);
        AIUser aiUser = aiUserRepository.findById(teamMemberInstance.getConcreteUser().getId())
            .orElse(null);
        teamMemberInstance.setTeamMember(teamMember);
        teamMemberInstance.setConcreteUser(aiUser);
        teamMemberInstance.setDynamicDealTeam(dynamicDealTeam);
      }
      teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
      dynamicDealTeam.addTeamMemberInstances(teamMemberInstanceList);
      dynamicDealTeam.setDeal(relatedDeal);
      relatedDeal.setDynamicDealTeam(dynamicDealTeam);
      dynamicDealTeamRepository.save(dynamicDealTeam);

      DealLifeCycle process = new DealLifeCycle();
      process.setDeal(relatedDeal);
      process.getCurrentStatus().setName(DealStatusEnum.IDENTIFIED);
      process = dealLifeCycleRepository.save(process);
      relatedDeal.setProcess(process);
      deal.getCompany().getDeals().add(relatedDeal);

      dto = dealCompanyMapper.dealToDealGridDto(dealRepository
          .save(relatedDeal));

      return dto;
    }

  }

  @Override
  public RelatedDealsDto getRelatedDeals(Long dealId)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    RelatedDealsDto dto = new RelatedDealsDto();
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (deal != null) {
      /** related deals**/
      deal.getCompany().getDeals().forEach(relatedDeal -> {
        if (!relatedDeal.getInvestmentTypeParameter().getInvestmentType()
            .equals(DealTypeEnum.FOLLOWONINV) && !relatedDeal.getId().equals(deal.getId())) {
          dto.getDeals().add(dealCompanyMapper.dealToDealGridDto(relatedDeal));
        }
      });
      /** is enabled follow-on**/
      List<Status> followOnStatus = deal.getDynamicLifeCycle().getWorkflowDefinition()
          .getFollowOnEnableStatus();
      if (deal.getDynamicLifeCycle() != null
          && deal.getDynamicLifeCycle().getWorkflowInstance() != null) {
        Status status = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus();
        if (status != null) {
          dto.setEnabledFollowOn(followOnStatus.contains(status));
        }
      }
      /** **/
      dto.setFollowOnDeals(
          deal.getFollowOnDeals().stream().map(dealCompanyMapper::dealToDealGridDto)
              .collect(Collectors.toList()));
      dto.setInPortfolioCompany(deal.getCompany().getDynamicCompanyStatus()
          .equals(CompanyDynamicStatusEnum.IN_PORTFOLIO));
    }

    return dto;
  }

  @Override
  public RelatedDealsModelDTO getRelatedDealsModel(Deal deal) {
    try {
      RelatedDealsModelDTO dto = new RelatedDealsModelDTO();
      List<RelatedDealModelDTO> relatedDeals = deal.getCompany().getDeals().stream()
              .filter(d -> d.getInvestmentTypeParameter() != null
                      && !d.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.FOLLOWONINV)
                      && !d.getId().equals(deal.getId()))
              .map(dealCompanyMapper::dealToRelatedDealModelDto)
              .collect(Collectors.toList());
      dto.setDeals(relatedDeals);

      List<RelatedDealModelDTO> followOnDeals = deal.getFollowOnDeals().stream()
              .map(f -> dealCompanyMapper.dealToRelatedDealModelDto(f.getParentDeal()))
              .collect(Collectors.toList());
      dto.setFollowOnDeals(followOnDeals);

      dto.setInPortfolioCompany(deal.getCompany().getDynamicCompanyStatus()
              .equals(CompanyDynamicStatusEnum.IN_PORTFOLIO));

      List<Status> followOnStatus = deal.getDynamicLifeCycle().getWorkflowDefinition().getFollowOnEnableStatus();
      Status status = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus();
      dto.setEnabledFollowOn(status != null && followOnStatus.contains(status));

      return dto;
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public Company save(Company company) {
    normalizeCompanyBeforeSave(company);
    companyRepository.save(company);
    this.saveCompanyKeyDates(company);
    updateCompanySummaryNameAndSubType(company);
    return company;
  }
  private void updateCompanySummaryNameAndSubType(Company company) {
    AfricinvestEntitySummary summary = africinvestEntitySummaryRepository
        .findByAfricinvestEntity_Id(company.getId());
    if (summary != null) {
      summary.setName(company.getName());
      summary.setSubType(company.getEntitySubType());
      summary.setCategory(company.getCategory());
      summary.setExtraDetails(new CompanyExtraDetails(company));
    }
  }

  private void normalizeCompanyBeforeSave(Company company) {
    if (company.getUniqueIdentifier() != null && company.getUniqueIdentifier().isBlank()) {
      company.setUniqueIdentifier(null);
    }
  }
  private void saveCompanyKeyDates(Company company) {
    if (company.getCompanyKeyDates() != null && !company.getCompanyKeyDates().isEmpty()) {
      for (CompanyKeyDate cmpKeyDate : company.getCompanyKeyDates()) {
        cmpKeyDate.setCompany(company);
        companyKeyDateRepository.save(cmpKeyDate);
      }
    } else {
      this.setCompanyKeyDates(company);
    }
  }

  private void setCompanyKeyDates(Company company) {
    List<CompanyKeyDate> keys = new ArrayList<>();
    //set company Date of entry into relationship
    CompanyKeyDateParameter companyKeyDateIntroParameter = companyKeyDateParameterRepository.findByActiveTrueAndValue(
        "Date of entry into relationship");
    if (companyKeyDateIntroParameter != null) {
      CompanyKeyDate companyIntroKeyDate = new CompanyKeyDate();
      companyIntroKeyDate.setCompany(company);
      companyIntroKeyDate.setCompanyKeyParameter(companyKeyDateIntroParameter);
      companyIntroKeyDate.setDate(new Date());
      keys.add(companyIntroKeyDate);
      companyKeyDateRepository.save(companyIntroKeyDate);
    }
    company.setCompanyKeyDates(keys);
  }

  @Override
  @Transactional
  public CompanyDetailsDto getDealCompany(Long dealId)
      throws CompanyNotFoundException, DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        return companyMapper.companyToCompanyDetailsDto(deal.getCompany());
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }

  }

  @Override
  @Transactional
  public CompanyDetailsDto saveDealCompany(Long dealId,
      CompanyDetailsDto companyDetails) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    CompanyDetailsDto companyDetailsDto = null;
    if (deal != null) {
      Company originalCompany = companyRepository.findById(companyDetails.getId()).orElse(null);
      Company savedCompany = companyMapper.companyDetailsDtoToCompany(companyDetails);
      companyUpdateService.updateCompanyTags(savedCompany, companyDetails.getTags());
      // Save Submitted Form :
      if (companyDetails.getSubmittedForm() != null) {
        SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
            companyDetails.getSubmittedForm());
        savedCompany.setSubmittedForm(submittedForm);
      }

      savedCompany.setDynamicCompanyStatus(originalCompany.getDynamicCompanyStatus());
      savedCompany.setFicheESG(originalCompany.getFicheESG());
      savedCompany.setCategory(originalCompany.getCategory());
      savedCompany = companyRepository.save(savedCompany);
      saveLegalFiles(companyDetails, savedCompany);

      if (savedCompany.getSectorsParticipation() != null) {
        saveSectorsParticipation(companyDetails, savedCompany);

      }

      if (savedCompany.getCountriesParticipationOfOperations() != null) {
        saveCountriesParticipationOfOperations(companyDetails, savedCompany);

      }

      saveCompanyKeyDates(companyDetails, savedCompany);
      savedCompany = companyRepository.save(savedCompany);
      companyDetailsDto = companyMapper.companyToCompanyDetailsDto(savedCompany);
      return companyDetailsDto;
    } else {
      throw new DealNotFoundException();
    }
  }

  public void saveLegalFiles(CompanyDetailsDto companyDetails, Company savedCompany) {
    savedCompany.getLegalFiles().clear();
    List<Document> documents = new ArrayList<>();
    Document document;
    for (DocumentDto documentDto : companyDetails.getLegalFiles()) {
      document = documentMapper.documentDtoToDocument(documentDto);
      documents.add(document);
    }
    savedCompany.getLegalFiles().addAll(documents);
  }

  public void saveCompanyKeyDates(CompanyDetailsDto companyDetails, Company savedCompany) {
    List<CompanyKeyDate> companyKeyDates = new ArrayList<>();
    CompanyKeyDate companyKeyDate;
    for (CompanyKeyDateDto companyKeyDateDto : companyDetails.getCompanyKeys()) {
      companyKeyDate = dealCompanyParametersMapper.companyKeyDateDtoToCompanyKeyDate(
          companyKeyDateDto);
      companyKeyDate.setCompany(savedCompany);
      companyKeyDates.add(companyKeyDate);
    }
    savedCompany.getCompanyKeyDates()
        .addAll(CollectionUtils.toList(companyKeyDateRepository.saveAll(companyKeyDates)));
  }

  public void saveCountriesParticipationOfOperations(CompanyDetailsDto companyDetails, Company savedCompany) {
    List<LocationParticipation> locationsParticipation = new ArrayList<>();
    List<Location> locations = new ArrayList<>();
    Location location;
    LocationParticipation locationParticipation;
    for (LocationParticipationDto locationParticipationDto : companyDetails
        .getCountriesOfOperations()) {
      locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
          locationParticipationDto);
      location = locationMapper.locationDtoToLocation(
          locationParticipationDto.getLocationDto());
      locationsParticipation.add(locationParticipationRepository
          .save(locationParticipation));
      locations.add(location);
    }
    savedCompany.getCountriesParticipationOfOperations().clear();
    savedCompany.getCountriesOfOperations().clear();
    savedCompany.getCountriesParticipationOfOperations()
        .addAll(locationsParticipation);
    savedCompany.getCountriesOfOperations().addAll(locations);
  }

  public void saveSectorsParticipation(CompanyDetailsDto companyDetails, Company savedCompany) {
    List<GICSParticipation> sectorsParticipation = new ArrayList<>();
    List<GICS> sectors = new ArrayList<>();
    GICS sector;
    GICSParticipation sectorParticipation;
    for (GICSParticipationDto sectorParticipationDto : companyDetails
        .getSectors()) {
      sectorParticipation = gICSMapper.gicsParticipationDtoToGICSParticipation(
          sectorParticipationDto);
      sector = gICSMapper.gicsDtoToGICS(sectorParticipationDto.getSectorDto());
      sectorsParticipation.add(gicsParticipationRepository
          .save(sectorParticipation));
      sectors.add(sector);
    }
    savedCompany.getSectorsParticipation().clear();
    savedCompany.getSectors().clear();
    savedCompany.getSectorsParticipation()
        .addAll(sectorsParticipation);
    savedCompany.getSectors().addAll(sectors);
  }


  @Override
  public Company getCompanyFromDeal(CompanyDealTeamWrapperDto companyAndDeal) {
    CompanySummaryDto companySummaryDto = companyAndDeal.getCompanySummary();
    CompanyDetailsDto companyDetailsDto = companyAndDeal.getCompanyExcelImportDetails();
    Company company;
    if (companyDetailsDto == null) {
      company = companySummaryDto.getId() == null ? saveCompanyFromDeal(
          companyMapper.companySummaryDtoToCompany(companySummaryDto))
          : companyRepository.findById(summaryIdToEntityId(companySummaryDto.getId()))
              .orElse(null);
      companyUpdateService.updateCompanyTags(company, companySummaryDto.getTags());

    } else {
      company = saveCompanyFromDeal(companyMapper.companyDetailsDtoToCompany(companyDetailsDto));
    }
    return company;
  }

  @Override
  public Company getCompanyFromDeal(TaskOpportunityDto opportunity) {

    return saveCompanyFromDeal(companyMapper.companyDetailsDtoToCompany(opportunity.getCompanyDetails()));
  }

  public Company saveCompanyFromDeal(Company companyToSave) {
    companyToSave.setCategory(AfricinvestEntityCategoryEnum.DEAL);
    FicheESG ficheESG = ficheESGRepository.save(new FicheESG());
    companyToSave.setFicheESG(ficheESG);
    companyToSave.setCompanyStatus(CompanyStatusEnum.PIPELINE);
    // init company status
    companyToSave.setDynamicCompanyStatus(CompanyDynamicStatusEnum.PIPELINE);

    Company company = save(companyToSave);
    roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(
        company);
    metricsAllocationRulesService.applyTemplateAllocationRules(company);
    AfricinvestEntitySummary aeSummary = new AfricinvestEntitySummary(company.getId(),
        company.getShortName(), AfricinvestEntityEnumType.COMPANY,
        company.getDynamicCompanyStatus().toString());
    aeSummary.setAfricinvestEntity(company);
    aeSummary.setCategory(AfricinvestEntityCategoryEnum.DEAL);
    africinvestEntitySummaryRepository.save(aeSummary);
    return company;
  }

  @Override
  public void updateCompanyAndAESCategory(Company company, AfricinvestEntityCategoryEnum category, boolean onDeleteOperation) {
    updateType(company, category);

    company.setCategory(category);

    AfricinvestEntitySummary aes = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(
        company.getId());
    if (aes != null) {
      aes.setCategory(category);
      aes.setExtraDetails(new CompanyExtraDetails(company));
      aes.setSubType(!onDeleteOperation ? company.getDynamicCompanyStatus().toString() : "Other");
    }
    if (onDeleteOperation) {
      company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.NONE);
      List<Parameter> parameterList = parameterRepository.findParameterByValueAndTypeAndActiveTrue("Other",
          ParameterTypeEnum.OTHER_COMPANY_TYPE);
      company.setType(parameterList.isEmpty() ? null : parameterList.get(0));
    }
  }

  @Override
  public void updateCompanyCountriesOfOperation(Company company, DealDetailsDto dealExcelImportDetails) {
    List<LocationParticipationDto> locationParticipationsDtos = dealExcelImportDetails.getCountriesOfOperations();
    this.updateCompanyCountriesParticipation(company, locationParticipationsDtos);
  }

  @Override
  public OverviewCompanyProfileDto getDealCompanyOverviewCompanyProfile(Long dealId, Integer revisionId, Principal principal)
      throws DealNotFoundException, UserNotFoundException, CompanyNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (principal == null) {
      throw new UserNotFoundException();
    }
    AIUser user = userRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    if (deal.getCompany() == null) {
      throw new CompanyNotFoundException();
    }
    return dealCompanyMapper.dealToOverviewCompanyProfileDto(deal);
  }

  @Transactional
  @Override
  public CompanyNameDto getDealCompanyNameDto(Long dealId) throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        return companyMapper.companyToCompanyNameDto(deal.getCompany());
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  public void updateCompanyCountriesParticipation(Company company,
      List<LocationParticipationDto> locationParticipationDtos) {
    if (company.getCountriesParticipationOfOperations() != null) {
      List<LocationParticipation> locationsParticipation = new ArrayList<LocationParticipation>();
      List<Location> locations = new ArrayList<Location>();
      Location location;
      LocationParticipation locationParticipation;
      for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
        locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
            locationParticipationDto);
        location = locationMapper.locationDtoToLocation(locationParticipationDto.getLocationDto());
        locationsParticipation.add(locationParticipationRepository.save(locationParticipation));
        locations.add(location);
      }
      company.getCountriesParticipationOfOperations().clear();
      company.getCountriesOfOperations().clear();
      company.getCountriesParticipationOfOperations().addAll(locationsParticipation);
      company.getCountriesOfOperations().addAll(locations);

    }
  }

  private void updateType(Company company, AfricinvestEntityCategoryEnum category) {
    List<String> dealParameters = Arrays.asList("Investment Fund", "Management Company");

    if (category.equals(AfricinvestEntityCategoryEnum.DEAL)) {
      updateDealType(company, dealParameters);
    } else if (category.equals(AfricinvestEntityCategoryEnum.OTHER)) {
      updateOtherType(company);
    }
  }

  private void updateDealType(Company company, List<String> dealParameters) {

    if (company.getCategory().equals(AfricinvestEntityCategoryEnum.OTHER)) {
      company.setOldOtherCompanyType(company.getType());
      updateCompanyType(company, dealParameters, DIRECT_INVESTMENT_COMPANY, ParameterTypeEnum.DEAL_COMPANY_TYPE);
    } else {
      if (company.getType() == null) {
        updateCompanyType(company, null, DIRECT_INVESTMENT_COMPANY, ParameterTypeEnum.DEAL_COMPANY_TYPE);
      } else {
        if (!company.getType().getValue().equals(DIRECT_INVESTMENT_COMPANY)) {
          company.setOldOtherCompanyType(company.getType());
        }
      }
    }
  }

  private void updateOtherType(Company company) {
    if (company.getCategory().equals(AfricinvestEntityCategoryEnum.DEAL)) {
      if (company.getOldOtherCompanyType() == null) {
        updateCompanyType(company, null, "Unspecified Type", ParameterTypeEnum.OTHER_COMPANY_TYPE);
      } else {
        List<Parameter> parameterList = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
            company.getOldOtherCompanyType().getValue(), ParameterTypeEnum.OTHER_COMPANY_TYPE);
        company.setType(parameterList.isEmpty() ? null : parameterList.get(0));
      }
    } else {
      if (company.getType() == null) {
        updateCompanyType(company, null, "Unspecified Type", ParameterTypeEnum.OTHER_COMPANY_TYPE);
      }
    }
  }

  private void updateCompanyType(Company company, List<String> parameters, String defaultValue, ParameterTypeEnum typeEnum) {
    if (parameters == null || !parameters.contains(company.getType().getValue())) {
      List<Parameter> parameterList = parameterRepository.findParameterByValueAndTypeAndActiveTrue(defaultValue, typeEnum);
      company.setType(parameterList.isEmpty() ? null : parameterList.get(0));
    } else {
      List<Parameter> parameterList = parameterRepository.findParameterByValueAndTypeAndActiveTrue(company.getType().getValue(), typeEnum);
      company.setType(parameterList.isEmpty() ? null : parameterList.get(0));
    }
  }

  @Transactional
  @Override
  public Long getDealCompanyId(Long dealId) {
    try {
      return this.getDealCompanyNameDto(dealId).getId();
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return null;
    }
  }


}
