package com.africinvest.erp.service.impl.grantmanagement.flyway;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.utils.ImportUtils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportGrantSector {

  private final SectorRepository sectorRepository;
  private final CompanyRepository companyRepository;
  private static final int ACTIVITIES = 10;
  private static final int SECTORS = 13;
  private static final int FIRST_ROW_INDEX = 1;
  private static final int SECTORS_LAST_ROW_INDEX = 21;
  private static final int ACTIVITIES_LAST_ROW_INDEX = 663;
  private static final int VALUE_CELL_INDEX = 1;
  private static final int SECTORS_CODE_CELL_INDEX = 0;
  private static final int ACTIVITIES_CODE_CELL_INDEX = 2;
  @Value("${grant.excel.file.data.insert.path}")
  private String excelFileToInsertPath;

  public Map<String, Sector> getSectorsMapFromSheet() throws IOException {

    Map<String, Sector> sectorsMap = new HashMap<>();

    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, SECTORS);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= SECTORS_LAST_ROW_INDEX; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {

            Cell codeCell = row.getCell(SECTORS_CODE_CELL_INDEX);
            Cell valueCell = row.getCell(VALUE_CELL_INDEX);
            if (this.isCellEmpty(codeCell) || this.isCellEmpty(valueCell)) {
              continue;
            }
            String code = codeCell.getStringCellValue();
            Sector sector = new Sector();
            sector.setName(valueCell.getStringCellValue());
            sector.setActive(true);
            sector.setSortRank(sortRank);

            sectorsMap.put(code, sector);

          }

        }
      }
    }
    return sectorsMap;
  }

  public Map<String, List<GroupIndustry>> getActivitiesMapFromSheet() throws IOException {
    Map<String, List<GroupIndustry>> groupIndustryMap = new HashMap<>();

    int sortRank = 0;
    Sheet sheet = getSheet(excelFileToInsertPath, ACTIVITIES);
    if (sheet != null) {
      if (!ImportUtils.isSheetEmpty(sheet)) {
        for (int currentRow = FIRST_ROW_INDEX; currentRow <= ACTIVITIES_LAST_ROW_INDEX; currentRow++) {
          sortRank++;
          Row row = sheet.getRow(currentRow);
          if (!ImportUtils.isRowEmpty(row)) {

            Cell codeCell = row.getCell(ACTIVITIES_CODE_CELL_INDEX);
            Cell valueCell = row.getCell(VALUE_CELL_INDEX);
            if (this.isCellEmpty(codeCell) || this.isCellEmpty(valueCell)) {
              continue;
            }
            String code = codeCell.getStringCellValue();
            GroupIndustry groupIndustry = new GroupIndustry();
            groupIndustry.setName(valueCell.getStringCellValue());
            groupIndustry.setActive(true);
            groupIndustry.setSortRank(sortRank);

            groupIndustryMap
                .computeIfAbsent(code, k -> new ArrayList<>())
                .add(groupIndustry);
          }

        }
      }
    }
    return groupIndustryMap;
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


  public void disableAllExistingPrimaryAndSecondarySectorsParameters() {
    List<Sector> sectorsToBeDisabled = new ArrayList<>();
    sectorsToBeDisabled.addAll(sectorRepository.findAll());
    sectorsToBeDisabled.forEach(s -> s.setActive(false));
    sectorRepository.saveAll(sectorsToBeDisabled);
  }

  public void removeAllExistingCompaniesRelatedPrimaryAndSecondarySectors() {
    List<Company> companies = companyRepository.findAll();
    companies.forEach(company -> {
      company.setCompanySector(new ArrayList<>());
      company.setCompanyGroupIndustry(new ArrayList<>());
    });
    companyRepository.saveAll(companies);
  }

}
