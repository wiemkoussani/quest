package com.africinvest.erp.dto.importExcel.notice;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import com.africinvest.erp.dto.notice.NoticeDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedNoticeDto {

  private NoticeDto entity;
  private String sheetName;
  private List<ImportErrorDto> errors;
}
