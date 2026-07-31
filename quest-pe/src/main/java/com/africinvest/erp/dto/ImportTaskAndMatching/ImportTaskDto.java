package com.africinvest.erp.dto.ImportTaskAndMatching;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImportTaskDto {

  private Long id;

  private String name;

  private Long fileId;

  private Long templateId;

  private ImportTypeEnum type;

  private List<String> selectedSheets;

  private List<String> selectedFileColumns;

  private List<String> selectedTemplateColumns;

  private List<EnabledEntity> enabledEntities;

  private Long relatedId;

  private String relatedData;

  private Date creationDate;
}
