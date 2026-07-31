package com.africinvest.erp.service.exportExcelCSV.instruments;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InstrumentsCellBuilder implements ICellBuilder<InstrumentInfoDto> {

  public static final String COMPANY = "INSTRUMENT.TABLE.COMPANY";
  public static final String ISSUE_DATE = "INSTRUMENT.TABLE.ISSUE_DATE";
  public static final String INSTRUMENT_NAME = "INSTRUMENT.TABLE.NAME";
  public static final String INSTRUMENT_TYPE = "INSTRUMENT.TABLE.TYPE";
  public static final String INSTRUMENT_CURRENCY = "INSTRUMENT.TABLE.CURRENCY";
  public static final String SHORT_CODE = "INSTRUMENT.TABLE.SHORT_CODE";
  public static final String COMMENTS = "INSTRUMENT.TABLE.COMMENTS";
  public static final String ATTACHMENTS = "INSTRUMENT.TABLE.ATTACHMENTS";
  private final IExportBuilder csvExportBuilder;
  
  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForCompany(entity, exportVisibilityListDto);
    createCellForIssueDate(entity, exportVisibilityListDto);
    createCellForInstrumentName(entity, exportVisibilityListDto);
    createCellForInstrumentType(entity, exportVisibilityListDto);
    createCellForInstrumentCurrency(entity, exportVisibilityListDto);
    createCellForShortCode(entity, exportVisibilityListDto);
    createCellForComments(entity, exportVisibilityListDto);
    createCellForAttachments(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForAttachments(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getDocuments().stream().map(doc->doc.getName()).collect(Collectors.joining(","));
    this.csvExportBuilder.AddCellValue(value, ATTACHMENTS, exportVisibilityListDto);



  }

  private void createCellForComments(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getComment() != null ? entity.getComment() : "";
    this.csvExportBuilder.AddCellValue(value, COMMENTS, exportVisibilityListDto);
    
  }

  private void createCellForShortCode(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getShortCode() != null ? entity.getShortCode() : "";
    this.csvExportBuilder.AddCellValue(value, SHORT_CODE, exportVisibilityListDto);
    
  }

  private void createCellForInstrumentCurrency(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getCurrency() != null && entity.getCurrency().getName()!=null ? entity.getCurrency().getName() : "";
    this.csvExportBuilder.AddCellValue(value,INSTRUMENT_CURRENCY , exportVisibilityListDto);
    
  }

  private void createCellForInstrumentType(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getInstrumentType()!=null  ? String.valueOf(entity.getInstrumentType()) : "";
    this.csvExportBuilder.AddCellValue(value, INSTRUMENT_TYPE, exportVisibilityListDto);
  }

  private void createCellForInstrumentName(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getName() != null ? entity.getName() : "";
    this.csvExportBuilder.AddCellValue(value, INSTRUMENT_NAME, exportVisibilityListDto);
    
    
  }

  private void createCellForIssueDate(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getIssueDate() != null ? entity.getIssueDate().toString() : "";
    this.csvExportBuilder.AddCellValue(value, ISSUE_DATE, exportVisibilityListDto);
  }

  private void createCellForCompany(InstrumentInfoDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getCompany() !=null && entity.getCompany().getName() !=null ? entity.getCompany().getName() : "";
    this.csvExportBuilder.AddCellValue(value, COMPANY, exportVisibilityListDto);
  }
}
