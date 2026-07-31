package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodIdentifier;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodTaskInstance;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.task.TaskShortDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.DeliverablePeriodIdentifierRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

@Mapper(config = GlobalMapperConfig.class, uses = {TemplateMapper.class, ProfileMapper.class,
    AIUserMapper.class,
    ParameterMapper.class, CompanyMapper.class,
    AfricinvestEntityMapper.class})

public abstract class DeliverableTasksMapper {

  @Autowired
  protected AIUserRepository userRepository;
  @Autowired
  protected CompanyRepository companyRepository;
  @Autowired
  private DeliverablePeriodIdentifierRepository deliverablePeriodIdentifierRepository;
  @Autowired
  private TemplateMapper templateMapper;
  @Autowired
  private ParameterMapper parameterMapper;
  @Autowired
  private DeliverableTasksMapper deliverableTasksMapper;


  @Mapping(target = "period", source = "periodicity", qualifiedByName = "transformEnumToReadableString")
  public abstract TaskShortDto deliverableTaskRequestToTaskShortDto(DeliverableTaskRequest task);


  @Mapping(target = "periodList", source = "scenarioPeriods")
  @Mapping(target = "includedUsers", source = "taskDto", qualifiedByName = "getIncludedUsersFromDeliverableTaskRequestDto")
  @Mapping(target = "excludedUsers", source = "taskDto", qualifiedByName = "getExcludedUsersFromDeliverableTaskRequestDto")
  @Mapping(target = "includedCompanies", source = "taskDto", qualifiedByName = "getIncludedCompaniesFromDeliverableTaskRequestDto")
  @Mapping(target = "excludedCompanies", source = "taskDto", qualifiedByName = "getExcludedCompaniesFromDeliverableTaskRequestDto")
  @Mapping(target = "includedUsersAfterSending", source = "taskDto", qualifiedByName = "getIncludedUsersAfterSendingFromDeliverableTaskRequestDto")
  @Mapping(target = "includedUsersBeforeSending", source = "taskDto", qualifiedByName = "getIncludedUsersBeforeSendingFromDeliverableTaskRequestDto")
  @Mapping(target = "templateList", source = "taskDto", qualifiedByName = "getTemplateListFromDeliverableTaskRequestDto")
  @Mapping(target = "categoryList", source = "taskDto", qualifiedByName = "getCategoryListFromDeliverableTaskRequestDto")
  @Mapping(target = "periodicity", source = "periodicity", qualifiedByName = "setDeliverableTaskRequestPeriodicity")
  public abstract DeliverableTaskRequest deliverableTaskRequestDtoToDeliverableTaskRequest(
      DeliverableTaskRequestDto taskDto);


  public abstract List<DeliverablePeriodIdentifier> periodDtoListToDeliverablePeriodIdentifierList(
      List<PeriodDto> scenarioPeriods);


  public DeliverablePeriodIdentifier createDeliverablePeriodIdentifier(PeriodDto periodDto) {
    DeliverablePeriodIdentifier result = deliverablePeriodIdentifierRepository
        .findFirstByScenarioPeriodIdentifier(periodDto.getIdentifier());
    if (result == null) {
      result = new DeliverablePeriodIdentifier();
      result.setScenarioPeriod(periodDtoToPeriod(periodDto));
    }
    return result;
  }

  @Mapping(target = "periodicity", source = "periodicity", qualifiedByName = "transformEnumToReadableString")
  @Mapping(target = "scenarioPeriods", source = "task", qualifiedByName = "getScenarioPeriodsFromDeliverableTaskRequest")
  public abstract DeliverableTaskRequestDto deliverableTaskRequestToDeliverableTaskRequestDto(
      DeliverableTaskRequest task);

  @Mapping(target = "periodOrDate", source = "periodOrDate", qualifiedByName = "transformEnumToReadableString")
  @Mapping(target = "periodType", source = "periodType", qualifiedByName = "transformEnumToReadableString")
  public abstract PeriodDto periodToPeriodDto(Period period);

  @Mapping(target = "periodOrDate", source = "periodOrDate", qualifiedByName = "stringToPeriodOrDate")
  @Mapping(target = "periodType", source = "periodType", qualifiedByName = "stringToPeriodType")
  public abstract Period periodDtoToPeriod(PeriodDto dto);

  @Mapping(target = "name", source = "deliverableTaskRequest.name")
  @Mapping(target = "period", source = "deliverableTaskRequest.periodicity")
  @Mapping(target = "validationType", constant = "BEFORE_VALIDATION")
  protected abstract DeliverableTaskDto deliverableTaskDispatchToDeliverableTaskDtoLocal(
      @MappingTarget DeliverableTaskDto deliverableTaskDto, DeliverableTaskDispatch deliverableTaskDispatch);

  public DeliverableTaskDto deliverableTaskDispatchToDeliverableTaskDto(DeliverableTaskDispatch deliverableTaskDispatch) {
    DeliverableTaskDto deliverableTaskDto = taskToDeliverableTaskDto(deliverableTaskDispatch);
    return deliverableTaskDispatchToDeliverableTaskDtoLocal(deliverableTaskDto, deliverableTaskDispatch);
  }

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "validationType", constant = "VALIDATION")
  @Mapping(target = "name", source = "taskDispatch.deliverableTaskRequest.name")
  @Mapping(target = "period", source = "taskDispatch.deliverableTaskRequest.periodicity")
  @Mapping(target = "companyValidator", source = "companyValidator")
  @Mapping(target = "deliverableTemplateList", source = "taskDispatch.templateList")
  protected abstract DeliverableTaskDto deliverableTaskInstanceToDeliverableTaskDtoLocal(@MappingTarget DeliverableTaskDto deliverableTaskDto,
                                                                                         DeliverableTaskInstance deliverableTaskInstance);

  public DeliverableTaskDto deliverableTaskInstanceToDeliverableTaskDto(DeliverableTaskInstance deliverableTaskInstance) {
    DeliverableTaskDto deliverableTaskDto = taskToDeliverableTaskDto(deliverableTaskInstance);
    return deliverableTaskInstanceToDeliverableTaskDtoLocal(deliverableTaskDto, deliverableTaskInstance);
  }

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "deliverableTaskInstance.id")
  @Mapping(target = "taskInstanceValidationRequestId", source = "id")
  @Mapping(target = "validationType", constant = "AFTER_VALIDATION")
  @Mapping(target = "name", source = "deliverableTaskInstance.taskDispatch.deliverableTaskRequest.name")
  @Mapping(target = "period", source = "deliverableTaskInstance.taskDispatch.deliverableTaskRequest.periodicity")
  @Mapping(target = "companyValidator", source = "deliverableTaskInstance.companyValidator")
  @Mapping(target = "sicarCompany", source = "deliverableTaskInstance.sicarCompany")
  @Mapping(target = "deliverableTemplateList", source = "deliverableTaskInstance.taskDispatch.templateList")
  protected abstract DeliverableTaskDto deliverableTaskInstanceValidationToDeliverableTaskDtoLocal(
      @MappingTarget DeliverableTaskDto deliverableTaskDto, DeliverableTaskInstanceValidation deliverableTaskInstanceValidation);

  public DeliverableTaskDto deliverableTaskInstanceValidationToDeliverableTaskDto(DeliverableTaskInstanceValidation deliverableTaskInstanceValidation) {
    DeliverableTaskDto deliverableTaskDto = taskToDeliverableTaskDto(deliverableTaskInstanceValidation);
    return deliverableTaskInstanceValidationToDeliverableTaskDtoLocal(deliverableTaskDto, deliverableTaskInstanceValidation);
  }

  @Mapping(target = "deadlineDate", source = "deadline")
  @Mapping(target = "type", source = "specificType")
  public abstract DeliverableTaskDto taskToDeliverableTaskDto(Task task);

  public abstract DeliverablePeriodTaskInstanceDto deliverablePeriodTaskInstanceToDeliverablePeriodTaskInstanceDto(
      DeliverablePeriodTaskInstance deliverablePeriodTaskInstance);


  public abstract DeliverablePeriodIdentifierDto deliverablePeriodIdentifierToDeliverablePeriodIdentifierDto(
      DeliverablePeriodIdentifier deliverablePeriodIdentifier);


  @Named("getIncludedUsersFromDeliverableTaskRequestDto")
  protected List<AIUser> getIncludedUsersFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getIncludedUsers() != null) {
      List<Long> ids = new ArrayList<Long>();
      for (AfricinvestEntityDto includedUser : taskDto.getIncludedUsers()) {
        ids.add(includedUser.getId());
      }
      return (List<AIUser>) userRepository.findAllById(ids);
    }
    return new ArrayList<>();
  }

  @Named("getExcludedUsersFromDeliverableTaskRequestDto")
  protected List<AIUser> getExcludedUsersFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getExcludedUsers() != null) {
      List<Long> ids = new ArrayList<Long>();
      for (AfricinvestEntityDto excludedUser : taskDto.getExcludedUsers()) {
        ids.add(excludedUser.getId());
      }
      return (List<AIUser>) userRepository.findAllById(ids);
    }
    return new ArrayList<>();
  }

  @Named("getIncludedCompaniesFromDeliverableTaskRequestDto")
  protected List<Company> getIncludedCompaniesFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getIncludedCompanies() != null) {
      List<Long> ids = new ArrayList<Long>();
      for (AfricinvestEntityDto includedCompanies : taskDto.getIncludedCompanies()) {
        ids.add(includedCompanies.getId());
      }
      return (List<Company>) companyRepository.findAllById(ids);
    }
    return new ArrayList<>();
  }

  @Named("getExcludedCompaniesFromDeliverableTaskRequestDto")
  protected List<Company> getExcludedCompaniesFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getExcludedCompanies() != null) {
      List<Long> ids = new ArrayList<Long>();
      for (AfricinvestEntityDto excludedCompanies : taskDto.getExcludedCompanies()) {
        ids.add(excludedCompanies.getId());
      }
      return (List<Company>) companyRepository.findAllById(ids);
    }
    return new ArrayList<>();
  }

  @Named("getIncludedUsersAfterSendingFromDeliverableTaskRequestDto")
  protected Set<AIUser> getIncludedUsersAfterSendingFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getIncludedUsersAfterSending() == null) {
      return new HashSet<>();
    }

    return taskDto.getIncludedUsersAfterSending().stream()
        .map(aiUserDto -> userRepository.findById(aiUserDto.getId()).orElse(null))
        .collect(toSet());
  }

  @Named("getIncludedUsersBeforeSendingFromDeliverableTaskRequestDto")
  protected Set<AIUser> getIncludedUsersBeforeSendingFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (taskDto.getIncludedUsersBeforeSending() == null) {
      return new HashSet<>();
    }
    return taskDto.getIncludedUsersBeforeSending().stream()
        .map(aiUserDto -> userRepository.findById(aiUserDto.getId()).orElse(null))
        .collect(toSet());
  }

  @Named("getTemplateListFromDeliverableTaskRequestDto")
  protected List<Template> getTemplateListFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (DeliverableTemplateSelectionStrategyEnum.valueOf(taskDto.getTemplateSelectionStrategy())
        == DeliverableTemplateSelectionStrategyEnum.Manually) {
      return templateMapper.templateDtoListToTemplateList(taskDto.getTemplateList());
    }
    return new ArrayList<>();
  }

  @Named("getCategoryListFromDeliverableTaskRequestDto")
  protected List<Parameter> getCategoryListFromDeliverableTaskRequestDto(
      DeliverableTaskRequestDto taskDto) {
    if (DeliverableTemplateSelectionStrategyEnum.valueOf(taskDto.getTemplateSelectionStrategy())
        == DeliverableTemplateSelectionStrategyEnum.AutoSelect) {
      return parameterMapper.parameterDtoListToParametersList(taskDto.getCategoryList());
    }
    return new ArrayList<>();
  }

  @Named("setDeliverableTaskRequestPeriodicity")
  public PeriodEnum setDeliverableTaskRequestPeriodicity(String periodicity) {
    if (periodicity != null) {
      return PeriodEnum.valueOf(periodicity);
    } else {
      return null;
    }
  }

  @Named("transformEnumToReadableString")
  protected String transformTaskPeriodicityToString(Enum periodicity) {
    return periodicity == null ? null : periodicity.toString().charAt(0)
        + periodicity.toString().substring(1).replace("_", " ").toLowerCase();
  }

  @Named("getScenarioPeriodsFromDeliverableTaskRequest")
  protected List<PeriodDto> getScenarioPeriodsFromDeliverableTaskRequest(
      DeliverableTaskRequest task) {
    if (task.getPeriodList() == null) {
      return new ArrayList<>();
    }
    return task.getPeriodList().stream().map(DeliverablePeriodIdentifier::getScenarioPeriod)
        .map(deliverableTasksMapper::periodToPeriodDto).collect(Collectors.toList());
  }

  @Named("stringToPeriodOrDate")
  protected DatePeriodEnum stringToPeriodOrDate(String string) {
    return DatePeriodEnum.valueOf(string.toUpperCase());
  }

  @Named("stringToPeriodType")
  protected PeriodTypeEnum stringToPeriodType(String string) {
    return PeriodTypeEnum.valueOf(string.toUpperCase());
  }

  @Mapping(target = "name", source = "taskDispatch.deliverableTaskRequest.name")
  @Mapping(target = "status", source = "deliverableTaskInstance", qualifiedByName = "constructStatusFromDeliverableTaskInstance")
  public abstract DeliverableTaskHistoryDto deliverableTaskInstanceToDeliverableTaskHistoryDto(DeliverableTaskInstance deliverableTaskInstance);

  @Named("constructStatusFromDeliverableTaskInstance")
  protected String constructStatusFromDeliverableTaskInstance(DeliverableTaskInstance deliverableTaskInstance) {
    if (deliverableTaskInstance.getStatus().equals(TaskStatusEnum.REVALIDATION))
      return "Re-validation";

    for (DeliverableTaskInstanceValidation deliverableTaskInstanceValidation : deliverableTaskInstance.getTaskInstanceValidations()) {
      if (deliverableTaskInstanceValidation.getStatus().equals(TaskStatusEnum.REJECTED)) {
        return "Rejected";
      } else if (deliverableTaskInstanceValidation.getStatus().equals(TaskStatusEnum.NOT_ANSWERED)) {
        return "Pending";
      }
    }
    if (!deliverableTaskInstance.getTaskInstanceValidations().isEmpty())
      return "Validated";
    return null;
  }

  @Named("getSubmitDateFromDeliverableTaskInstance")
  protected Date getSubmitDateFromDeliverableTaskInstance(DeliverableTaskInstance deliverableTaskInstance) {
    return deliverableTaskInstance.getTaskInstanceValidations().isEmpty() ? null : deliverableTaskInstance.getTaskInstanceValidations().get(0).getCreationDate();
  }

  @Named("deliverableTaskInstanceValidationStatusHistoryToDeliverableTaskInstanceValidationStatusHistoryDto")
  public abstract DeliverableTaskInstanceValidationStatusHistoryDto deliverableTaskInstanceValidationStatusHistoryToDeliverableTaskInstanceValidationStatusHistoryDto(DeliverableTaskInstanceValidationStatusHistory deliverableTaskInstanceValidationStatusHistory);


}
