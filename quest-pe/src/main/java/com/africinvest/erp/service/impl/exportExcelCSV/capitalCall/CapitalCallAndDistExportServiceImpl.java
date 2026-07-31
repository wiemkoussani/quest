package com.africinvest.erp.service.impl.exportExcelCSV.capitalCall;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.capitalCall.CapitalCallExportDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.specification.CapitalCallSpecification;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.capitalCall.ICapitalCallAndDistExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CapitalCallAndDistExportServiceImpl implements ICapitalCallAndDistExportService {

  public static final int HEADER_WIDTH = 5000;
  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CAPITALCALL;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.MAX_ROWS);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CapitalCallAndDistRepository capitalCallAndDistRepository;
  private final DocumentRepository documentRepository;
  private final IDataValidationService dataValidationService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<CapitalCallAndDist> cellBuilder;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IExportParametersService exportParametersService;
  private final GenericExportService genericExportService;



  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("fund.name", "fund.shortName", "investor.shortName", "typeCashflow.code",
          "description"));

  public DocumentDto constructCapitalCallAndDistRecords(
      List<CapitalCallAndDist> capitalCallAndDists)
      throws IOException {
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));
        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';').withHeader(" "));) {
      csvPrinter.printRecord("Fund", "Date", "Investor Name", "Type Cashflow", "Amount",
          "Description");
      for (CapitalCallAndDist capitalCallAndDist : capitalCallAndDists) {
        String investorName = capitalCallAndDist.getInvestor().getSummary().getName();
        DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        String capitalCallDate = dateFormat.format(capitalCallAndDist.getDate());
        csvPrinter.printRecord(
            capitalCallAndDist.getFund() == null ? ""
                : ExportUtils.csvInjectionProtection(capitalCallAndDist.getFund().getName()),
            capitalCallDate == null ? "" : ExportUtils.csvInjectionProtection(capitalCallDate),
            capitalCallAndDist.getInvestor() == null ? ""
                : ExportUtils.csvInjectionProtection(
                    investorName),
            capitalCallAndDist.getTypeCashflow() == null ? ""
                : ExportUtils.csvInjectionProtection(
                    capitalCallAndDist.getTypeCashflow().getCode()),
            Double.valueOf(capitalCallAndDist.getAmount()) == null ? ""
                : df.format(capitalCallAndDist.getAmount()),
            capitalCallAndDist.getDescription() == null ? ""
                : ExportUtils.csvInjectionProtection(
                    Jsoup.parse(capitalCallAndDist.getDescription()).text()));
      }
      csvPrinter.flush();
      Document document = new Document("exportContacts.csv", uniqueName + ".csv", filePath);
      return documentMapper.documentToDocumentDto(
          documentRepository.save(document));
    }
  }


  @Override
  public DocumentDto exportAllCapitalCallAndDists(HttpServletRequest request,
      HttpServletResponse response)
      throws DocumentNotFoundException {
    List<CapitalCallAndDist> capitalCallAndDists = capitalCallAndDistRepository.findAllByOrderByDateDesc();
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructCapitalCallAndDistRecords(capitalCallAndDists);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportFiltredCapitalCallAndDists(HttpServletRequest request,
      HttpServletResponse response,
      CapitalCallAndDistFilter capitalCallAndDistFilter, String searchTerm)
      throws DocumentNotFoundException {
    List<Long> investors = new ArrayList<Long>();
    List<Long> funds = new ArrayList<Long>();
    List<Long> typesCashflow = new ArrayList<Long>();
    DocumentDto documentDto = new DocumentDto();

    for (InvestorDto dto : capitalCallAndDistFilter.getInvestors()) {
      investors.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : capitalCallAndDistFilter.getFunds()) {
      funds.add(dto.getId());
    }

    for (InvestorCashflowTypeDto typeCashflow : capitalCallAndDistFilter.getTypeCashflow()) {
      typesCashflow.add(typeCashflow.getId());
    }
    ResultListWrapper<CapitalCallAndDist> capitalCallAndDists = capitalCallAndDistRepository
        .findCapitalCallAndDistCustom(capitalCallAndDistFilter, investors, funds, typesCashflow,
            searchTerm,
            null, false);

    try {
      documentDto = constructCapitalCallAndDistRecords(
          (List<CapitalCallAndDist>) capitalCallAndDists.getResults());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  public DocumentDto exportEnhancedCapitalCallAndDists(
      HttpServletRequest request,
      HttpServletResponse response,
      CapitalCallExportDto capitalCallExportDto,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<CapitalCallAndDist> specification =
        Specification.where(
            new EntitySpecification<>(
                getCapitalCallSpecification(capitalCallExportDto.getFilterDto()),
                specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getCapitalCallSpecification());
    List<CapitalCallAndDist> capitalCallAndDists =
        capitalCallAndDistRepository.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
      documentDto = genericExportService.createAndSaveExportDocument(
              capitalCallExportDto, capitalCallAndDists, this.cellBuilder, "exportContacts.xlsx");

      return documentDto;
  }

  private CapitalCallSpecification getCapitalCallSpecification(CapitalCallAndDistFilter filter) {
    List<Long> investors = new ArrayList<Long>();
    List<Long> funds = new ArrayList<Long>();
    List<Long> typesCashflow = new ArrayList<Long>();

    for (InvestorDto dto : filter.getInvestors()) {
      investors.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : filter.getFunds()) {
      funds.add(dto.getId());
    }

    for (InvestorCashflowTypeDto typeCashflow : filter.getTypeCashflow()) {
      typesCashflow.add(typeCashflow.getId());
    }

    return new CapitalCallSpecification(filter, investors, funds, typesCashflow);
  }

  @Override
  public DocumentDto exportCapitalCallAndDistTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createCapitalCallAndDistParamSheet(workbook);
    this.createCapitalCallAndDistSheet(workbook);
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createCapitalCallAndDistParamSheet(Workbook workbook) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createCapitalCallAndDistSheet(Workbook workbook) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> templateHeaders = TemplateExportHeaderUtils.getCapitalCallsHeaders();
    templateGenerationService.createTemplateHeader(sheet, 0, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), HEADER_WIDTH);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    for (int i = 1; i < MAX_ROWS; i++) {
      templateGenerationService.formatRow(sheet, i, importTypeEnum, client, dvHelper,
          templateHeaders,
          unlockedCell, dateCellStyle);
    }
  }
}
