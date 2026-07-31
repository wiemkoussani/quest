package com.africinvest.erp.service.impl.exportExcelCSV.committee;

import com.africinvest.erp.dto.committee.CommitteeMeetingGridDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommitteeCellBuilder implements ICellBuilder<CommitteeMeetingGridDto> {
  public static final String TYPE = "COMMITTEE.TABLE.TYPE";
  public static final String FUND = "COMMITTEE.TABLE.FUND";
  public static final String DEAL = "COMMITTEE.TABLE.DEAL";
  public static final String DATE = "COMMITTEE.TABLE.DATE";
  public static final String LOCATION = "COMMITTEE.TABLE.LOCATION";
  private final IExportBuilder csvExportBuilder;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Override
  public List<String> createCellsValue(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForType(entity, exportVisibilityListDto);
    createCellForFund(entity, exportVisibilityListDto);
    createCellForDeal(entity, exportVisibilityListDto);
    createCellForDate(entity, exportVisibilityListDto);
    createCellForLocation(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForLocation(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getCommitteeLocation() != null ? entity.getCommitteeLocation().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, LOCATION, exportVisibilityListDto);
  }

  private void createCellForDate(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getDate() != null ? entity.getDate().toString() : "";
    this.csvExportBuilder.AddCellValue(value, DATE, exportVisibilityListDto);
  }

  private void createCellForDeal(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getDeals().stream().map(DealNameDto::getDealName).collect(Collectors.joining(","));
    this.csvExportBuilder.AddCellValue(value, DEAL, exportVisibilityListDto);
  }

  private void createCellForFund(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFund() != null ? entity.getFund().getName() : "";
    this.csvExportBuilder.AddCellValue(value, FUND, exportVisibilityListDto);
  }

  private void createCellForType(
      CommitteeMeetingGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getCommitteeType() != null ? entity.getCommitteeType().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, TYPE, exportVisibilityListDto);
  }
}
