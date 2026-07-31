package com.africinvest.erp.service.impl.exportExcelCSV.deal;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.deal.DealExportDto;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.dto.document.DisbursementSheetAttachement;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportDealSections;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.deal.DealParamsHeaders;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.deal.IDealExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.erp.service.impl.importExcel.DealImportParameters;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.*;
import java.util.stream.Stream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealExportServiceImpl implements IDealExportService {

  public static final int HEADER_COLUMN_WIDTH = 7500;
  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.DEAL;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IExportParametersService exportParametersService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final DocumentRepository documentRepository;
  private final IWorkflowService workflowService;
  private final DealImportParameters dealImportParams;
  private final SessionBean sessionBean;
  private final DocumentMapper documentMapper;
  private final IPortfolioService portfolioService;
  private final DealRepository dealRepository;
  private final AIUserRepository userRepository;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final SpecificationUtilsService specificationUtilsService;
  private final IQuestConfigService questConfigService;
  private final GenericExportService genericExportService;

  private final ICellBuilder<Deal> cellBuilder;

  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("firstInvestment.investmentEntity.shortName",
          "company.name", "company.shortName", "currency.name", "subStatus.value", "hotDeal.value",
          "company.office.officeName", "process.currentStatus.name", "company.sectors.genericName",
          "company.country.genericName"));



  @Override
  @Transactional
  public DocumentDto exportAllDeals(HttpServletRequest request, HttpServletResponse response,
      Principal principal)
      throws DocumentNotFoundException {
    List<Status> allPipelineStatus = workflowService.getAllPipelineStatus();
    List<Deal> deals = dealRepository.findByOrderByCreationDateDesc(allPipelineStatus,
        userRepository.findByLogin(principal.getName()));
    DocumentDto documentDto = new DocumentDto();
      documentDto =  genericExportService.createAndSaveExportDocument(
              new DealExportDto(null,List.of()), deals, this.cellBuilder, "exportDeals.xlsx");
      return documentDto;
  }

  @Override
  public DocumentDto exportDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      DealExportDto dealExportDto,
      SpecificationConfig specificationConfig,
      String displayedFollowOn) {
    DocumentDto documentDto = new DocumentDto();
    specificationConfig.setSearchFields(searchFields);
    Specification<Deal> specification = Specification
        .where(new EntitySpecification<>(getDealSpecification(dealExportDto.getFilterDto(), displayedFollowOn),
            specificationConfig)).and(accessRightsSpecificationService.getDealSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<Deal> deals = dealRepository.findAll(specification);
      documentDto =  genericExportService.createAndSaveExportDocument(
              dealExportDto, deals, this.cellBuilder, "exportDeals.xlsx");
      return documentDto;
  }

  private DealSpecification getDealSpecification(DealFilterDto filter, String displayedFollowOn) {
    AIUser currentUser = sessionBean.getUser();

    List<Long> locationFilter = specificationUtilsService.getSectorFilter(filter.getLocations());

    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(filter.getSector());

    return new DealSpecification(currentUser, "all", filter.getFunds(), sectorFilter,
        locationFilter,
        filter.getStatus(), filter.getOfficeInCharge(), filter.getDealTemperature(),
        filter.getAfricinvestSector(), workflowService, displayedFollowOn);
  }

  @Override
  public DocumentDto exportDealTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createDealParamSheet(workbook);
    this.createDealSheet(workbook);
    String templateName = (String) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.TEMPLATE_NAME);
    return templateGenerationService.exportTemplate(templateName, type, workbook);
  }

  @Override
  public DocumentDto getDealDisbursementSheet(Long dealId, DisbursementSheetAttachement attachement) throws DealNotFoundException {
    return portfolioService.getDealDisbursementSheet(dealId, attachement);
  }

  private void createDealParamSheet(Workbook workbook) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createDealSheet(Workbook workbook) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
        ImportInfoEnum.TEMPLATE_HEADERS_ROW);
    List<TemplateHeader> templateHeaders = this.getDealTemplateHeaders();
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    this.createDealHeader(sheet, workbook);
    templateGenerationService.createTemplateHeader(sheet, headerRow, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), HEADER_COLUMN_WIDTH);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    for (int i = headerRow + 1; i < MAX_ROWS + headerRow + 1; i++) {
      templateGenerationService.formatRow(sheet, i, importTypeEnum, client, dvHelper,
          templateHeaders,
          unlockedCell, dateCellStyle);
    }
  }

  private void createDealHeader(Sheet sheet, Workbook workbook) {
    DealParamsHeaders params = dealImportParams.getParamsHeaders();
    int infoSize = this.getDealSectionHeaders(ImportDealSections.INFO, params).size();
    int overviewSize = this.getDealSectionHeaders(ImportDealSections.OVERVIEW, params).size();
    int mainInfoSize = this.getDealSectionHeaders(ImportDealSections.MAIN_INFO, params).size();
    int keyFiguresSize = this.getDealSectionHeaders(ImportDealSections.KEY_FIGURES, params).size();
    int cashInOutSize = this.getDealSectionHeaders(ImportDealSections.CASH_IN_OUT, params).size();
    int valuationSize = this.getDealSectionHeaders(ImportDealSections.VALUATION, params).size();
    int otherSize = this.getDealSectionHeaders(ImportDealSections.OTHER_INFO, params).size();
    int mainTermSize = this.getDealSectionHeaders(ImportDealSections.MAIN_TERMS, params).size();
    int financialSize = this.getDealSectionHeaders(ImportDealSections.FINANCIAL_STRUCTURE, params).size();
    Row row = sheet.createRow(0);
    CellStyle style = templateGenerationService.createMergedGrayStyleWithBorder(workbook);
    int firstColNum = 0;
    int lastColNum = infoSize - 1;
    createDealMergedHeaderCell(sheet, row, style, "Info", firstColNum, lastColNum);
    firstColNum += infoSize;
    lastColNum += overviewSize;
    createDealMergedHeaderCell(sheet, row, style, "Overview", firstColNum, lastColNum);
    firstColNum += overviewSize;
    lastColNum += mainInfoSize;
    createDealMergedHeaderCell(sheet, row, style, "Main Info", firstColNum, lastColNum);
    firstColNum += mainInfoSize;
    lastColNum += keyFiguresSize;
    createDealMergedHeaderCell(sheet, row, style, "Key Figures", firstColNum, lastColNum);
    firstColNum += keyFiguresSize;
    lastColNum += cashInOutSize;
    createDealMergedHeaderCell(sheet, row, style, "Cash-in/Cash-out", firstColNum, lastColNum);
    firstColNum += cashInOutSize;
    lastColNum += valuationSize;
    createDealMergedHeaderCell(sheet, row, style,
        questConfigService.isApplicableValue(CalculationKey.COMPANY_DEAL_HEADERS_MODE, CalculationMode.MCP) ? "Multiples at entry"
            : "Valuation at entry", firstColNum,
        lastColNum);
    firstColNum += valuationSize;
    lastColNum += otherSize;
    createDealMergedHeaderCell(sheet, row, style, "Other deal info", firstColNum, lastColNum);
    firstColNum += otherSize;
    lastColNum += mainTermSize;
    createDealMergedHeaderCell(sheet, row, style, "Main terms", firstColNum, lastColNum);
    firstColNum += mainTermSize;
    lastColNum += financialSize;
    createDealMergedHeaderCell(sheet, row, style, "Deal Financial structure", firstColNum,
        lastColNum);
  }

  private void createDealMergedHeaderCell(Sheet sheet, Row row, CellStyle style, String title,
      int firstColNum, int lastColNum) {
    if (lastColNum - firstColNum >= 1) {
      CellRangeAddress cellRangeAddress = new CellRangeAddress(0, 0, firstColNum, lastColNum);
      sheet.addMergedRegion(cellRangeAddress);
      RegionUtil.setBorderTop(BorderStyle.THIN, cellRangeAddress, sheet);
      RegionUtil.setBorderBottom(BorderStyle.THIN, cellRangeAddress, sheet);
      RegionUtil.setBorderLeft(BorderStyle.THIN, cellRangeAddress, sheet);
      RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress, sheet);
    }
    Cell cell = row.createCell(firstColNum);
    cell.setCellValue(title);
    cell.setCellStyle(style);
  }

  public List<TemplateHeader> getDealTemplateHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    DealParamsHeaders params = dealImportParams.getParamsHeaders();
    Stream.of(
        this.getDealSectionHeaders(ImportDealSections.INFO, params),
        this.getDealSectionHeaders(ImportDealSections.OVERVIEW, params),
        this.getDealSectionHeaders(ImportDealSections.MAIN_INFO, params),
        this.getDealSectionHeaders(ImportDealSections.KEY_FIGURES, params),
        this.getDealSectionHeaders(ImportDealSections.CASH_IN_OUT, params),
        this.getDealSectionHeaders(ImportDealSections.VALUATION, params),
        this.getDealSectionHeaders(ImportDealSections.OTHER_INFO, params),
        this.getDealSectionHeaders(ImportDealSections.MAIN_TERMS, params),
        this.getDealSectionHeaders(ImportDealSections.FINANCIAL_STRUCTURE, params)
    ).forEach(headers::addAll);
    return headers;
  }

  public List<TemplateHeader> getDealSectionHeaders(ImportDealSections section, DealParamsHeaders params) {
    List<TemplateHeader> headers = new ArrayList<>();
    switch (section) {
      case INFO:
        headers.addAll(TemplateExportHeaderUtils.getDealInfoHeaders(client));
        break;
      case OVERVIEW:
        headers.addAll(TemplateExportHeaderUtils.getDealOverviewHeaders(client));
        headers.addAll(templateGenerationService.getDealOverviewCustomFieldsHeaders());
        break;
      case MAIN_INFO:
        headers.addAll(TemplateExportHeaderUtils.getDealMainInfoHeaders(client));
        break;
      case KEY_FIGURES:
        headers.addAll(TemplateExportHeaderUtils.getDealKeyFiguresHeaders(params.getKeyFigures()));
        headers.addAll(
            templateGenerationService.getCustomFieldsHeadersByCustomFormModuleAndSectionAndTabView(CustomFormModulesEnum.DEAL, "Overview",
                "Key Figures"));
        break;
      case CASH_IN_OUT:
        headers.addAll(TemplateExportHeaderUtils.getDealCashInOutHeaders(params.getCashInOut()));
        break;
      case VALUATION:
        headers.addAll(TemplateExportHeaderUtils.getDealValuationHeaders(client, params.getValuations()));
        headers.addAll(
            templateGenerationService.getCustomFieldsHeadersByCustomFormModuleAndSectionAndTabView(CustomFormModulesEnum.DEAL, "Overview",
                "Valuation at entry"));
        break;
      case OTHER_INFO:
        headers.addAll(TemplateExportHeaderUtils.getOtherDealInfoHeaders(client, params.getOtherInfo()));
        break;
      case MAIN_TERMS:
        headers.addAll(TemplateExportHeaderUtils.getDealMainTermHeaders(client, params.getMainTerms()));
        break;
      case FINANCIAL_STRUCTURE:
        headers.addAll(TemplateExportHeaderUtils.getDealFinancialStructureHeaders(params.getIcApprovalInstrumentTypes()));
        break;
      default:
        break;
    }
    return headers;
  }
}


