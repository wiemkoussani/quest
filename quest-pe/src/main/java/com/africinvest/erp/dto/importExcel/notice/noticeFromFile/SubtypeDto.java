package com.africinvest.erp.dto.importExcel.notice.noticeFromFile;

import java.util.LinkedHashMap;
import lombok.Data;

@Data
public class SubtypeDto {

  int column;
  private String type;
  private String label;
  private String company;
  private String allocationType;
  private LinkedHashMap<String, String> records;

}
