package com.africinvest.erp.service.impl.exportExcelCSV.fees;

import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeesHistoryCellBuilder implements ICellBuilder<FeesHistory> {

  // KEYS
  public static final String INVOICED = "FEES_HISTORY.TABLE.INVOICED";
  public static final String DATE = "FEES_HISTORY.TABLE.DATE";
  public static final String DESCRIPTION = "FEES_HISTORY.TABLE.DESCRIPTION";
  //  public static final String INVOICE_UPLOAD_BY = "FEES_HISTORY.TABLE.INVOICE_UPLOAD_BY";
  public static final String PAID_LCY = "FEES_HISTORY.TABLE.PAID_LCY";
  public static final String PAID_FCY = "FEES_HISTORY.TABLE.PAID_FCY";


  private final IExportBuilder csvExportBuilder;

  // Formatters
  DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
  SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);


  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      FeesHistory entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    createCellForInvoicedLcy(entity, exportVisibilityListDto);
    createCellForPaidLcy(entity, exportVisibilityListDto);
    createCellForPaidFcy(entity, exportVisibilityListDto);
    createCellForDescription(entity, exportVisibilityListDto);
    createCellForDate(entity, exportVisibilityListDto);

    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

//  private void createCellForInvoiceUploadedby(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
//    String fullName = "";
//    if (feesHistory.getInvoiceUploadedby() != null) {
//      fullName = feesHistory.getInvoiceUploadedby().getFullName();
//    }
//    this.csvExportBuilder.AddCellValue(fullName, INVOICE_UPLOAD_BY, exportVisibilityListDto);
//  }

  private void createCellForDate(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
    String date = format.format(feesHistory.getDate());
    this.csvExportBuilder.AddCellValue(date, DATE, exportVisibilityListDto);
  }

  private void createCellForDescription(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
    String description = "";
    if (feesHistory.getDescription() != null) {
      org.jsoup.nodes.Document doc = Jsoup.parse(feesHistory.getDescription());
      description = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    }
    this.csvExportBuilder.AddCellValue(description, DESCRIPTION, exportVisibilityListDto);
  }

  private void createCellForPaidFcy(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = df.format(feesHistory.getPaidInFcy());
    this.csvExportBuilder.AddCellValue(value, PAID_FCY, exportVisibilityListDto);
  }

  private void createCellForPaidLcy(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = df.format(feesHistory.getPaidInLcy());
    this.csvExportBuilder.AddCellValue(value, PAID_LCY, exportVisibilityListDto);
  }

  private void createCellForInvoicedLcy(FeesHistory feesHistory, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = df.format(feesHistory.getInvoicedInLcy());
    this.csvExportBuilder.AddCellValue(value, INVOICED, exportVisibilityListDto);
  }
}
