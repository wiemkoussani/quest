package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDispatchDetails;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskHistoryDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskInstanceValidationStatusHistoryDto;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.DeliverableTaskNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.task.DeliverableTaskDispatchRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceValidationRepository;
import com.africinvest.erp.repository.task.DeliverableTaskInstanceValidationStatusHistoryRepository;
import com.africinvest.erp.service.Deliverables.IDeliverablePeriodicTaskService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverablePeriodicTaskServiceImpl implements IDeliverablePeriodicTaskService {

  private final TemplateMapper templateMapper;

  private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
  private final CompanyRepository companyRepository;

  private final SessionBean sessionBean;

  private final CompanyPortalSession cpSession;

  private final ParameterMapper parameterMapper;

  private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;

  private final AIUserMapper aiUserMapper;

  private final DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;

  private final CompanyMapper companyMapper;
  private final DeliverableTasksMapper deliverableTasksMapper;
  private final DeliverableTasksUtil deliverableTasksUtil;

  private final DeliverableTaskInstanceValidationStatusHistoryRepository taskInstanceValidationStatusHistoryRepository;

  @Override
  public ResultListWrapper<DeliverableTaskDto> getDeliverablePeriodicTasksByUser() {
    List<DeliverableTaskDto> result = new ArrayList<>();
    AIUser user = sessionBean.getUser();
    List<DeliverableTaskDispatch> taskDispatchList = deliverableTaskDispatchRepository
        .findByTaskOwnersContainsAndStatusAndArchivedByUsersNotContains(user,
            TaskStatusEnum.NOT_ANSWERED,
            user);
    List<DeliverableTaskInstance> taskInstanceList = deliverableTaskInstanceRepository
        .findAllByUserValidatorsContainingAndStatusAndArchivedByUsersNotContains(user,
            TaskStatusEnum.NOT_ANSWERED, user);
    List<DeliverableTaskInstanceValidation> taskValidationList = deliverableTaskInstanceValidationRepository
        .findByConcernedUserAndStatusAndArchivedByUsersNotContains(user,
            TaskStatusEnum.NOT_ANSWERED,
            user);
    for (DeliverableTaskDispatch task : taskDispatchList) {
      result.add(deliverableTasksMapper.deliverableTaskDispatchToDeliverableTaskDto(task));
    }
    for (DeliverableTaskInstance task : taskInstanceList) {
      result.add(deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskDto(task));
    }
    for (DeliverableTaskInstanceValidation task : taskValidationList) {
      result.add(
          deliverableTasksMapper.deliverableTaskInstanceValidationToDeliverableTaskDto(task));
    }
    long total;
    total = deliverableTaskInstanceRepository.countByUser(user, TaskStatusEnum.NOT_ANSWERED);
    total += deliverableTaskDispatchRepository.countByUser(user, TaskStatusEnum.NOT_ANSWERED);
    total += deliverableTaskInstanceValidationRepository.countByUser(user,
        TaskStatusEnum.NOT_ANSWERED);
    return new ResultListWrapper(total, result);
  }

  @Override
  public ResultListWrapper<DeliverableTaskDto> getArchivedDeliverablePeriodicTasksByUser() {
    List<DeliverableTaskDto> periodicTasksDto = new ArrayList<>();
    AIUser user = sessionBean.getUser();
    deliverableTaskInstanceRepository.findArchivedTaskByUser(user, TaskStatusEnum.NOT_ANSWERED);

    List<DeliverableTaskDispatch> taskDispatchList = deliverableTaskDispatchRepository.findArchivedTaskByUser(
        user,
        TaskStatusEnum.NOT_ANSWERED);
    List<DeliverableTaskInstance> taskInstanceList = deliverableTaskInstanceRepository.findArchivedTaskByUser(
        user,
        TaskStatusEnum.NOT_ANSWERED);
    List<DeliverableTaskInstanceValidation> taskValidationList = deliverableTaskInstanceValidationRepository
        .findArchivedTaskByUser(user, TaskStatusEnum.NOT_ANSWERED);
    for (DeliverableTaskDispatch task : taskDispatchList) {
      DeliverableTaskDto dto = deliverableTasksMapper.deliverableTaskDispatchToDeliverableTaskDto(
          task);
      dto.setArchived(true);
      periodicTasksDto.add(dto);
    }
    for (DeliverableTaskInstance task : taskInstanceList) {
      DeliverableTaskDto dto = deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskDto(
          task);
      dto.setArchived(true);
      periodicTasksDto.add(dto);
    }
    for (DeliverableTaskInstanceValidation task : taskValidationList) {
      DeliverableTaskDto dto = deliverableTasksMapper.deliverableTaskInstanceValidationToDeliverableTaskDto(
          task);
      dto.setArchived(true);
      periodicTasksDto.add(dto);
    }

    long total;
    total = deliverableTaskInstanceRepository.countArchivedTaskByUser(user,
        TaskStatusEnum.NOT_ANSWERED);
    total += deliverableTaskDispatchRepository.countArchivedTaskByUser(user,
        TaskStatusEnum.NOT_ANSWERED);
    total += deliverableTaskInstanceValidationRepository.countArchivedTaskByUser(user,
        TaskStatusEnum.NOT_ANSWERED);
    return new ResultListWrapper(total, periodicTasksDto);
  }

  @Override
  @Transactional
  public DeliverableTaskDispatchDetails getTaskDispatch(Long taskId) {
    DeliverableTaskDispatchDetails result = new DeliverableTaskDispatchDetails();
    DeliverableTaskDispatch task = deliverableTaskDispatchRepository.findById(taskId).orElse(null);
    DeliverableTaskRequest deliverableTaskRequest = task.getDeliverableTaskRequest();
    result.setId(task.getId());
    List<Company> companies = deliverableTasksUtil.fetchCompaniesByProfileAndInclExclLists(deliverableTaskRequest);
    Set<Company> companiesSet = new LinkedHashSet<>(companies);
    companies.clear();
    companies.addAll(companiesSet);
    for (Company company : companies) {
      result.getCompanyValidators().add(companyMapper.companyToCompanyNameDto(company));
    }
    List<AIUser> userValidators = findSentToUsersByProfile(companies, deliverableTaskRequest);
    Set<AIUser> usersSet = new LinkedHashSet<>(userValidators);
    userValidators.clear();
    userValidators.addAll(usersSet);
    for (AIUser user : userValidators) {
      result.getUserValidators().add(aiUserMapper.aiUserToSimpleAIUserDto(user));
    }
    for (DeliverablePeriodIdentifier deliverablePeriodIdentifier : task.getPeriodList()) {
      result.getScenarioPeriods().add(
          deliverableTasksMapper.periodToPeriodDto(
              deliverablePeriodIdentifier.getScenarioPeriod()));
    }
    for (Template template : task.getTemplateList()) {
      result.getTemplateList().add(templateMapper.templateToTemplateDto(template));
    }
    result.setTemplateSelectionStrategy(task.getTemplateSelectionStrategy().toString());
    result.setCategoryList(parameterMapper.parameterListToParameterDtoList(task.getCategoryList()));
    return result;
  }

  @Override
  public void deletePeriodicTask(Long taskId) {
    deliverableTaskInstanceRepository.deleteById(taskId);
  }

  @Override
  public ResultListWrapper<DeliverableTaskDto> getDeliverablePeriodicTasksByCompany() {
    List<DeliverableTaskDto> result = new ArrayList<>();
    CompanyPortalUser companyPortalUser = cpSession.getUser();
    List<TaskStatusEnum> statusList = Arrays.asList(TaskStatusEnum.NOT_ANSWERED, TaskStatusEnum.REVALIDATION);
    List<DeliverableTaskInstance> taskInstanceList;
    Company company = companyRepository.findById(cpSession.getUser().getCompany().getId()).orElse(null);
    if (company != null && company.getType() != null && company.getType().getValue().equals("SICAR")) {

      taskInstanceList = deliverableTaskInstanceRepository
          .findAllBySicarCompanyAndStatusIn(company, statusList);
    } else {
      taskInstanceList = deliverableTaskInstanceRepository
          .findAllByCompanyValidatorAndStatusIn(company,
              statusList);
    }

    for (DeliverableTaskInstance task : taskInstanceList) {
      result.add(deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskDto(task));
    }
    return new ResultListWrapper(
        deliverableTaskInstanceRepository.countByCompany(companyPortalUser.getCompany(),
            TaskStatusEnum.NOT_ANSWERED), result);
  }

  @Override
  public ResultListWrapper<DeliverableTaskDto> getArchivedDeliverablePeriodicTasksByCompany() {
    // List<DeliverablePeriodicTaskDto> periodicTasksDto = new ArrayList<>();
    // List<DeliverableTaskInstance> periodicTasks = new ArrayList<>();
    // CompanyPortalUser companyPortalUser = cpSession.getUser();
    // periodicTasks =
    // deliverableTaskInstanceRepository.findArchivedTaskByCompany(companyPortalUser.getCompany());
    // for (DeliverableTaskInstance task : periodicTasks) {
    // periodicTasksDto.add(deliverableTasksConverter.toDeliverablePeriodicTaskDto(task));
    // }
    // return new ResultListWrapper(
    // deliverableTaskInstanceRepository.countArchivedTaskByCompany(companyPortalUser.getCompany()),
    // periodicTasksDto);
    return null;
  }

  @Override
  public DeliverableTaskDto archiveDeliverablePeriodicTaskByUser(Long taskId,
      DeliverableTaskValidationTypeEnum validationType, Boolean changeToCurrentTasks)
      throws DeliverableTaskNotFoundException {
    DeliverableTaskDto dto = null;
    AIUser user = sessionBean.getUser();
    switch (validationType) {
      case VALIDATION:
        DeliverableTaskInstance taskInstance = deliverableTaskInstanceRepository.findById(taskId)
            .orElse(null);
        if (taskInstance == null) {
          throw new DeliverableTaskNotFoundException();
        }
        if (changeToCurrentTasks) {
          taskInstance.getArchivedByUsers().add(user);
        } else {
          taskInstance.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
        }
        deliverableTaskInstanceRepository.save(taskInstance);
        dto = deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskDto(taskInstance);
        break;
      case BEFORE_VALIDATION:
        DeliverableTaskDispatch taskDispatch = deliverableTaskDispatchRepository.findById(taskId)
            .orElse(null);
        if (taskDispatch == null) {
          throw new DeliverableTaskNotFoundException();
        }
        if (changeToCurrentTasks) {
          taskDispatch.getArchivedByUsers().add(user);
        } else {
          taskDispatch.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
        }
        deliverableTaskDispatchRepository.save(taskDispatch);
        dto = deliverableTasksMapper.deliverableTaskDispatchToDeliverableTaskDto(taskDispatch);
        break;
      case AFTER_VALIDATION:
        DeliverableTaskInstanceValidation taskInstanceValidation = deliverableTaskInstanceValidationRepository
            .findByDeliverableTaskInstanceId(taskId);
        if (taskInstanceValidation == null) {
          throw new DeliverableTaskNotFoundException();
        }
        if (changeToCurrentTasks) {
          taskInstanceValidation.getArchivedByUsers().add(user);
        } else {
          taskInstanceValidation.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
        }
        deliverableTaskInstanceValidationRepository.save(taskInstanceValidation);
        dto = deliverableTasksMapper.deliverableTaskInstanceValidationToDeliverableTaskDto(
            taskInstanceValidation);
        break;
      default:
        break;
    }
    return dto;
  }

  @Override
  public DeliverableTaskDto archiveDeliverablePeriodicTaskByCompany(Long taskId) {
    // DeliverableTaskInstance deliverableTaskInstance =
    // deliverablePeriodicTaskRepository.findById(taskId);
    // CompanyPortalUser companyPortalUser = cpSession.getUser();
    // deliverableTaskInstance.getArchivedByCompanies().add(companyPortalUser.getCompany());
    // deliverablePeriodicTaskRepository.save(deliverableTaskInstance);
    // DeliverablePeriodicTaskDto dto = deliverableTasksConverter
    // .toDeliverablePeriodicTaskDto(deliverableTaskInstance);
    // return dto;
    return null;
  }

  @Override
  public ResultListWrapper<DeliverableTaskHistoryDto> getDeliverablePeriodicTasksHistoryByCompany(int page, int itemPerPage) {
    CompanyPortalUser companyPortalUser = cpSession.getUser();
    List<TaskStatusEnum> statusList = Arrays.asList(TaskStatusEnum.VALIDATED, TaskStatusEnum.REVALIDATION);
    List<DeliverableTaskInstance> taskInstanceList;
    Company company = companyRepository.findById(companyPortalUser.getCompany().getId()).orElse(null);
    if (company != null && company.getType() != null && company.getType().getValue().equals("SICAR")) {
      taskInstanceList = deliverableTaskInstanceRepository
          .findAllBySicarCompanyAndStatusInOrderByIdDesc(company, statusList,
              PageRequest.of(page - 1, itemPerPage)).getContent();
    } else {
      taskInstanceList = deliverableTaskInstanceRepository
          .findAllByCompanyValidatorAndStatusInOrderByIdDesc(company,
              statusList, PageRequest.of(page - 1, itemPerPage)).getContent();
    }

    List<DeliverableTaskHistoryDto> deliverableTaskHistories = new ArrayList<>();

    for (DeliverableTaskInstance task : taskInstanceList) {
      DeliverableTaskHistoryDto deliverableTaskHistory;
      deliverableTaskHistory = deliverableTasksMapper.deliverableTaskInstanceToDeliverableTaskHistoryDto(task);

      deliverableTaskHistories.add(deliverableTaskHistory);
    }
    return new ResultListWrapper<>(deliverableTaskInstanceRepository.countByCompany(companyPortalUser.getCompany(),
        TaskStatusEnum.VALIDATED), deliverableTaskHistories);
  }

  @Override
  public List<DeliverableTaskInstanceValidationStatusHistoryDto> getDeliverablePeriodicTasksHistoryDetails(Long taskId) {
    List<DeliverableTaskInstanceValidationStatusHistory> validationStatusHistories = taskInstanceValidationStatusHistoryRepository.findByDeliverableTaskInstanceId(
        taskId);
    return validationStatusHistories.stream()
        .map(deliverableTasksMapper::deliverableTaskInstanceValidationStatusHistoryToDeliverableTaskInstanceValidationStatusHistoryDto)
        .toList();

  }

  private List<AIUser> findSentToUsersByProfile(List<Company> companies,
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
    result.addAll(deliverableTaskRequest.getIncludedUsers());
    result.removeAll(deliverableTaskRequest.getExcludedUsers());
    Set<AIUser> usersSet = new LinkedHashSet<>(result);
    result.clear();
    result.addAll(usersSet);
    return result;
  }


}
