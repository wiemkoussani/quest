package com.africinvest.erp.dto.importExcel.notice.noticeFromFile;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrawDistDto {

  int column;
  private List<SubtypeDto> subtypesList;

}
