package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.task.DeliverableTaskInstanceValidation;
import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.task.DeliverableTaskCompanyDetailsDto;
import com.africinvest.erp.dto.task.DeliverableTaskDetailsDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.DeliverableTaskNotFound;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.DeliverablePeriodIdentifierRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.TaskSpecification;
import com.africinvest.erp.repository.task.DeliverableTaskDispatchRepository;
import com.africinvest.erp.repository.task.DeliverableTaskRequestRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.repository.userManagement.UserProfileRepository;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskInstanceService;
import com.africinvest.erp.service.Deliverables.IDeliverableTaskMetricsService;
import com.africinvest.erp.service.Deliverables.IDelivrableTaskService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverableTasksServiceImpl implements IDelivrableTaskService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final TemplateRepository templateRepository;
  private final TemplateMapper templateMapper;
  private final UserProfileRepository userProfileRepository;
  private final CompanyProfileRepository companyProfileRepository;
  private final ProfileMapper profileMapper;
  private final DeliverableTaskRequestRepository deliverableTaskRequestRepository;
  private final CompanyRepository companyRepository;
  private final IParameterService parameterService;
  private final ParameterRepository parameterRepository;
  private final ParameterMapper parameterMapper;
  private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
  private final DeliverablePeriodIdentifierRepository deliverablePeriodIdentifierRepository;
  private final AIUserMapper aiUserMapper;
  private final TaskFactoryService taskFactoryService;
  private final CompanyPortalUserRepository companyPortalUserRepository;
  private final CompanyMapper companyMapper;
  private final DeliverableTasksMapper deliverableTasksMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DeliverableTasksUtil deliverableTasksUtil;
  private final IDeliverableTaskMetricsService deliverableTasksMetricsService;
  private final IDeliverableTaskInstanceService deliverableTaskInstanceService;


  @Override
  public DeliverableTasksParametersDto getDelivrableTasksParameters() {
    DeliverableTasksParametersDto dto = new DeliverableTasksParametersDto();

    List<Parameter> categories = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
    dto.setCategories(parameterMapper.parameterListToParameterDtoList(categories));

    List<String> periods = new ArrayList<>();
    for (PeriodEnum periodEnum : PeriodEnum.values()) {
      periods.add(periodEnum.toString().charAt(0)
          + periodEnum.toString().substring(1).replace("_", " ").toLowerCase());
    }
    dto.setPeriods(periods);

    List<Template> templates = templateRepository.findAllBySpecificMetricMetaIsNull();
    List<TemplateDto> templateDtos = templateMapper.templateListToTemplateDtoList(templates);

    dto.setTemplates(templateDtos);

    List<UserProfile> userProfiles = userProfileRepository.findAll();
    List<UserProfileDto> userProfileDtos = new ArrayList<>();

    for (UserProfile userProfile : userProfiles) {
      userProfileDtos.add(profileMapper.userProfileToUserProfileDto(userProfile));
    }
    dto.setUserProfiles(userProfileDtos);

    List<CompanyProfile> companyProfiles = companyProfileRepository.findAll();
    List<CompanyProfileDto> companyProfileDtos = new ArrayList<>();

    for (CompanyProfile companyProfile : companyProfiles) {
      companyProfileDtos.add(profileMapper.companyProfileToCompanyProfileDto(companyProfile));
    }
    dto.setCompanyProfiles(companyProfileDtos);

    return dto;
  }

  @Override
  @Transactional
  public DeliverableTaskRequestDto saveTask(DeliverableTaskRequestDto taskDtoReq) {
    if (taskDtoReq.getId() == null) {
      DeliverableTaskRequest task = deliverableTasksMapper.deliverableTaskRequestDtoToDeliverableTaskRequest(
          taskDtoReq);
      TaskFactory<DeliverableTaskRequest> taskFactory = new TaskFactory<>(
          taskFactoryService);
      DeliverableTaskDispatch dispatchTask = (DeliverableTaskDispatch) taskFactory
          .createTask(SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH, task);
      deliverableTaskDispatchRepository.save(dispatchTask);
      task.setTaskDispatch(dispatchTask);
      dispatchTask.setDeliverableTaskRequest(task);
      task.setLastSendingDate(new Date());
      return deliverableTasksMapper.deliverableTaskRequestToDeliverableTaskRequestDto(task);
    } else {
      // TODO Edit
    }
    return null;
  }


  @Override
  @Transactional
  public DeliverableTaskDispatch saveTaskDispatchFromFactory(DeliverableTaskRequest taskRequest) {
    deliverablePeriodIdentifierRepository.saveAll(taskRequest.getPeriodList());
    deliverableTaskRequestRepository.save(taskRequest);
    return createDispatchTask(taskRequest);
  }

  @SuppressWarnings("Duplicates")
  public DeliverableTaskDispatch createDispatchTask(
      DeliverableTaskRequest deliverableTaskRequest) {
    DeliverableTaskDispatch result = new DeliverableTaskDispatch();
    List<Company> companies = deliverableTasksUtil.fetchCompaniesByProfileAndInclExclLists(deliverableTaskRequest);
    List<AIUser> dispatchUsers = findDispatchers(companies, deliverableTaskRequest);
    List<AIUser> users = findUsersByProfileAndInclExclLists(companies, deliverableTaskRequest);
    result.setTemplateList(new ArrayList<>(deliverableTaskRequest.getTemplateList()));
    result.setPeriodList(
        new ArrayList<>(deliverableTaskRequest.getPeriodList()));
    result.setCompaniesValidators(companies);
    result.setTaskOwners(dispatchUsers);
    result.setUsersValidators(users);
    result.setCreationDate(new Date());
    result.setTemplateSelectionStrategy(deliverableTaskRequest.getTemplateSelectionStrategy());
    result.setCategoryList(new ArrayList<>(deliverableTaskRequest.getCategoryList()));
    return result;
  }

  @SuppressWarnings("Duplicates")
  public List<AIUser> findUsersByProfileAndInclExclLists(List<Company> companies,
      DeliverableTaskRequest deliverableTaskRequest) {
    List<AIUser> result = new ArrayList<>();
    for (Company company : companies) {
      for (Deal deal : company.getDeals()) {
        if (deal.getDynamicDealTeam() != null) {
          result.addAll(deliverableTasksUtil.extractValidatorsByUserProfile(deal.getDynamicDealTeam(),
              deliverableTaskRequest.getSentToUsers()));
        }
      }
    }
    if (deliverableTaskRequest.getExcludedUsers() != null) {
      result.removeAll(deliverableTaskRequest.getExcludedUsers());
    }
    if (deliverableTaskRequest.getIncludedUsers() != null) {
      result.addAll(deliverableTaskRequest.getIncludedUsers());
    }
    Set<AIUser> usersSet = new LinkedHashSet<>(result);
    result.clear();
    result.addAll(usersSet);
    return result;
  }


  public List<AIUser> findDispatchers(List<Company> companies,
      DeliverableTaskRequest deliverableTaskRequest) {
    List<AIUser> result = new ArrayList<>();
    for (Company company : companies) {
      for (Deal deal : company.getDeals()) {
        if (deal.getDynamicDealTeam() != null) {
          result.addAll(deliverableTasksUtil.extractValidatorsByUserProfile(deal.getDynamicDealTeam(),
              deliverableTaskRequest.getBeforeValidators()));
        }
      }
    }
    if (!deliverableTaskRequest.getIncludedUsersBeforeSending().isEmpty()) {
      result.addAll(deliverableTaskRequest.getIncludedUsersBeforeSending());
    }
    Set<AIUser> usersSet = new LinkedHashSet<>(result);
    result.clear();
    result.addAll(usersSet);
    return result;
  }


  @Override
  @Transactional
  public void deleteTask(Long id) {
    deliverableTaskDispatchRepository.deleteByDeliverableTaskRequest_Id(id);
  }

  @Override
  public PeriodParameterDto getScenarioPeriodParameter() {
    PeriodParameterDto parameters = new PeriodParameterDto();
    List<String> periodTypes = new ArrayList<>();
    List<String> months = new ArrayList<>();
    List<OrderedParameterDto> scenarios = new ArrayList<>();
    List<String> datePeriods = new ArrayList<>();

    for (PeriodTypeEnum periodTypeEnum : PeriodTypeEnum.values()) {
      periodTypes.add(periodTypeEnum.toString().charAt(0)
          + periodTypeEnum.toString().substring(1).replace("_", " ").toLowerCase());
    }
    parameters.setPeriodTypes(periodTypes);

    for (MonthEnum monthEnum : MonthEnum.values()) {
      months.add(
          monthEnum.toString().charAt(0) + monthEnum.toString().substring(1).replace("_", " ")
              .toLowerCase());
    }
    parameters.setMonths(months);

    scenarios.addAll(
        parameterService.getOrderedCollectionByType(ParameterTypeEnum.DELIVERABLE_SCENARIO));

    parameters.setScenarios(scenarios);

    for (DatePeriodEnum datePeriodEnum : DatePeriodEnum.values()) {
      datePeriods.add(datePeriodEnum.toString().charAt(0)
          + datePeriodEnum.toString().substring(1).replace("_", " ").toLowerCase());
    }
    parameters.setDatePeriods(datePeriods);

    return parameters;
  }

  @Override
  public void setDeliverableTaskDisabledStatus(Long id) throws DeliverableTaskNotFound {
    DeliverableTaskRequest deliverableTaskRequest = deliverableTaskRequestRepository.findById(id)
        .orElse(null);
    if (deliverableTaskRequest != null) {
      deliverableTaskRequest.setDisabled(!deliverableTaskRequest.isDisabled());
      deliverableTaskRequestRepository.save(deliverableTaskRequest);
    } else {
      throw new DeliverableTaskNotFound();
    }
  }

  @Override
  public ExcludedUsersAndCompanies getCompaniesAndUsersByProfile(
      List<CompanyProfileDto> companyProfileDtoList,
      List<UserProfileDto> userProfileDtoList) {
    ExcludedUsersAndCompanies excludedUsersAndCompanies = new ExcludedUsersAndCompanies();
    List<CompanyProfile> profiles = new ArrayList<>();
    List<UserProfile> userProfiles = new ArrayList<>();
    if (companyProfileDtoList != null) {
      for (CompanyProfileDto companyProfileDto : companyProfileDtoList) {
        profiles.add(profileMapper.companyProfileDtoToCompanyProfile(companyProfileDto));
      }
    }

    if (userProfileDtoList != null) {
      for (UserProfileDto userProfileDto : userProfileDtoList) {
        userProfiles.add(profileMapper.userProfileDtoToUserProfile(userProfileDto));
      }
    }
    List<Long> locationIds = new ArrayList<>();
    List<Long> officeIds = new ArrayList<>();
    List<Long> sectorIds = new ArrayList<>();
    List<Long> primarySectorIds = new ArrayList<>();
    List<Long> secondarySectorIds = new ArrayList<>();
    List<Long> fundsIds = new ArrayList<>();
    for (CompanyProfile profile : profiles) {
      if (profile.getOffice() != null) {
        officeIds.add(profile.getOffice().getId());
      }
      for (Location location : profile.getCountries()) {
        locationIds.add(location.getId());
      }
      for (GICS gics : profile.getSectors()) {
        sectorIds.add(gics.getId());
      }
      for (GICS primarySector : profile.getCompanySector()) {
        primarySectorIds.add(primarySector.getId());
      }
      for (GICS secondarySector : profile.getCompanyGroupIndustry()) {
        secondarySectorIds.add(secondarySector.getId());
      }
      for (Fund fund : profile.getFunds()) {
        fundsIds.add(fund.getId());
      }
    }
    List<Company> companies = (List<Company>) companyRepository
        .findCompanyByProfile(locationIds, officeIds, sectorIds, primarySectorIds, secondarySectorIds, new ArrayList<>(), fundsIds)
        .getResults();
    for (Company company : companies) {
      excludedUsersAndCompanies.getCompanies().add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(company));
    }
    List<AIUser> users = new ArrayList<>();
    if (userProfileDtoList != null) {
      for (Company company : companies) {
        for (Deal deal : company.getDeals()) {
          if (deal.getDynamicDealTeam() != null) {
            users.addAll(deliverableTasksUtil.extractValidatorsByUserProfile(deal.getDynamicDealTeam(), userProfiles));
          }
        }
      }
    }
    if (!excludedUsersAndCompanies.getCompanies().isEmpty()) {
      Set<AfricinvestEntityDto> distinctCompanies = new HashSet<>(
          excludedUsersAndCompanies.getCompanies());
      excludedUsersAndCompanies.setCompanies(
          new ArrayList<>(distinctCompanies));
    }
    if (!users.isEmpty()) {
      Set<AIUser> distinctUsers = new HashSet<>(users);
      excludedUsersAndCompanies.getUsers().clear();
      excludedUsersAndCompanies.setUsers(
          distinctUsers.stream().map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto).toList());
    }
    return excludedUsersAndCompanies;
  }


  @Transactional
  @Override
  public void validateTask(DeliverableTaskDispatchDetails dispatchReq) {
    DeliverableTaskDispatch taskDispatch = updateTaskDispatch(dispatchReq);
    deliverableTaskInstanceService.sendTaskInstances(taskDispatch);
  }


  public DeliverableTaskDispatch updateTaskDispatch(DeliverableTaskDispatchDetails dispatchReq) {
    DeliverableTaskDispatch taskDispatch = deliverableTaskDispatchRepository.findById(
        dispatchReq.getId()).orElse(null);
    taskDispatch.setStatus(TaskStatusEnum.VALIDATED);
    taskDispatch.setCompaniesValidators(
        companyMapper.companyNameDtoListToCompanyList(dispatchReq.getCompanyValidators()));
    taskDispatch.setUsersValidators(
        aiUserMapper.aiUserDtoListToAIUserList(dispatchReq.getUserValidators()));
    taskDispatch.setTemplateList(
        templateMapper.templateDtoListToTemplateList(dispatchReq.getTemplateList()));
    taskDispatch.getCategoryList().clear();
    for (ParameterDto categoryDto : dispatchReq.getCategoryList()) {
      taskDispatch.getCategoryList().add(parameterMapper.parameterDtoToParameter(categoryDto));
    }
    taskDispatch.setTemplateSelectionStrategy(
        DeliverableTemplateSelectionStrategyEnum.valueOf(
            dispatchReq.getTemplateSelectionStrategy()));
    taskDispatch.setPeriodList(
        (List<DeliverablePeriodIdentifier>) deliverablePeriodIdentifierRepository.saveAll(
            deliverableTasksMapper.periodDtoListToDeliverablePeriodIdentifierList(
                dispatchReq.getScenarioPeriods())));
    deliverableTaskDispatchRepository.save(taskDispatch);
    return taskDispatch;
  }


  @Override
  public ResultListWrapper<DeliverableTaskRequestDto> getDeliverableTasksPage(int page,
      int itemPerPage, DeliverableTaskFilterDto deliverableTaskFilterDto) {
    SpecificationConfig specificationConfig = new SpecificationConfig();
    List<Long> dealIds = deliverableTaskFilterDto.getDealName().stream().map(name -> name.getId()).collect(toList());
    TaskSpecification taskSpecification = new TaskSpecification(dealIds, deliverableTaskFilterDto.getSendDate());
    Specification<DeliverableTaskRequest> specification = Specification.where(
        new EntitySpecification<>(taskSpecification, specificationConfig));
    List<DeliverableTaskRequest> tasksList = deliverableTaskRequestRepository
        .findAll(specification, PageRequest.of(page - 1, itemPerPage)).getContent();
    List<DeliverableTaskRequestDto> taskDtos = new ArrayList<>();
    for (DeliverableTaskRequest task : tasksList) {
      taskDtos.add(deliverableTasksMapper.deliverableTaskRequestToDeliverableTaskRequestDto(task));
    }
    return new ResultListWrapper(deliverableTaskRequestRepository.count(), taskDtos);
  }

  @Transactional
  @Scheduled(cron = "${cron.tasks.at.07}")
  @Scheduled(cron = "${cron.tasks.at.12}")
  @Scheduled(cron = "${cron.tasks.at.17}")
  public void testForAllTasks() {
    Date now = new Date();
    List<DeliverableTaskRequest> allTasks = null;

    try {
      allTasks = deliverableTaskRequestRepository.findByDisabledIsFalse();
    } catch (Exception e) {
      System.err.println("Error retrieving tasks: " + e.getMessage());
      logger.error("An error occurred", e);
      return;
    }

    if (allTasks == null || allTasks.isEmpty()) {
      System.out.println("No tasks to process");
      return;
    }

    System.out.println("Daily Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.DAILY)
        .forEach(task -> task.setLastSendingDate(now));

    System.out.println("Weekly Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.WEEKLY)
        .forEach(task -> task.setLastSendingDate(now));

    System.out.println("Monthly Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.MONTHLY)
        .forEach(task -> task.setLastSendingDate(now));

    System.out.println("Quarterly Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.QUARTERLY)
        .forEach(task -> task.setLastSendingDate(now));

    System.out.println("Half Year Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.HALF_YEARLY)
        .forEach(task -> task.setLastSendingDate(now));

    System.out.println("Annual Task");
    allTasks.stream()
        .filter(task -> task.getPeriodicity() == PeriodEnum.ANNUAL)
        .forEach(task -> task.setLastSendingDate(now));

    try {
      deliverableTaskRequestRepository.saveAll(allTasks);
    } catch (Exception e) {
      System.err.println("Error batch saving tasks: " + e.getMessage());
      logger.error("An error occurred", e);

      for (DeliverableTaskRequest task : allTasks) {
        try {
          deliverableTaskRequestRepository.save(task);
        } catch (Exception ex) {
          System.err.println("Error saving task ID " + task.getId() + ": " + ex.getMessage());
        }
      }
    }
  }

  @Override
  public DeliverableTaskDetailsDto getTaskDetails(Long deliverableTaskRequestId) {
    DeliverableTaskDetailsDto result = new DeliverableTaskDetailsDto();
    DeliverableTaskRequest deliverableTaskRequest = deliverableTaskRequestRepository.findById(
        deliverableTaskRequestId).orElse(null);

    if (deliverableTaskRequest.getTaskDispatch().getStatus() != null) {
      if (!deliverableTaskRequest.getTaskDispatch().isValidated()) {
        result.setStatus("Pre-Sending");
        result.setResponsibles(
            aiUserMapper.aiUserListToAIUserDtoList(
                deliverableTaskRequest.getTaskDispatch().getTaskOwners()));
      } else if (deliverableTaskRequest.getTaskDispatch().isValidated()) {
        result.setStatus("In Progress");
        result.setCompaniesCount(
            deliverableTaskRequest.getTaskDispatch().getCompaniesValidators().size());

        Set<Template> distinctTemplates = new HashSet<>(deliverableTaskRequest.getTaskDispatch().getTemplateList());
        result.setTemplatesCount(distinctTemplates.size());

        result.setTemplates(distinctTemplates.stream()
            .map(Template::getName).collect(toList()));

        result.setIdentifiers(deliverableTaskRequest.getTaskDispatch().getPeriodList().stream()
            .map(deliverablePeriodIdentifier -> deliverablePeriodIdentifier.getScenarioPeriod()
                .getIdentifier()).collect(toList()));
        result.setCompaniesDetails(createCompaniesDetails(deliverableTaskRequest));
      }
    }
    if (!result.getCompaniesDetails().isEmpty() && result.getCompaniesDetails().stream()
        .allMatch(deliverableTaskCompanyDetailsDto ->
            !deliverableTaskCompanyDetailsDto.getStatus().equals("Pending") &&
                !deliverableTaskCompanyDetailsDto.getStatus().equals("Waiting for validation"))) {
      result.setStatus("Finished");
    }
    return result;
  }

  @Override
  public boolean checkCreationTask(DeliverableTaskRequestDto task) {
    DeliverableTaskRequest deliverableTaskRequest = deliverableTasksMapper.deliverableTaskRequestDtoToDeliverableTaskRequest(task);

    List<Parameter> categories = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.METRIC_CATEGORY);
    List<Company> companyList = deliverableTasksUtil.fetchCompaniesByProfileAndInclExclLists(deliverableTaskRequest);
    List<Parameter> categoryList = new ArrayList<>();

    return deliverableTasksMetricsService.checkIfTemplateCompanyMetricResponsibleIsEmpty(deliverableTaskRequest.getTemplateList(),
        categoryList, companyList, categories);
  }


  public List<DeliverableTaskCompanyDetailsDto> createCompaniesDetails(
      DeliverableTaskRequest deliverableTaskRequest) {
    List<DeliverableTaskCompanyDetailsDto> result = new ArrayList<>();
    for (DeliverableTaskInstance deliverableTaskInstance : deliverableTaskRequest.getTaskDispatch()
        .getTaskInstanceList()) {
      DeliverableTaskCompanyDetailsDto companyDetailsDto = new DeliverableTaskCompanyDetailsDto();
      companyDetailsDto.setCompanyName(
          deliverableTaskInstance.getCompanyValidator().getShortName());
      if (deliverableTaskInstance.getTaskInstanceValidations().isEmpty()) {
        companyDetailsDto.setStatus("Pending");
      } else {
        for (DeliverableTaskInstanceValidation deliverableTaskInstanceValidation : deliverableTaskInstance.getTaskInstanceValidations()) {
          if (deliverableTaskInstanceValidation.getStatus().equals(TaskStatusEnum.REJECTED)) {
            companyDetailsDto.setStatus("Rejected");
            break;
          } else if (deliverableTaskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
            companyDetailsDto.setStatus("Waiting for validation");
            break;
          }
        }
      }
      if (companyDetailsDto.getStatus() == null) {
        companyDetailsDto.setStatus("Validated");
      }

      companyDetailsDto.setCompanyPortalResponsibleList(
          aiUserMapper.companyPortalUserListToCompanyPortalUserDtoList(
              companyPortalUserRepository.findAllByCompanyId(
                  deliverableTaskInstance.getCompanyValidator().getId())));
      companyDetailsDto.setInternResponsibleList(
          aiUserMapper.aiUserListToAIUserDtoList(deliverableTaskInstance.getUserValidators()));

      List<AIUser> deliverableValidators =
          "Pending".equals(companyDetailsDto.getStatus()) ? deliverableTaskInstanceService.extractTaskValidators(
              deliverableTaskInstance)
              : deliverableTaskInstance
                  .getTaskInstanceValidations()
                  .stream()
                  .map(DeliverableTaskInstanceValidation::getConcernedUser)
                  .toList();
      companyDetailsDto.setDeliverableValidatorList(
          aiUserMapper.aiUserListToAIUserDtoList(deliverableValidators));
      result.add(companyDetailsDto);
    }
    return result;
  }


}
