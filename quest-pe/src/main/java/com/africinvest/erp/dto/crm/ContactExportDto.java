package com.africinvest.erp.dto.crm;

import java.util.List;

import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContactExportDto implements IExport<ContactFilterDto, ExportVisibilityDto> {
  ContactFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
