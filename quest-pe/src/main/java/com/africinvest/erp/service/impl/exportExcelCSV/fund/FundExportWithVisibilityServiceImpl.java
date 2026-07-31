package com.africinvest.erp.service.impl.exportExcelCSV.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundExportFto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.service.Fund.IFundExportWithVisibilityService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FundExportWithVisibilityServiceImpl implements IFundExportWithVisibilityService {
  private final ICellBuilder<FundGridDto> cellBuilder;
  private final IFundService fundService;
  private final GenericExportService genericExportService;

  @Override
  public DocumentDto exportFunds(
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm,
      FundExportFto fundExportFto,
      Long calculationDate) {
    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    
    List<FundGridDto> fundGridList =
        fundService.getAllFunds(specificationConfig, calculationDate).getResults().stream().toList();
    
    return genericExportService.createAndSaveExportDocument(
        fundExportFto, fundGridList, this.cellBuilder, "funds.csv");
  }
}

