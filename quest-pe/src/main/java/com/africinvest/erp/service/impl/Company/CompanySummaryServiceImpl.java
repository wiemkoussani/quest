package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.CompanySummaryFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFilterCriteria;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.company.CompanySummaryGridDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.fund.ActionAgentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsCompanySpecification;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.specification.CompanyAgentFilterSpecification;
import com.africinvest.erp.repository.specification.CompanySpecification;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Company.ICompanyActionService;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.views.CompanyView;
import com.africinvest.utils.ProjectionService;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.JoinType;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanySummaryServiceImpl implements ICompanySummaryService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyRepository companyRepository;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final ISubmittedFormService submittedFormService;
  private final CompanyMapper companyMapper;
  private final ICompanyService companyService;
  private final ICompanyUpdateService companyUpdateService;
  private final SessionBean sessionBean;
  private final CompanyKeyDateRepository companyKeyDateRepository;
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  private final ParameterMapper parameterMapper;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  private final EntityViewManager entityViewManager;
  private final ProjectionService projectionService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final OfficeRepository officeRepository;
  private final ParameterRepository parameterRepository;
  private final CountryRepository countryRepository;
  private final AIUserRepository aiUserRepository;
  private final IEdmService edmService;
  private final ICompanyActionService companyActionService;
  private final FollowUpRepository followUpRepository;
  private final FollowUpMapper followUpMapper;
  @Lazy
  private final IMetricUtilsService metricUtilsService;
  private final IMetricsAllocationRulesService metricsAllocationRulesService;
  @PersistenceContext
  private EntityManager entityManager;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("name", "fullAddress.country.name", "shortName", "category"));

  @Transactional
  @Override
  public CompanySummaryDto saveCompanySummary(CompanySummaryDto dto)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    Company company = companyMapper.companySummaryDtoToCompany(dto);

    if (company.getUniqueIdentifier() != null && company.getUniqueIdentifier().isEmpty()) {
      company.setUniqueIdentifier(null);
    }

    // Save Submitted Form :
    if (dto.getSubmittedForm() != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
          dto.getSubmittedForm());
      company.setSubmittedForm(submittedForm);
    }
    this.setCompanyDefaultClosingDate(company);
    this.setCompanyKeyDates(company);
    Company savedCompany = companyRepository.save(company);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.COMPANY, company.getId());
    companyUpdateService.updateCompanyTags(savedCompany, dto.getTags());
    companyService.createRelatedEntitiesFromCompany(savedCompany, dto);
    roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(
        savedCompany);
    this.metricsAllocationRulesService.applyTemplateAllocationRules(company);
    saveCompanyDynamicLinks(savedCompany);
    return companyMapper.companyToCompanySummaryDto(savedCompany);
  }

  @Override
  public void saveCompanyDynamicLinks(Company savedCompany) {
    if (savedCompany.getContacts() != null && !savedCompany.getContacts().isEmpty()) {
      List<Long> companyContactIds = savedCompany.getContacts()
          .stream()
          .map(AfricinvestEntity::getId)
          .collect(Collectors.toList());
      List<AfricinvestEntitySummary> contactsEntitySummaryList = africinvestEntitySummaryRepository.findAllByIdIn(companyContactIds);
      Optional<AfricinvestEntitySummary> companyEntityOptional = africinvestEntitySummaryRepository.findById(savedCompany
          .getId());

      if (!contactsEntitySummaryList.isEmpty() && companyEntityOptional.isPresent()) {
        AfricinvestEntitySummary companyEntity = companyEntityOptional.get();
        Company company = companyRepository.findById(companyEntity.getId()).get();
        for (AfricinvestEntitySummary africinvestEntitySummary : contactsEntitySummaryList) {
          iContactDynamicLinkService.saveCompanyContactDynamicLinks(africinvestEntitySummary, company, companyEntity,
              LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(), LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              DynamicLinkTypeIdentifierEnum.MAIN_CONTACT.getLabelKey());

        }
      }
    }
  }

  @Override
  public ResultListWrapper<CompanyView> getCompanySummaryList(
      String category,
      String type,
      CompanySummaryFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig) {

    specificationConfig.setSearchFields(
        Arrays.asList("name", "shortName"));

    CompanySpecification companySpec = getCompanySpecificationByCategory(category, type, filter);
    Specification<Company> specification = Specification.where(new EntitySpecification<>(companySpec, specificationConfig));

    AccessRightsCompanySpecification accessRightsSpec = accessRightsSpecificationService.getCompaniesSpecification(
        PrivilegeLevelsConstants.LIST_ACCESS);
    specification = specification.and(accessRightsSpec);

    List<CompanyView> companyViews = getCompanyViewsByIdIn(specification, page);
    long count = companyRepository.count(specification);
    return new ResultListWrapper<>(count, companyViews);
  }

  @Override
  public List<CompanyView> getAllAccessibleCompanies(){

    Specification<Company> specification = Specification.where(null);

    AccessRightsCompanySpecification accessRightsSpec =
            accessRightsSpecificationService.getCompaniesSpecification(
                    PrivilegeLevelsConstants.LIST_ACCESS
            );

    specification = specification.and(accessRightsSpec);

    List<CompanyView> companyViews = getCompanyViewsByIdIn(
            specification,
            PageRequest.of(0, Integer.MAX_VALUE)
    );
    return companyViews;
  }

  @Override
  public List<CompanySummaryGridDto> getAllCompanySummaryList(
      String category,
      String type,
      CompanySummaryFilterDto filter,
      SpecificationConfig specificationConfig) {
    CompanySpecification spec = getCompanySpecificationByCategory(category, type, filter);

    Specification<Company> specification =
        Specification.where(new EntitySpecification<>(spec, specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Company> companies = companyRepository.findAll(specification);
    List<CompanySummaryGridDto> companiesDto =
        companies.stream().map(companyMapper::companyToCompanySummaryGridDto).toList();
    return companiesDto;
  }

  private CompanySpecification getCompanySpecificationByCategory(String category, String type, CompanySummaryFilterDto filter) {
    List<Long> countries = filter.getCountries().stream()
        .map(LocationDto::getId)
        .collect(Collectors.toList());

    List<Long> offices = filter.getOffices().stream()
        .map(OfficeDto::getId)
        .collect(Collectors.toList());

    List<Long> linkedTo = filter.getLinkedTo().stream()
        .map(AfricinvestEntityDto::getId)
        .collect(Collectors.toList());

    List<Parameter> typeList = filter.getTypeList().stream()
        .map(parameterMapper::parameterDtoToParameter)
        .collect(Collectors.toList());

    AIUser currentUser = sessionBean.getUser();
    return new CompanySpecification(currentUser, category, countries, offices, linkedTo, typeList, type);
  }

  public void setCompanyDefaultClosingDate(Company company) {
    if (company.getClosingDate() == null) {
      String dateString = "31/12/2000";
      SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      try {
        Date date = format.parse(dateString);
        company.setClosingDate(date);
      } catch (ParseException e) {
        logger.error("An error occurred", e);
      }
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

  public List<CompanyView> getCompanyViewsByIdIn(Specification specification, PageRequest page) {
    List<Long> ids = projectionService.getCompanyIds(specification, page);

    CriteriaBuilder<Company> cb = criteriaBuilderFactory.create(entityManager, Company.class);

    CriteriaBuilder<CompanyView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(CompanyView.class), cb);

    cb.where("id").in(ids);

    Set<CompanyView> companyViews = new HashSet<>(viewCriteriaBuilder.getResultList());
    Map<Long, CompanyView> companyViewMap = companyViews.stream()
        .collect(Collectors.toMap(CompanyView::getId, companyView -> companyView));

    List<CompanyView> sortedCompanyViews = ids.stream()
        .map(companyViewMap::get)
        .collect(Collectors.toList());

    return sortedCompanyViews;
  }

  @Override
  public List<CompanyAgentDto> getCompanyAgentList(
      CompanyAgentFilterCriteria filter) {

    SpecificationConfig specificationConfig = new SpecificationConfig();
    specificationConfig.setSearchFields(Arrays.asList("name", "shortName"));

    CompanyAgentFilterSpecification agentSpec = new CompanyAgentFilterSpecification(filter);
    Specification<Company> specification =
        Specification.where(new EntitySpecification<>(agentSpec, specificationConfig));

    AccessRightsCompanySpecification accessRightsSpec = accessRightsSpecificationService.getCompaniesSpecification(
        PrivilegeLevelsConstants.LIST_ACCESS);
    specification = specification.and(accessRightsSpec);

    List<Company> companies = companyRepository.findAll(specification);
    List<CompanyAgentDto> res = companyMapper.companiesToAgentDtoList(companies);
    return res;
  }

  @Override
  public List<CompanySummaryGridDto> getCompaniesByCountries(List<String> countries) {
    CompanySummaryFilterDto filter = new CompanySummaryFilterDto();
    for (String name : countries) {
      countryRepository.findByWordSearch(name)
          .forEach(c -> filter.getCountries().add(new LocationDto(c.getId(), c.getName())));
    }
    // if no country matched the given names, return empty rather than all companies
    if (filter.getCountries().isEmpty()) {
      return List.of();
    }
    // NOTE: Do NOT apply access rights here - Phase 1 already did that
    // This method is only called from Phase 2 which intersects with Phase 1 results
    CompanySpecification spec = getCompanySpecificationByCategory(null, null, filter);
    Specification<Company> specification = Specification.where(new EntitySpecification<>(spec, new SpecificationConfig()));
    List<Company> companies = companyRepository.findAll(specification);
    logger.debug("getCompaniesByCountries: Found {} companies in countries: {}", companies.size(), countries);
    return companies.stream().map(companyMapper::companyToCompanySummaryGridDto).collect(Collectors.toList());
  }

  @Override
  public List<CompanySummaryGridDto> getCompaniesByOffices(List<String> officeNames) {
    CompanySummaryFilterDto filter = new CompanySummaryFilterDto();
    for (String name : officeNames) {
      officeRepository.findByOfficeNameAndActiveTrue(name)
          .forEach(o -> filter.getOffices().add(new OfficeDto(o.getId(), o.getOfficeName())));
    }
    // NOTE: Do NOT apply access rights here - Phase 1 already did that
    // This method is only called from Phase 2 which intersects with Phase 1 results
    CompanySpecification spec = getCompanySpecificationByCategory(null, null, filter);
    Specification<Company> specification = Specification.where(new EntitySpecification<>(spec, new SpecificationConfig()));
    List<Company> companies = companyRepository.findAll(specification);
    logger.debug("getCompaniesByOffices: Found {} companies in offices: {}", companies.size(), officeNames);
    return companies.stream().map(companyMapper::companyToCompanySummaryGridDto).collect(Collectors.toList());
  }

  @Override
  public List<CompanySummaryGridDto> getCompaniesByLinkedEntities(List<String> entityNames) {
    CompanySummaryFilterDto filter = new CompanySummaryFilterDto();
    for (String name : entityNames) {
      africinvestEntitySummaryRepository.findByNameLikeAndTypeInAndActiveTrue("%" + name + "%", List.of())
          .forEach(e -> filter.getLinkedTo().add(AfricinvestEntityDto.builder().id(e.getId()).build()));
    }
    // NOTE: Do NOT apply access rights here - Phase 1 already did that
    // This method is only called from Phase 2 which intersects with Phase 1 results
    CompanySpecification spec = getCompanySpecificationByCategory(null, null, filter);
    Specification<Company> specification = Specification.where(new EntitySpecification<>(spec, new SpecificationConfig()));
    List<Company> companies = companyRepository.findAll(specification);
    logger.debug("getCompaniesByLinkedEntities: Found {} companies linked to entities: {}", companies.size(), entityNames);
    return companies.stream().map(companyMapper::companyToCompanySummaryGridDto).collect(Collectors.toList());
  }

  @Override
  public List<CompanySummaryGridDto> getCompaniesByOwners(List<String> ownerNames) {
    Set<Long> ownerIds = new HashSet<>();
    for (String name : ownerNames) {
      List<AIUser> users = aiUserRepository.findByWordSearch(name);
      logger.debug("getCompaniesByOwners: Searched for owner='{}', found {} users: {}", 
          name, users.size(), users.stream().map(AIUser::getUsername).collect(Collectors.toList()));
      users.forEach(u -> ownerIds.add(u.getId()));
    }
    
    // If no owners found, return empty list
    if (ownerIds.isEmpty()) {
      logger.debug("getCompaniesByOwners: No owners found for names: {}", ownerNames);
      return List.of();
    }
    
    logger.debug("getCompaniesByOwners: Resolved owner names to IDs: {}", ownerIds);
    
    // Find all companies that have these owners
    // NOTE: We do NOT apply access rights here - Phase 1 already did that
    // This method is only called from Phase 2 which intersects with Phase 1 results
    List<Company> companies = companyRepository.findAll((root, query, cb) -> {
      // Join with owners and filter by owner IDs
      var ownerJoin = root.join("companyOwners", JoinType.INNER);
      query.distinct(true);  // Prevent duplicates from owner join
      return ownerJoin.get("id").in(ownerIds);
    });
    
    logger.debug("getCompaniesByOwners: Found {} companies with specified owners (no access rights filter applied here)", companies.size());
    
    List<CompanySummaryGridDto> results = companies.stream().map(companyMapper::companyToCompanySummaryGridDto).collect(Collectors.toList());
    logger.info("getCompaniesByOwners: Returning {} companies", results.size());
    return results;
  }

  @Override
  public List<CompanyAgentDto> getCompanyAgentListByAnyCriteria(CompanyAgentFilterCriteria filter) {
    List<CompanyAgentDto> results = getCompanyAgentList(filter);
    
    // Early exit: if baseline filter returns nothing, no need to apply additional filters
    if (results.isEmpty()) {
      logger.debug("getCompanyAgentListByAnyCriteria: Baseline filter returned 0 results, skipping multi-value filters");
      return List.of();
    }
    
    Set<Long> resultIds = results.stream().map(CompanyAgentDto::getId).collect(Collectors.toSet());
    int baselineCount = resultIds.size();

    if (filter.getCountries() != null && !filter.getCountries().isEmpty()) {
      Set<Long> countryIds = getCompaniesByCountries(filter.getCountries())
          .stream().map(CompanySummaryGridDto::getId).collect(Collectors.toSet());
      resultIds.retainAll(countryIds);
      logger.debug("getCompanyAgentListByAnyCriteria: After countries filter: {} → {} companies", baselineCount, resultIds.size());
      if (resultIds.isEmpty()) {
        logger.debug("getCompanyAgentListByAnyCriteria: Result set empty after countries filter, returning empty list");
        return List.of();
      }
    }

    if (filter.getOffices() != null && !filter.getOffices().isEmpty()) {
      Set<Long> officeIds = getCompaniesByOffices(filter.getOffices())
          .stream().map(CompanySummaryGridDto::getId).collect(Collectors.toSet());
      int beforeOffice = resultIds.size();
      resultIds.retainAll(officeIds);
      logger.debug("getCompanyAgentListByAnyCriteria: After offices filter: {} → {} companies", beforeOffice, resultIds.size());
      if (resultIds.isEmpty()) {
        logger.debug("getCompanyAgentListByAnyCriteria: Result set empty after offices filter, returning empty list");
        return List.of();
      }
    }

    if (filter.getLinkedEntities() != null && !filter.getLinkedEntities().isEmpty()) {
      Set<Long> linkedIds = getCompaniesByLinkedEntities(filter.getLinkedEntities())
          .stream().map(CompanySummaryGridDto::getId).collect(Collectors.toSet());
      int beforeLinked = resultIds.size();
      resultIds.retainAll(linkedIds);
      logger.debug("getCompanyAgentListByAnyCriteria: After linkedEntities filter: {} → {} companies", beforeLinked, resultIds.size());
      if (resultIds.isEmpty()) {
        logger.debug("getCompanyAgentListByAnyCriteria: Result set empty after linkedEntities filter, returning empty list");
        return List.of();
      }
    }

    if (filter.getOwners() != null && !filter.getOwners().isEmpty()) {
      Set<Long> ownerIds = getCompaniesByOwners(filter.getOwners())
          .stream().map(CompanySummaryGridDto::getId).collect(Collectors.toSet());
      int beforeOwners = resultIds.size();
      resultIds.retainAll(ownerIds);
      logger.debug("getCompanyAgentListByAnyCriteria: After owners filter: {} → {} companies", beforeOwners, resultIds.size());
      if (resultIds.isEmpty()) {
        logger.debug("getCompanyAgentListByAnyCriteria: Result set empty after owners filter, returning empty list");
        return List.of();
      }
    }

    List<CompanyAgentDto> finalResults = results.stream().filter(c -> resultIds.contains(c.getId())).collect(Collectors.toList());
    logger.info("getCompanyAgentListByAnyCriteria: Final result count: {} (baseline: {}, after all intersections: {})", 
               finalResults.size(), baselineCount, resultIds.size());
    return finalResults;
  }

  @Override
  public List<DocumentDto> getCompanyDocumentsByCompanyName(String companyName) {
    Optional<Long> accessibleCompanyId = resolveAccessibleCompanyIdByName(companyName);
    if (accessibleCompanyId.isEmpty()) {
      return List.of();
    }

    DocumentsFilterDto filter = new DocumentsFilterDto();
    filter.getRelatedToList().add(accessibleCompanyId.get());

    int page = 0;
    int pageSize = 200;
    List<DocumentDto> allDocuments = new ArrayList<>();
    while (true) {
      ResultListWrapper<DocumentDto> result = edmService.getDocumentPage(
          filter,
          PageRequest.of(page, pageSize),
          new SpecificationConfig("docDate", "DESC", "", ""));
      List<DocumentDto> pageResult = (List<DocumentDto>) result.getResults();
      allDocuments.addAll(pageResult);
      if (pageResult.size() < pageSize) {
        break;
      }
      page++;
    }

    return allDocuments;
  }


  @Override
  public List<ActionAgentDto> getCompanyActions(String companyName) {
    Optional<Long> accessibleCompanyId = resolveAccessibleCompanyIdByName(companyName);
    if (accessibleCompanyId.isEmpty()) {
      return List.of();
    }
    return companyActionService.getActionsByEntity(accessibleCompanyId.get(), null).stream()
            .map(action -> {
              if (action.getActionDate() != null) {
                Date convertedDate = new Date(action.getActionDate());
              }
              ActionAgentDto dto = new ActionAgentDto();
              dto.setActionDate(action.getActionDate() != null ? new Date(action.getActionDate()) : null);
              dto.setComment(action.getComment());
              dto.setComments(action.getComments());
              dto.setNote(action.getNote());
              dto.setProgress(action.getProgress());
              return dto;
            })
            .toList();
  }

  @Override
  public List<ActionAgentDto> getCompanyActionsByDate(String companyName, Date actionDate) {
    Optional<Long> accessibleCompanyId = resolveAccessibleCompanyIdByName(companyName);
    if (accessibleCompanyId.isEmpty() || actionDate == null) {
      return List.of();
    }
    Long companyId = accessibleCompanyId.get();
    long startOfDay = getStartOfDay(actionDate).getTime();
    long endOfDay = getEndOfDay(actionDate).getTime();
    return companyActionService.getActionsByEntity(companyId, null).stream()
            .filter(action -> action.getActionDate() != null
                    && action.getActionDate() >= startOfDay
                    && action.getActionDate() <= endOfDay)
            .map(action -> {
              ActionAgentDto dto = new ActionAgentDto();
              dto.setActionDate(action.getActionDate() != null ? new Date(action.getActionDate()) : null);
              dto.setComment(action.getComment());
              dto.setComments(action.getComments());
              dto.setNote(action.getNote());
              dto.setProgress(action.getProgress());
              return dto;
            })
            .toList();
  }
  @Override
  public List<FollowUpDto> getCompanyFollowUps(String companyName) {
    Optional<Long> accessibleCompanyId = resolveAccessibleCompanyIdByName(companyName);
    if (accessibleCompanyId.isEmpty()) {
      return List.of();
    }
    return followUpRepository.findByRelatedToId(accessibleCompanyId.get()).stream()
        .map(followUpMapper::followUpToFollowUpDto)
        .toList();
  }

  private Optional<Long> resolveAccessibleCompanyIdByName(String companyName) {
    if (companyName == null || companyName.isBlank()) {
      return Optional.empty();
    }
    return companyRepository.findByName(companyName.trim()).stream()
        .map(Company::getId)
        .filter(this::hasListAccessToCompany)
        .findFirst();
  }

  private boolean hasListAccessToCompany(Long companyId) {
    if (companyId == null) {
      return false;
    }
    Specification<Company> idSpecification = (root, query, cb) -> cb.equal(root.get("id"), companyId);
    Specification<Company> accessSpecification = idSpecification.and(
        accessRightsSpecificationService.getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    return companyRepository.count(accessSpecification) > 0;
  }

  private Date getStartOfDay(Date date) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    calendar.set(Calendar.HOUR_OF_DAY, 0);
    calendar.set(Calendar.MINUTE, 0);
    calendar.set(Calendar.SECOND, 0);
    calendar.set(Calendar.MILLISECOND, 0);
    return calendar.getTime();
  }

  private Date getEndOfDay(Date date) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    calendar.set(Calendar.HOUR_OF_DAY, 23);
    calendar.set(Calendar.MINUTE, 59);
    calendar.set(Calendar.SECOND, 59);
    calendar.set(Calendar.MILLISECOND, 999);
    return calendar.getTime();
  }
}
