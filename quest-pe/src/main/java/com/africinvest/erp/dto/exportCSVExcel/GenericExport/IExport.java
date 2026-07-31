package com.africinvest.erp.dto.exportCSVExcel.GenericExport;

import java.util.List;

public interface IExport<T, K> {
  T getFilterDto();

  List<K> getExportVisibilityListDto();
}
