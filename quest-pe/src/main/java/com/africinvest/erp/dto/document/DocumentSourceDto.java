package com.africinvest.erp.dto.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentSourceDto {

  private Long id;

  private String moduleName;

  private String sectionName;
}
