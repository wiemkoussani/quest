package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.BriefChecklistInstanceSummaryModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.CustomChecklist;
import com.africinvest.erp.dto.checklist.*;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class})

public interface CustomChecklistMapper {


  ChecklistInstance checklistInstanceDtoToChecklistInstance(ChecklistInstanceDto dto);


  ChecklistInstanceDto checklistInstanceToChecklistInstanceDto(ChecklistInstance checklistInstance);


  @Mapping(target = "customChecklist", source = "customChecklist")
  ChecklistAuditDTO customChecklistToCustomChecklistAuditDTO(CustomChecklist customChecklist);


  CustomChecklist customChecklistDtoToCustomChecklist(CustomChecklistDto customChecklistDto);


  CustomChecklistDto customChecklistToCustomChecklistDto(CustomChecklist customChecklist);


  @Mapping(target = "checklistInstance", source = "checklistInstanceDto")
  ChecklistData checklistDataDtoToChecklistData(ChecklistDataDto dto);


  @Mapping(target = "checklistInstanceDto", source = "checklistInstance")
  @Mapping(target = "workflowInstanceId", source = "workflowInstance.id")
  ChecklistDataDto checklistDataToChecklistDataDto(ChecklistData checklistData);


  @Mapping(target = "checklistInstanceDto", source = "checklistInstance")
  BriefChecklistDataDto checklistDataToBriefChecklistDataDto(ChecklistData checklistData);


  BriefChecklistInstanceDto checklistInstanceToBriefChecklistInstanceDto(
      ChecklistInstance checklistInstance);

  @Mapping(target = "checklistName",        source = "checklistMetaData.name")
  @Mapping(target = "checklistDescription", source = "checklistMetaData.description")
  @Mapping(target = "checklistActive",      source = "checklistMetaData.active")
  BriefChecklistInstanceSummaryModelDTO ChecklistInstanceToBriefChecklistInstanceSummaryModelDto(ChecklistInstance instance);

  List<BriefChecklistInstanceSummaryModelDTO> ChecklistInstanceListToBriefChecklistInstanceSummaryModelListDto(List<ChecklistInstance> instances);


  List<ChecklistDataDto> checklistDataListToChecklistDataDtoList(
      List<ChecklistData> checklistDataList);


  List<BriefChecklistDataDto> checklistDataListToBriefChecklistDataDtoList(
      List<ChecklistData> checklistDataList);

  @Mapping(target = "id", ignore = true)
  BriefChecklistInstanceDto briefChecklistInstanceDtoToBriefChecklistInstanceDtoNoId(BriefChecklistInstanceDto briefChecklistInstanceDto);
  @Mapping(target = "id", ignore = true)
  CustomChecklistDto customChecklistDtoToCustomChecklistDtoNoId(CustomChecklistDto customChecklistDto);
  List<BriefChecklistInstanceDto> briefChecklistInstanceDtoListToBriefChecklistInstanceDtoNoIdList(List<BriefChecklistInstanceDto> briefChecklistInstanceDtoList);

  @Named("copyChecklistData")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "workflowInstance", ignore = true)
  @Mapping(target = "documents", ignore = true)
  ChecklistData copyChecklistData(ChecklistData checklistData);

  @Named("deepCloneChecklistInstance")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "creationTime", expression = "java(new java.util.Date())")
  @Mapping(target = "checklistData", qualifiedByName = "cloneChecklistDataList")
  @Mapping(target = "processChecklistDefinition", ignore = true)
  @Mapping(target = "checklistMetaData", qualifiedByName = "cloneCustomChecklist")
  @Mapping(target = "customChecklist", ignore = true)
  ChecklistInstance deepCloneChecklistInstance(ChecklistInstance instance);

  @Named("cloneChecklistDataList")
  default List<ChecklistData> cloneChecklistDataList(List<ChecklistData> checklistDataList) {
    if (checklistDataList == null) {
      return null;
    }

    return checklistDataList.stream()
        .map(this::cloneChecklistDataWithoutInstance)
        .collect(Collectors.toList());
  }

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "checklistInstance", ignore = true)
  ChecklistData cloneChecklistDataWithoutInstance(ChecklistData checklistData);

  @Named("cloneCustomChecklist")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "checklistInstances", ignore = true)
  @Mapping(target = "checklistInstance", ignore = true)
  CustomChecklist cloneCustomChecklist(CustomChecklist customChecklist);


}
