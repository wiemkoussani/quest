package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.ImportInfoDto;
import com.africinvest.erp.dto.importExcel.deal.ExtractedDealDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Deal.IDealImport;
import com.africinvest.erp.service.Deal.IDealImportSheetConversion;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.erp.service.dealAndCompany.ICompanyAndDealsService;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealImportImpl implements IDealImport {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ImportNotificationUtilService notificationUtil;
  private final ICompanyAndDealsService companyAndDealsService;
  private final IImportService importService;
  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;
  private final IDealImportSheetConversion dealImportSheetConversion;


  @Transactional
  public void importDeals(File file, AIUser user) {
    try {
      LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> generatedDeals = dealImportSheetConversion.sheetToDeals(
          new FileInputStream(file),
          user, false);
      List<CompanyDealTeamWrapperDto> dealsToImport = generatedDeals.keySet().stream().toList();
      if (!dealsToImport.isEmpty()) {
        for (CompanyDealTeamWrapperDto dealInfo : dealsToImport) {
          this.saveDealAndSetCompany(dealInfo);
        }
        this.notificationUtil.sendSuccessNotification(file.getName(), DealImportSheetConversion.importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(DealImportSheetConversion.importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (WorkflowDefinitionNotFoundException | IncorrectException | AlreadyExistException |
             InvalidFormatException | InvalidContentException | MandatoryFieldException |
             NotUniqueResultException | BooleanException | ResultNotFoundException | AccessRightsException |
             IOException e) {
      logger.error("An error occurred", e);
    } catch (IllegalStatementException | GlobalFundException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<ExtractedDealDto> getDealsDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    LinkedHashMap<CompanyDealTeamWrapperDto, ImportInfoDto> generatedDeals;
    List<ExtractedDealDto> dealsToImport = new ArrayList<>();
    try {
      generatedDeals = dealImportSheetConversion.sheetToDeals(fileInputStream, user, true);
      for (Map.Entry<CompanyDealTeamWrapperDto, ImportInfoDto> entry : generatedDeals.entrySet()) {
        ExtractedDealDto extractedDealDto = new ExtractedDealDto(entry.getKey(),
            entry.getValue().getRow(), entry.getValue().getErrors());
        dealsToImport.add(extractedDealDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    } catch (WorkflowDefinitionNotFoundException e) {
      throw new RuntimeException(e);
    }
    return dealsToImport;
  }

  @Override
  public List<EnabledEntity> saveDealsDynamic(Long templateId, Long fileId,
      List<ExtractedDealDto> entities, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedDealDto info : entities) {
      this.saveDealAndSetCompany(info.getEntity());
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(entities.isEmpty(), DealImportSheetConversion.importTypeEnum, user);
    return enabledEntities;
  }

  @Transactional
  public void saveDealAndSetCompany(CompanyDealTeamWrapperDto dealInfo)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    Deal savedDeal = companyAndDealsService.saveCompanyAndDealAndReturnEntity(dealInfo);
    if (savedDeal != null && savedDeal.getCompany() != null) {
      dynamicDealLifeCycleService.manageCompanyStatus(savedDeal);
    }
  }

}