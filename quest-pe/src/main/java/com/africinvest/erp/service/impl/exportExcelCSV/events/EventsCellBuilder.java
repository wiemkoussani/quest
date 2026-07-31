package com.africinvest.erp.service.impl.exportExcelCSV.events;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventsCellBuilder implements ICellBuilder<EventDto> {

  public static final String type = "EVENT.TABLE.EVENT_TYPE";
  public static final String subject = "EVENT.TABLE.SUBJECT";
  public static final String startDate = "EVENT.TABLE.START_DATE";
  public static final String endDate = "EVENT.TABLE.END_DATE";
  public static final String location = "EVENT.TABLE.LOCATION";
  public static final String internalParticipants = "EVENT.TABLE.INTERNAL_PARTICIPANTS";
  public static final String targetInvestors = "EVENT.TABLE.TARGET_INVESTORS";
  public static final String fundName = "EVENT.TABLE.FUND_NAME";

  private final IExportBuilder csvExportBuilder;
  
  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForType(entity, exportVisibilityListDto);
    createCellForSubject(entity, exportVisibilityListDto);
    createCellForStartDate(entity, exportVisibilityListDto);
    createCellForEndDate(entity, exportVisibilityListDto);
    createCellForLocation(entity, exportVisibilityListDto);
    createCellForInternalParticipants(entity, exportVisibilityListDto);
    createCellForTargetInvestors(entity, exportVisibilityListDto);
    createCellForFundName(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForType(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getEventType() != null ? entity.getEventType().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, type, exportVisibilityListDto);
  }

  private void createCellForSubject(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getEventName() != null ? entity.getEventName() : "";
    this.csvExportBuilder.AddCellValue(value, subject, exportVisibilityListDto);
  }

  private void createCellForStartDate(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getStartDate() != null ? entity.getStartDate().toString() : "";
    this.csvExportBuilder.AddCellValue(value, startDate, exportVisibilityListDto);
  }

  private void createCellForEndDate(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getEndDate() != null ? entity.getEndDate().toString() : "";
    this.csvExportBuilder.AddCellValue(value, endDate, exportVisibilityListDto);
  }

  private void createCellForLocation(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getEventLocations() != null && !entity.getEventLocations().isEmpty()
            ? entity.getEventLocations().get(0).getName()
            : "";
    this.csvExportBuilder.AddCellValue(value, location, exportVisibilityListDto);
  }

  private void createCellForInternalParticipants(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getUsers() != null
            ? entity.getUsers().stream()
                .map(AIUserDto::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("")
            : "";
    this.csvExportBuilder.AddCellValue(value, internalParticipants, exportVisibilityListDto);
  }

  private void createCellForTargetInvestors(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getTargetInvestors() != null
            ? entity.getTargetInvestors().stream()
                .map(AfricinvestEntityDto::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("")
            : "";
    this.csvExportBuilder.AddCellValue(value, targetInvestors, exportVisibilityListDto);
  }

  private void createCellForFundName(
      EventDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFunds() != null
            ? entity.getFunds().stream()
                .map(FundNameDto::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("")
            : "";
    this.csvExportBuilder.AddCellValue(value, fundName, exportVisibilityListDto);
  }
}
