package com.africinvest.erp.service.impl.exportExcelCSV.receivable;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.constants.RegexConstants;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReceivableCellBuilder implements ICellBuilder<ReceivableDto> {

  public static final String PAYER = "RECEIVABLE.TABLE.PAYER";
  public static final String BENEFICIARY = "RECEIVABLE.TABLE.BENEFICIARY";
  public static final String TYPE = "RECEIVABLE.TABLE.TYPE";
  public static final String CURRENCY = "RECEIVABLE.TABLE.CURRENCY";
  public static final String AMOUNT = "RECEIVABLE.TABLE.AMOUNT";
  public static final String VALIDATED = "RECEIVABLE.TABLE.VALIDATED";
  public static final String PAID = "RECEIVABLE.TABLE.PAID";
  public static final String DATE_PAYMENT = "RECEIVABLE.TABLE.DATE_PAYMENT";
  public static final String DATE_INVOICE = "RECEIVABLE.TABLE.DATE_INVOICE";
  public static final String DESCRIPTION = "RECEIVABLE.TABLE.DESCRIPTION";
  public static final String NATURE = "RECEIVABLE.TABLE.NATURE";


  private final IExportBuilder csvExportBuilder;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }


  @Override
  public List<String> createCellsValue(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {

    createCellForPayer(entity, exportVisibilityDtoList);
    createCellForBeneficiary(entity, exportVisibilityDtoList);
    createCellForType(entity, exportVisibilityDtoList);
    createCellForCurrency(entity, exportVisibilityDtoList);
    createCellForAmount(entity, exportVisibilityDtoList);
    createCellForValidated(entity, exportVisibilityDtoList);
    createCellForPaid(entity, exportVisibilityDtoList);
    createCellForDatePayment(entity, exportVisibilityDtoList);
    createCellForDateInvoice(entity, exportVisibilityDtoList);
    createCellForDescription(entity, exportVisibilityDtoList);
    createCellForNature(entity, exportVisibilityDtoList);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityDtoList);
  }

  private void createCellForNature(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = String.valueOf(entity.isPayable());
    this.csvExportBuilder.AddCellValue(value, NATURE, exportVisibilityDtoList);
  }

  private void createCellForDescription(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {

    String value = "";
    if (entity.getDescription() != null) {
      org.jsoup.nodes.Document doc = Jsoup.parse(entity.getDescription());
      value = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    }

    this.csvExportBuilder.AddCellValue(value, DESCRIPTION, exportVisibilityDtoList);
  }

  private void createCellForDateInvoice(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value =
        entity.getInvoiceDate() != null ? new Date(entity.getInvoiceDate()).toString() : "";
    this.csvExportBuilder.AddCellValue(value, DATE_INVOICE, exportVisibilityDtoList);
  }

  private void createCellForDatePayment(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value =
        entity.getPaymentDate() != null ? new Date(entity.getPaymentDate()).toString() : "";
    this.csvExportBuilder.AddCellValue(value, DATE_PAYMENT, exportVisibilityDtoList);
  }

  private void createCellForPaid(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getPaid() != null ? entity.getPaid().toString() : "";
    this.csvExportBuilder.AddCellValue(value, PAID, exportVisibilityDtoList);
  }

  private void createCellForValidated(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getValidated() != null ? entity.getValidated().toString() : "";
    this.csvExportBuilder.AddCellValue(value, VALIDATED, exportVisibilityDtoList);
  }

  private void createCellForAmount(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getAmount() != null ? entity.getAmount().toString() : "";
    this.csvExportBuilder.AddCellValue(value, AMOUNT, exportVisibilityDtoList);
  }

  private void createCellForCurrency(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getCurrency() != null ? entity.getCurrency().getName() : "";
    this.csvExportBuilder.AddCellValue(value, CURRENCY, exportVisibilityDtoList);
  }

  private void createCellForType(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getType() != null ? entity.getType().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, TYPE, exportVisibilityDtoList);
  }

  private void createCellForBeneficiary(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = entity.getBeneficiary() != null ? entity.getBeneficiary().getShortName() : "";
    this.csvExportBuilder.AddCellValue(value, BENEFICIARY, exportVisibilityDtoList);
  }

  private void createCellForPayer(
      ReceivableDto entity, List<ExportVisibilityDto> exportVisibilityDtoList) {

    String value = entity.getPayer() != null ? entity.getPayer().getName() : "";
    this.csvExportBuilder.AddCellValue(value, PAYER, exportVisibilityDtoList);
  }
}
