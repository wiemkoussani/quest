package com.africinvest.erp.dto.importExcel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeInfoDto {

  private Long fileId;
  private Long templateId;
  private Long fundId;
  private String type;
}
