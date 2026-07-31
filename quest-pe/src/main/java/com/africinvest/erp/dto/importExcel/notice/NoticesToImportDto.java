package com.africinvest.erp.dto.importExcel.notice;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NoticesToImportDto {

  private Long templateId;
  private Long fileId;
  private List<ExtractedNoticeDto> entities;
  private List<EnabledEntity> enabledEntities;
}
