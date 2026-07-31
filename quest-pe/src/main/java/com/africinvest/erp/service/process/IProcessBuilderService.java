package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.ProcessDefinitionDto;

import java.util.List;

import org.springframework.data.domain.PageRequest;

public interface IProcessBuilderService {

  ResultListWrapper<ProcessDefinitionDto> getProcessDefinitionPage(PageRequest pageRequest,
                                                                   SpecificationConfig specificationConfig);

  List<ProcessDefinitionDto> getProcessDefinitionList();

  List<ProcessDefinitionDto> getProcessDefinitionListByDealId(Long id);

  List<ProcessDefinitionDto> getProcessDefinitionListByWorkflowId(Long id);

  ProcessDefinitionDto getProcessDefinitionById(Long id);

  ProcessDefinitionDto saveProcessDefinition(ProcessDefinitionDto processDefinitionDto);

  ProcessDefinitionDto updateProcessDefinition(ProcessDefinitionDto processDefinitionDto);

  void removeProcessDefinition(Long id);

}
