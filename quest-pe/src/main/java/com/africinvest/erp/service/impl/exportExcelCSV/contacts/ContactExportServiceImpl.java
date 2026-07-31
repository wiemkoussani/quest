package com.africinvest.erp.service.impl.exportExcelCSV.contacts;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.crm.ContactExportDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Crm.IContactSpecificationProvider;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.contcts.IContactExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
public class ContactExportServiceImpl implements IContactExportService {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CONTACT;
  public static final int MAX_ROWS =
      (int) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.MAX_ROWS);
  private static final int HEADER_DEFAULT_WIDTH = 5000;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ContactRepository contactRepository;
  private final ParameterMapper parameterMapper;
  private final DocumentRepository documentRepository;
  private final IDataValidationService dataValidationService;
  private final IExportParametersService exportParametersService;
  private final SessionBean sessionBean;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final ContactMapper contactMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IContactSpecificationProvider contactSpecificatioProvider;
  private final ICellBuilder<ContactGridDto> contactCellBuilder;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final SpecificationUtilsService specificationUtilsService;
  private final IExportBuilder csvExportBuilder;
  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;
  private final GenericExportService genericExportService;


  private static List<String> getRecordsList(
      Contact contact, String companyName, String type, String contactOwnerName) {
    Map<String, Boolean> columns = new HashMap<>();

    if (contact.getEmployee() != null && columns.get("headerColumn")) {
    }

    return List.of(
        contact.getFirstName() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getFirstName()),
        contact.getLastName() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getLastName()),
        companyName == null ? "" : ExportUtils.csvInjectionProtection(companyName),
        type == null ? "" : ExportUtils.csvInjectionProtection(type),
        //       contact.getJobTitle() == null ? "" :
        // ExportUtils.csvInjectionProtection(contact.getJobTitle()),
        contact.getMainMail() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getMainMail()),
        contact.getMainPhone() == null
            ? ""
            : ExportUtils.csvInjectionProtection(contact.getMainPhone()),
        contactOwnerName == null ? "" : ExportUtils.csvInjectionProtection(contactOwnerName));
  }

  @Transactional
  public DocumentDto constructContactRecords(List<Contact> contacts) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";

    try (BufferedWriter writer =
        new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));
        CSVPrinter csvPrinter =
            new CSVPrinter(writer, CSVFormat.EXCEL.withDelimiter(';'))) {
      writer.write('\ufeff');
      csvPrinter.printRecord(
          "First Name",
          "Last Name",
          "Company",
          "Type",
          "Job Title",
          "Email",
          "Phone",
          "Contact Owner");
      long debutLoop = System.currentTimeMillis();
      long companyFetch = 0;
      long ownerFetch = 0;
      long recordsPrint = 0;
      for (Contact contact : contacts) {
        // String EmployedByName = getEmployedByName(
        // contact.getEmployee());
        // if (contact.getEmployee() != null && contact.getMainMail() != null) {
        String type =
            contact.getEmployee() != null ? contact.getEmployee().getEntitySubType() : null;
        long debutCompany = System.currentTimeMillis();
        String companyName =
            africinvestEntityMapper
                .africinvestEntityToAfricinvestEntityDto(contact.getEmployee())
                .getName();
        companyFetch += (System.currentTimeMillis() - debutCompany);
        // String contactOwnerName = getContactOwnerName(
        // contact.getContactOwner());
        long debutOwner = System.currentTimeMillis();
        String contactOwnerName =
            contact.getContactOwner() == null
                ? ""
                : africinvestEntityMapper
                    .africinvestEntityToAfricinvestEntityDto(contact.getContactOwner().get(0))
                    .getName();
        ownerFetch += (System.currentTimeMillis() - debutOwner);
        long debutPrint = System.currentTimeMillis();
        csvPrinter.printRecord(getRecordsList(contact, companyName, type, contactOwnerName));
        recordsPrint += (System.currentTimeMillis() - debutPrint);
        // }
      }
      csvPrinter.flush();
      Document document = new Document("exportContacts.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto =
          documentMapper.documentToDocumentDto(documentRepository.save(document));
      return documentDto;
    }
  }



  @Override
  @Transactional
  public DocumentDto exportAllContacts(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException {
    List<Contact> contacts =
        contactRepository
            .findAllByDisabledFalseAndMainMailNotNullAndEmployeeNotNullOrderByCreationDateDesc();
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructContactRecords(contacts);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportFiltredContacts(
      HttpServletRequest request,
      HttpServletResponse response,
      ContactExportDto contactExportDto,
      SpecificationConfig specificationConfig) {
    DocumentDto documentDto = new DocumentDto();

    Specification<Contact> specification =
        contactSpecificatioProvider.getContactFromSpecification(
            contactExportDto.getFilterDto(), specificationConfig, sessionBean.getUser());
    specification = specification.and(accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS));

    List<Contact> contacts = contactRepository.findAll(specification).stream().distinct().toList();

    List<ContactGridDto> contactsDto = new ArrayList<ContactGridDto>();
    for (Contact contact : contacts) {
      ContactGridDto dto = contactMapper.contactToContactGridDto(contact);
      if (contact.getInfo() != null) {
        for (ContactInfo info : contact.getInfo()) {
          if (info.isMain() && ContactInfoEnum.EMAIL.equals(info.getInfoType())) {
            dto.setEmail(info.getValue());
          }
          if (info.isMain() && ContactInfoEnum.PHONE.equals(info.getInfoType())) {
            dto.setPhone(info.getValue());
          }
        }
      }
      contactsDto.add(dto);
    }
    contactExportDto.setExportVisibilityListDto(csvExportBuilder.sanitizePicturesFromExportVisibilityList(contactExportDto.getExportVisibilityListDto()));
    documentDto = genericExportService.createAndSaveExportDocument(
              contactExportDto, contactsDto, this.contactCellBuilder, "exportContacts.xlsx");
      return documentDto;
  }


  public DocumentDto exportContactTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createContactParamSheet(workbook);
    this.createContactSheet(workbook);
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME),
        type,
        workbook);
  }

  private void createContactParamSheet(Workbook workbook) {
    Map<String, List<String>> params =
        exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createContactSheet(Workbook workbook) {
    Sheet sheet =
        templateGenerationService.createTemplateSheet(
            workbook,
            (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> templateHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
    templateGenerationService.createTemplateHeader(
        sheet, 0, templateHeaders, templateGenerationService.createCenterCellStyle(workbook), HEADER_DEFAULT_WIDTH);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    for (int i = 1; i < MAX_ROWS; i++) {
      templateGenerationService.formatRow(
          sheet, i, importTypeEnum, client, dvHelper, templateHeaders, unlockedCell, dateCellStyle);
    }
  }
}
