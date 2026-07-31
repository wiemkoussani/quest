package com.africinvest.erp.dto.exportCSVExcel.FundRaising;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FundRaisingExportDto implements IExport<FundRaisingFilterDto, ExportVisibilityDto> {
  FundRaisingFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
