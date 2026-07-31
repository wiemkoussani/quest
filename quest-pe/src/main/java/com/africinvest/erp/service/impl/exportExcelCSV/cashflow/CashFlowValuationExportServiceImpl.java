package com.africinvest.erp.service.impl.exportExcelCSV.cashflow;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.cashflow.CashflowExportDto;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.Cashflow.CashflowFieldsService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.cashflow.ICashFlowValuationExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.Fund.IFundCashflowSpecificationProvider;
import com.africinvest.erp.service.impl.accessRights.AccessRightsSpecificationService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.*;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CashFlowValuationExportServiceImpl implements ICashFlowValuationExportService {

  public static final int HEADER_COLUMN_WIDTH = 5000;
  private static final ImportTypeEnum importTypeEnumCashflow = ImportTypeEnum.FUNDCASHFLOW;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnumCashflow,
      ImportInfoEnum.MAX_ROWS);
  private static final ImportTypeEnum importTypeEnumValuation = ImportTypeEnum.VALUATION;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final FundCashflowRepository fundCashflowRepo;
  private final DocumentRepository documentRepository;
  private final IExportParametersService exportParametersService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final CashflowFieldsRepository cashflowFieldsRepository;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<FundCashflow> cellBuilder;
  private final AccessRightsSpecificationService accessRightsSpecificationService;
  private final IFundCashflowSpecificationProvider fundCashflowSpecificationProvider;
  private final CashflowFieldsService cashflowFieldsService;
  private final GenericExportService genericExportService;


  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("company.name", "fund.shortName", "transactionNature.code",
          "transactionNature.description"));


  @Transactional
  public DocumentDto constructCashFlowRecords(List<FundCashflow> fundCashFlows) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);
    // DecimalFormat df = new DecimalFormat(",###");
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);

    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Company", "Fund", "Date", "Transaction Nature", "Amount in Lcy",
          "Amount in Fcy",
          "Exchange Rate", "Description");
      for (FundCashflow fundCashFlow : fundCashFlows) {
        String date = null;
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        if (fundCashFlow.getDate() != null) {
          date = format.format(fundCashFlow.getDate());
        }
        String description = "";
        if (fundCashFlow.getTransactionNature() != null
            && fundCashFlow.getTransactionNature().getDescription() != null) {
          org.jsoup.nodes.Document doc = Jsoup.parse(
              fundCashFlow.getTransactionNature().getDescription());
          description = doc.text().replaceAll(RegexConstants.NEWLINE, "");

        }
        csvPrinter
            .printRecord(
                fundCashFlow.getCompany() == null ? ""
                    : ExportUtils.csvInjectionProtection(fundCashFlow.getCompany().getShortName()),
                fundCashFlow.getFund() == null ? ""
                    : ExportUtils.csvInjectionProtection(fundCashFlow.getFund().getShortName()),
                date,
                (fundCashFlow.getTransactionNature() == null
                    || fundCashFlow.getTransactionNature().getType() == null)
                    ? ""
                    : ExportUtils.csvInjectionProtection(
                        fundCashFlow.getTransactionNature().getCode()),
                df.format(fundCashFlow.getAmountInLcy()), df.format(fundCashFlow.getAmountInFcy()),
                df.format(fundCashFlow.getExchangeRate()), description);
      }
      csvPrinter.flush();
      Document document = new Document("exportCashflows.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(document));
      return documentDto;
    }
  }


  @Override
  public DocumentDto exportCashFlows(HttpServletRequest request, HttpServletResponse response,
      FundCashflowFilterDto filter, SpecificationConfig specificationConfig) {
    Specification<FundCashflow> specification =
        Specification.where(
            new EntitySpecification<>(
                fundCashflowSpecificationProvider.getCashflowSpecification(filter, specificationConfig), specificationConfig));
    List<FundCashflow> fundCashFlowList = fundCashflowRepo.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructCashFlowRecords(fundCashFlowList);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  public DocumentDto exportEnhanced(
      HttpServletRequest request,
      HttpServletResponse response,
      CashflowExportDto cashflowExportDto,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<FundCashflow> specification =
        Specification.where(
            new EntitySpecification<>(
                fundCashflowSpecificationProvider.getCashflowSpecification(cashflowExportDto.getFilterDto(), specificationConfig),
                specificationConfig));
    if (cashflowExportDto.getFilterDto().getValuationOnly()) {
      specification = specification.and(accessRightsSpecificationService.getPortfolioValuationSpecification());
    } else {
      specification = specification.and(accessRightsSpecificationService.getCashflowSpecification());
    }
    List<FundCashflow> fundCashFlowList = fundCashflowRepo.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
      documentDto = genericExportService.createAndSaveExportDocument(
              cashflowExportDto, fundCashFlowList, this.cellBuilder, "exportCashflows.xlsx");

      return documentDto;
  }

  @Override
  public DocumentDto exportFundCashFlowTemplate() {
    return this.getFundCashFlowOrValuationTemplate(importTypeEnumCashflow);
  }

  @Override
  public DocumentDto exportFundValuationTemplate() {
    return this.getFundCashFlowOrValuationTemplate(importTypeEnumValuation);
  }

  public DocumentDto getFundCashFlowOrValuationTemplate(ImportTypeEnum importTypeEnum) {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    Workbook workbook = templateGenerationService.createWorkbook(type);
    Timing timing = new Timing();
    timing.init();
    this.createFundCashFlowOrValuationParamSheet(workbook, importTypeEnum);
    timing.getTime();
    this.createFundCashFlowOrValuationSheet(workbook, importTypeEnum);
    timing.getTime();

    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createFundCashFlowOrValuationParamSheet(Workbook workbook, ImportTypeEnum importTypeEnum) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook,
        importTypeEnum == importTypeEnumCashflow ? "FundCashFlows" : "Valuations");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createFundCashFlowOrValuationSheet(Workbook workbook, ImportTypeEnum importTypeEnum) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<CashflowFields> cashFlowFields = cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
    HashMap<String, CashflowFields> cashflowFieldsMap = new HashMap<>();
    cashFlowFields.forEach(cashflowField -> cashflowFieldsMap.put(cashflowField.getLabelKey(), cashflowField));
    List<TemplateHeader> templateHeaders = TemplateExportHeaderUtils.getCashFlowsHeaders(
        cashFlowFields);
    List<String> headers = TemplateExportHeaderUtils.getHeaders(templateHeaders);
    templateGenerationService.createTemplateHeader(sheet, 0, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), HEADER_COLUMN_WIDTH);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    SheetConditionalFormatting sheetCF = sheet.getSheetConditionalFormatting();

    for (CashflowFields cashFlowField : cashFlowFields) {
      if (cashFlowField.isActive() && !cashFlowField.isPrincipalField() && !CashflowFieldTypeEnum.FILE.equals(cashFlowField.getFieldType())) {
        List<String> transNaturesList = getNotDisplayedTransNaturesList(cashFlowField);
        String fieldName = cashFlowField.getLabel();
        if (CashflowFieldTypeEnum.MULTICURRENCY.equals(cashFlowField.getFieldType())) {

          templateGenerationService.setConditionalFormatting(sheetCF, headers, transNaturesList,
                  fieldName + " (ICY)", "Transaction Nature", MAX_ROWS);
          templateGenerationService.setConditionalFormatting(sheetCF, headers, transNaturesList,
                  fieldName + " (CCY)", "Transaction Nature", MAX_ROWS);
          templateGenerationService.setConditionalFormatting(sheetCF, headers, transNaturesList,
                  fieldName + " (FCY)", "Transaction Nature", MAX_ROWS);
        } else {
          templateGenerationService.setConditionalFormatting(sheetCF, headers, transNaturesList,
                  fieldName, "Transaction Nature", MAX_ROWS);
        }
      }
    }
    templateGenerationService.formatAllRows(sheet, 1,MAX_ROWS-1, importTypeEnum, client, dvHelper,
            templateHeaders,
            unlockedCell, dateCellStyle);
    for (int i = 1; i < MAX_ROWS; i++) {

      for (CashflowFields cashFlowField : cashFlowFields) {
        if (cashFlowField.isActive()&& !cashFlowField.isPrincipalField() && !CashflowFieldTypeEnum.FILE.equals(cashFlowField.getFieldType())) {

          if (cashFlowField.getFormula() != null && !cashFlowField.getFormula().isEmpty()) {
            if (CashflowFieldTypeEnum.NUMBER.equals(cashFlowField.getFieldType())) {
              String formulaExpression = getFormulaExpression(cashFlowField.getFormula(), i, cashflowFieldsMap, headers);
              setFormulaCell(sheet, headers, cashFlowField.getLabel(), i, formulaExpression);
            } else if (CashflowFieldTypeEnum.MULTICURRENCY.equals(cashFlowField.getFieldType())) {
              String formulaExpression = getFormulaExpression(cashFlowField.getFormula(), i, cashflowFieldsMap, headers);
              setFormulaCell(sheet, headers, cashFlowField.getLabel() + " (ICY)", i, formulaExpression);
            }
          }
        }

      }
    }

  }

  public String getFormulaExpression(
      String template,
      int rowIndex,
      Map<String, CashflowFields> cashflowFieldsMap,
      List<String> headers
  ) {

    if (template == null) {
      return "";
    }

    List<String> keys = cashflowFieldsService.extractKeysFromFormula(template);
    keys.sort((s1, s2) -> Integer.compare(s2.length(), s1.length()));

    String result = template;

    for (String key : keys) {

      if (cashflowFieldsMap.containsKey(key)) {

        String label = cashflowFieldsMap.get(key).getLabel();
        if (CashflowFieldTypeEnum.MULTICURRENCY.equals(cashflowFieldsMap.get(key).getFieldType())) {
          label += " (ICY)";
        }
        int cellIndex = headers.indexOf(label);

        if (cellIndex != -1) {

          String cellRef =
              CellReference.convertNumToColString(cellIndex)
                  + (rowIndex + 1);
          result = result.replace(key, cellRef);
        }
      }
    }

    return result;
  }

  public void setFormulaCell(
      Sheet sheet,
      List<String> headers,
      String targetHeader,
      int rowNumber,
      String formulaExpression
  ) {

    int colIndex = headers.indexOf(targetHeader);
    Row row = sheet.getRow(rowNumber);
    Cell cell = row.createCell(colIndex);

    String safeFormula = makeFormulaSafe(formulaExpression);
    cell.setCellFormula(safeFormula);
  }

  private List<String> extractCellRefs(String formula) {
    List<String> refs = new ArrayList<>();

    Pattern pattern = Pattern.compile("([A-Z]+\\d+)");
    Matcher matcher = pattern.matcher(formula);

    while (matcher.find()) {
      refs.add(matcher.group(1));
    }

    return refs.stream().distinct().toList();
  }

  private String buildEmptyCheck(List<String> refs) {
    return refs.stream()
        .map(ref -> ref + "=\"\"")
        .collect(Collectors.joining(","));
  }

  private String makeFormulaSafe(String formula) {

    if (formula == null || formula.isEmpty()) {
      return formula;
    }

    List<String> refs = extractCellRefs(formula);

    if (refs.isEmpty()) {
      return formula;
    }

    String condition = buildEmptyCheck(refs);

    return "IF(OR(" + condition + "),\"\",(" + formula + "))";
  }

  public List<String> getNotDisplayedTransNaturesList(CashflowFields cashFlowField) {
    List<String> res = new ArrayList<>();
    cashFlowField.getTransactionNatureParameters().forEach(c -> {
      if (!c.isDisplayed()) {
        res.add(c.getTransactionNature().getCode());
      }
    });
    return res;
  }
}
