package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SubFundExportDto implements IExport<Object, ExportVisibilityDto> {
    Object filterDto;
    List<ExportVisibilityDto> exportVisibilityListDto;
}
