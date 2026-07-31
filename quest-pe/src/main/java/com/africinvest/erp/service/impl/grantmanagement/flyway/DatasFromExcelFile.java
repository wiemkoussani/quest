package com.africinvest.erp.service.impl.grantmanagement.flyway;

import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.DelegationGroupEnum;
import com.africinvest.erp.repository.parameter.DelegationRepository;
import com.africinvest.erp.repository.parameter.OtherGovernorateRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.utils.ImportUtils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatasFromExcelFile {

  private static final int LIST_OF_NATIONALITIES = 9;
  private static final int ACTIVITIES = 10;
  private static final int SECTORS = 13;
  private static final int OTHER_GOVERNORATE = 8;
  private static final int DELEGATION_GROUPS = 14;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int FIRST_ROW_INDEX = 1;
  private static final int LAST_ROW_INDEX = 184;
  private static final int OTHER_GOVERNORATE_ROW_INDEX = 0;
  private static final int OTHER_GOVERNORATE_ROW_LAST_INDEX = 23;
  private static final int FIRST_COL_INDEX = 0;
  private static final int LAST_COL_INDEX = 23;
  private static final String PROMOTER_PARAMETER = "Promoter";
  private static final int JURIDIC_FORMS = 7;
  private static final String REGIONAL_DEVELOPMENT = "Prime d'investissement";

  private static final int LAST_ACTIVITY_ROW_INDEX = 664;
  private final ParameterRepository parameterRepository;
  private final OtherGovernorateRepository otherGovernorateRepository;
  private final DelegationRepository delegationRepository;
  @Value("${grant.excel.file.data.insert.path}")
  private String excelFileToInsertPath;

  public List<Parameter> insertNationalitiesFromSheet() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.CONTACT_NATIONALITY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    int sortRank = 0;
    List<Parameter> savedParameters = new ArrayList<>();
    Sheet sheet = getSheet(excelFileToInsertPath, LIST_OF_NATIONALITIES);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ROW_INDEX; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(VALUE_CELL_INDEX);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.CONTACT_NATIONALITY);
              Parameter savedParameter = parameterRepository.save(parameter);
              savedParameters.add(savedParameter);
            }
          }
        }
      }
    }
    return savedParameters;
  }

  public List<Parameter> insertActivitiesFromSheet() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.PROJECT_ACTIVITY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    int sortRank = 0;
    List<Parameter> savedParameters = new ArrayList<>();
    Sheet sheet = getSheet(excelFileToInsertPath, ACTIVITIES);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ACTIVITY_ROW_INDEX; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(VALUE_CELL_INDEX);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.PROJECT_ACTIVITY);
              Parameter savedParameter = parameterRepository.save(parameter);
              savedParameters.add(savedParameter);
            }
          }
        }
      }
    }
    return savedParameters;
  }

  public List<Parameter> insertSectorsFromSheet() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.PROJECT_SECTOR);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    int sortRank = 0;
    List<Parameter> savedParameters = new ArrayList<>();
    Sheet sheet = getSheet(excelFileToInsertPath, SECTORS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= LAST_ROW_INDEX; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(VALUE_CELL_INDEX);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.PROJECT_SECTOR);
              Parameter savedParameter = parameterRepository.save(parameter);
              savedParameters.add(savedParameter);
            }
          }
        }
      }
    }
    return savedParameters;
  }

  public Map<Integer, OtherGovernorate> insertOtherGovernorateFromSheet() throws IOException {
    List<OtherGovernorate> existingParameters = otherGovernorateRepository.findAll();
    List<String> existingParameterValues = new ArrayList<>();
    for (OtherGovernorate existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getName());
    }
    int sortRank = 0;
    Map<Integer, OtherGovernorate> savedOtherGovernorate = new HashMap<>();
    Sheet sheet = getSheet(excelFileToInsertPath, OTHER_GOVERNORATE);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        Row row = sheet.getRow(OTHER_GOVERNORATE_ROW_INDEX);
        if (!ImportUtils.isRowEmpty(row)) {
          for (int currentCol = FIRST_COL_INDEX; currentCol <= LAST_COL_INDEX; currentCol++) {
            sortRank++;
            Cell cell = row.getCell(currentCol);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              OtherGovernorate otherGovernorate = new OtherGovernorate();
              otherGovernorate.setName(cell.getStringCellValue());
              otherGovernorate.setActive(true);
              otherGovernorate.setSortRank(sortRank);
              OtherGovernorate savedOtherGov = otherGovernorateRepository.save(otherGovernorate);
              savedOtherGovernorate.put(currentCol, savedOtherGov);
            } else {
              Optional<OtherGovernorate> result = existingParameters.stream()
                  .filter(gov -> gov.getName().equals(cell.getStringCellValue())).findFirst();
              savedOtherGovernorate.put(currentCol, result.get());
            }

          }
        }
      }
    }
    return savedOtherGovernorate;
  }

  public void insertDelegationFromSheet(Map<Integer, OtherGovernorate> otherGovernorateMap) throws IOException {
    Iterable<Delegation> existingParameters = delegationRepository.findAll();
    List<String> existingParameterValues = new ArrayList<>();
    for (Delegation existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getName());
    }
    int sortRank = 0;
    Map<Integer, List<Delegation>> delegationMap = new HashMap<>();
    Sheet sheet = getSheet(excelFileToInsertPath, OTHER_GOVERNORATE);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= OTHER_GOVERNORATE_ROW_LAST_INDEX; currentRow++) {
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            for (int currentCol = FIRST_COL_INDEX; currentCol <= LAST_COL_INDEX; currentCol++) {
              sortRank++;
              Cell cell = row.getCell(currentCol);
              if (!isCellEmpty(cell)) {
                if (!existingParameterValues.contains(cell.getStringCellValue())) {
                  Delegation delegation = new Delegation();
                  delegation.setName(cell.getStringCellValue());
                  delegation.setActive(true);
                  delegation.setSortRank(sortRank);
                  Delegation savedDelegation = delegationRepository.save(delegation);
                  if (delegationMap.containsKey(currentCol)) {
                    delegationMap.get(currentCol).add(savedDelegation);
                  } else {
                    List<Delegation> newDelegationList = new ArrayList<>();
                    newDelegationList.add(delegation);
                    delegationMap.put(currentCol, newDelegationList);
                  }
                } else {
                  Optional<Delegation> result = StreamSupport.stream(existingParameters.spliterator(), false)
                      .filter(delegation -> delegation.getName().equals(cell.getStringCellValue()))
                      .findFirst();
                  if (delegationMap.containsKey(currentCol) && result.isPresent()) {
                    delegationMap.get(currentCol).add(result.get());
                  } else if (result.isPresent()) {
                    List<Delegation> newDelegationList = new ArrayList<>();
                    newDelegationList.add(result.get());
                    delegationMap.put(currentCol, newDelegationList);
                  }
                }
              }

            }
          }
        }
        for (Integer integer : otherGovernorateMap.keySet()) {
          OtherGovernorate otherGov = otherGovernorateMap.get(integer);
          List<Delegation> delegations = otherGov.getDelegations();
          if (delegations != null) {
            List<Delegation> newDeleg = new ArrayList<>();
            for (int i = 0; i < (delegationMap.get(integer)).size(); i++) {
              if (!existingParameterValues.contains(delegationMap.get(integer).get(i).getName())) {
                newDeleg.add(delegationMap.get(integer).get(i));
              }
            }
            delegations.addAll(newDeleg);
            otherGov.setDelegations(delegations);
          } else {
            otherGov.setDelegations(delegationMap.get(integer));
          }
          otherGovernorateRepository.save(otherGov);
        }
      }
    }
  }

  public void setDelegationGroups() throws IOException {
    Iterable<Delegation> delegationList = delegationRepository.findAll();
    Sheet sheet = getSheet(excelFileToInsertPath, DELEGATION_GROUPS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        Iterable<Delegation> delegationsAfterGroup1 = setGroup1(sheet, delegationList);
        Iterable<Delegation> delegation = setGroup2(sheet, delegationsAfterGroup1);
        delegationRepository.saveAll(delegation);
      }
    }
  }

  public void insertPromoter() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.CONTACT_JOB);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    if (!existingParameterValues.contains(PROMOTER_PARAMETER)) {
      Parameter parameter = new Parameter();
      parameter.setValue(PROMOTER_PARAMETER);
      parameter.setType(ParameterTypeEnum.CONTACT_JOB);
      parameter.setActive(true);
      parameter.setSortRank(1);
      parameterRepository.save(parameter);
    }
  }

  public void insertJuridicFormParameters() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.COMPANY_LEGAL_FORM);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 43; currentRow <= 62; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(1);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.COMPANY_LEGAL_FORM);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertInvestementNatureFormParameters() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 65; currentRow <= 68; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(1);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertPrioritySectorsCategory() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 1; currentRow <= 24; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(0);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertEconomicSectorsCategory() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 1; currentRow <= 4; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(1);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertEconomicPerformanceCategory() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 1; currentRow <= 26; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(0);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertEconomicPerformanceType() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 1; currentRow <= 5; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(2);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertDurableDevelopement() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 27; currentRow <= 29; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(0);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertNationalInterest() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 27; currentRow <= 28; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(2);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertEconomicPerformanceProject() throws IOException {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    List<Parameter> paramtersToSave = new ArrayList<>();
    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, JURIDIC_FORMS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = 60; currentRow <= 61; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {
            Cell cell = row.getCell(2);
            if (!existingParameterValues.contains(cell.getStringCellValue())) {
              Parameter parameter = new Parameter();
              parameter.setValue(cell.getStringCellValue());
              parameter.setActive(true);
              parameter.setSortRank(sortRank);
              parameter.setType(ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE);
              paramtersToSave.add(parameter);
            }
          }
        }

      }
    }
    parameterRepository.saveAll(paramtersToSave);
  }

  public void insertRegionalDevelopmentType() {
    List<Parameter> existingParameters = parameterRepository.findByType(ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE);
    List<String> existingParameterValues = new ArrayList<>();
    for (Parameter existingParameter : existingParameters) {
      existingParameterValues.add(existingParameter.getValue());
    }
    if (!existingParameterValues.contains(REGIONAL_DEVELOPMENT)) {
      Parameter parameter = new Parameter();
      parameter.setValue(REGIONAL_DEVELOPMENT);
      parameter.setType(ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE);
      parameter.setActive(true);
      parameter.setSortRank(1);
      parameterRepository.save(parameter);
    }
  }

  private Iterable<Delegation> setGroup1(Sheet sheet, Iterable<Delegation> delegationList) {
    for (int currentRow = FIRST_ROW_INDEX; currentRow <= 10; currentRow++) {
      Row row = sheet.getRow(currentRow);
      if (!ImportUtils.isRowEmpty(row)) {
        Cell cell = row.getCell(0);
        if (!isCellEmpty(cell)) {
          for (Delegation delegation : delegationList) {
            if (delegation.getName().equals(cell.getStringCellValue())) {
              delegation.setDelegationGroup(DelegationGroupEnum.GROUP_1);
            }
          }
        }
      }
    }
    return delegationList;
  }

  private Iterable<Delegation> setGroup2(Sheet sheet, Iterable<Delegation> delegationList) {
    for (int currentRow = FIRST_ROW_INDEX; currentRow <= 132; currentRow++) {
      Row row = sheet.getRow(currentRow);
      if (!ImportUtils.isRowEmpty(row)) {

        Cell cell = row.getCell(1);
        if (!isCellEmpty(cell)) {
          for (Delegation delegation : delegationList) {
            if (delegation.getName().equals(cell.getStringCellValue())) {
              delegation.setDelegationGroup(DelegationGroupEnum.GROUP_2);
            }
          }
        }
      }
    }
    return delegationList;
  }

  private boolean isCellEmpty(Cell cell) {
    if (cell != null && cell.getCellTypeEnum() != CellType.BLANK && !ImportUtils.getCellValue(cell).trim()
        .isEmpty()) {
      return false;
    }
    return true;
  }

  private Sheet getSheet(String filePath, int sheetIndex) throws IOException {
    try (FileInputStream fileInputStream = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(fileInputStream)) {
      return workbook.getSheetAt(sheetIndex);
    } catch (InvalidFormatException e) {
      throw new RuntimeException(e);
    }
  }

}
