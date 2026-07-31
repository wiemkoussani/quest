package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.task.TaskOpportunityEvaluation;
import com.africinvest.erp.domain.task.TaskOpportunityValidation;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.UserEvaluationDto;
import com.africinvest.erp.dto.task.TaskOpportunityEvaluationDto;
import com.africinvest.erp.dto.task.TaskOpportunityValidationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;


@Mapper(config = GlobalMapperConfig.class, uses = {
    DealOpportunityMapper.class,
    StatusHistoryMapper.class,
    AIUserMapper.class,
    InvestmentEntityMapper.class,
    AfricinvestEntityMapper.class,
    CurrencyMapper.class,
    ParameterMapper.class,
    DealMapper.class
})
public abstract class TaskOpportunityMapper {


  @Autowired
  protected AIUserMapper aiUserMapper;


  @Named("getEvaluationsByUser")
  public List<UserEvaluationDto> getEvaluationsByUser(List<TaskOpportunityEvaluation> taskOpportunityEvaluations) {
    List<UserEvaluationDto> result = new ArrayList<>();

    for (TaskOpportunityEvaluation taskOpportunityEvaluation : taskOpportunityEvaluations) {
      AIUserDto aiUserDto = aiUserMapper.aiUsertoAIUserDto(taskOpportunityEvaluation.getConcernedUser());

      result.add(new UserEvaluationDto(aiUserDto, taskOpportunityEvaluation.getStatus().toString(), taskOpportunityEvaluation.getComment()));
    }

    return result;
  }


  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "dealDetails", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.dealOpportunity")
  @Mapping(target = "evaluations", source = "taskOpportunityDefinitionInstance.taskOpportunityEvaluations", qualifiedByName = "getEvaluationsByUser")
  @Mapping(target = "sourceName", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.dealOpportunity.sicarCompany.shortName")
  @Mapping(target = "taskOpportunityDefinitionStatusHistories", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.taskOpportunityDefinitionStatusHistories")
  public abstract TaskOpportunityValidationDto taskOpportunityValidationToTaskOpportunityValidationDto(TaskOpportunityValidation taskOpportunityValidation);


  @Mapping(target = "type", source = "specificType")
  @Mapping(target = "dealDetails", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.dealOpportunity")
  @Mapping(target = "sourceName", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.dealOpportunity.sicarCompany.shortName")
  @Mapping(target = "taskOpportunityDefinitionStatusHistories", source = "taskOpportunityDefinitionInstance.taskOpportunityDefinition.taskOpportunityDefinitionStatusHistories")
  public abstract TaskOpportunityEvaluationDto taskOpportunityEvaluationToTaskOpportunityEvaluationDto(TaskOpportunityEvaluation taskOpportunityEvaluation);


}
