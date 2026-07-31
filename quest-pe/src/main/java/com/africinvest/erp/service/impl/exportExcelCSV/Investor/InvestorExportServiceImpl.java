package com.africinvest.erp.service.impl.exportExcelCSV.Investor;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.Investors.InvestorsExportDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.investor.InvestorGridDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.investor.IInvestorExportService;
import com.africinvest.erp.service.impl.Investor.IInvestorSpecificationProvider;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorExportServiceImpl implements IInvestorExportService {

  public static final int HEADER_COLUMN_WIDTH = 5000;
  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.INVESTOR;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final InvestorRepository investorRepository;
  private final IDataValidationService dataValidationService;
  private final IExportParametersService exportParametersService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final InvestorMapper investorMapper;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<Investor> cellBuilder;
  private final IInvestorSpecificationProvider investorSpecificationProvider;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final GenericExportService genericExportService;

  private List<String> searchFields =
      new ArrayList<>(
          Arrays.asList(
              "investorEntity.summary.name",
              "investorCategory.value",
              "status",
              "adress",
              "about",
              "countries.genericName"));
  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;


  @Override
  @Transactional
  public DocumentDto exportAllInvestors(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException {
    List<Investor> investors = investorRepository.findByDisabledFalseOrderByCreationDateDesc();
    DocumentDto documentDto = new DocumentDto();
      documentDto =genericExportService.createAndSaveExportDocument(
             new InvestorsExportDto(null ,List.of()), investors, this.cellBuilder, "exportInvestors.xlsx");

      return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportInvestors(
      HttpServletRequest request,
      HttpServletResponse response,
      InvestorsExportDto investorsExportDto,
      SpecificationConfig specificationConfig)
      throws DocumentNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    Specification<Investor> specification =
        Specification.where(
            new EntitySpecification<Investor>(
                this.investorSpecificationProvider.getInvestorSpecification(
                    investorsExportDto.getFilterDto(), specificationConfig),
                specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getInvestorSpecification());
    List<Investor> investors = investorRepository.findAll(specification);

    List<InvestorGridDto> investorsDto = new ArrayList<>();
    for (Investor investor : investors) {
      investorsDto.add(investorMapper.investorToInvestorGridDto(investor));
    }
      documentDto =
      genericExportService.createAndSaveExportDocument(
              investorsExportDto, investors, this.cellBuilder, "exportInvestors.xlsx");
      return documentDto;
  }

  @Override
  public DocumentDto exportInvestorTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createInvestorParamSheet(workbook);
    this.createInvestorSheet(workbook);
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createInvestorParamSheet(Workbook workbook) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createInvestorSheet(Workbook workbook) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> templateHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
    templateGenerationService.createTemplateHeader(sheet, 0, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), HEADER_COLUMN_WIDTH);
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
