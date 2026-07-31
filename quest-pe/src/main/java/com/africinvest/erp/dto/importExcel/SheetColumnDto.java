package com.africinvest.erp.dto.importExcel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class SheetColumnDto {

  private List<String> sheets = new ArrayList<>();

  private Map<String, List<String>> Columns = new HashMap<>();
}
