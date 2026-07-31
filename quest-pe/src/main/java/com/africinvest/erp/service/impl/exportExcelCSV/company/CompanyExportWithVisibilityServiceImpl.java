package com.africinvest.erp.service.impl.exportExcelCSV.company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.company.CompanySummaryGridDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.company.CompanyExportDto;
import com.africinvest.erp.service.Company.ICompanyExportWithVisibilityService;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyExportWithVisibilityServiceImpl implements ICompanyExportWithVisibilityService {
  
  private final ICellBuilder<CompanySummaryGridDto> cellBuilder;
  private final ICompanySummaryService companySummaryService;

  private final GenericExportService genericExportService;
  @Override
  public DocumentDto exportCompany(
      String category,
      String type,
      SpecificationConfig specificationConfig,
      CompanyExportDto companyExportDto) {

    List<CompanySummaryGridDto> companies =
        companySummaryService.getAllCompanySummaryList(
            category, type, companyExportDto.getFilterDto(), specificationConfig);

    return genericExportService.createAndSaveExportDocument(
        companyExportDto,
        companies,
        this.cellBuilder,
        "committee.csv");
  }
}
