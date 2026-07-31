package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CheckListMapperService;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CheckListMapperService.class, CommonMapperService.class, DocumentMapper.class})

public interface CheckListMapper {


  CheckListItemDto checkListItemToCheckListItemDto(CheckListItem checkListItem);


  CheckListItem checkListItemDtoToCheckListItem(CheckListItemDto dto);


  @Mapping(source = "request.applicant", target = "alterable", qualifiedByName = "getAlterable")
  @Mapping(source = "complianceIssuesDate", target = "complianceIssuesDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(source = "clearanceDate", target = "clearanceDate", qualifiedByName = "convertDateToTimestamp")
  ComplianceCheckListDto complianceCheckListToComplianceCheckListDto(
      ComplianceCheckList complianceCheckList);


  @Mapping(source = "complianceIssuesDate", target = "complianceIssuesDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(source = "clearanceDate", target = "clearanceDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "documents", ignore = true)
  ComplianceCheckList complianceCheckListDtoToComplianceCheckList(
      ComplianceCheckListDto dto);

  /************ Siging Check List ************/

  @Mapping(source = "request.applicant", target = "alterable", qualifiedByName = "getAlterable")
  SigingCheckListDto sigingCheckListToSigingCheckListDto(SigingCheckList sigingCheckList);


  @Mapping(target = "documents", ignore = true)
  SigingCheckList sigingCheckListDtoToSigingCheckList(SigingCheckListDto dto);

  /****** Disbursement Check List *******/

  @Mapping(source = "request.applicant", target = "alterable", qualifiedByName = "getAlterable")
  @Mapping(source = "dropDeadDate", target = "dropDeadDate", qualifiedByName = "convertDateToTimestamp")
  DisbursementCheckListDto disbursementCheckListToDisbursementCheckListDto(
      DisbursementCheckList disbursementCheckList);


  @Mapping(source = "dropDeadDate", target = "dropDeadDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "documents", ignore = true)
  DisbursementCheckList disbursementCheckListDtoToDisbursementCheckList(
      DisbursementCheckListDto dto);


  @Mapping(source = "request.applicant", target = "alterable", qualifiedByName = "getAlterable")
  ExitCheckListDto exitCheckListToExitCheckListDto(ExitCheckList exitCheckList);


  @Mapping(target = "documents", ignore = true)
  ExitCheckList exitCheckListDtoToExitCheckList(ExitCheckListDto dto);


  CheckListDto checkListToCheckListDto(CheckList checkList);


}
