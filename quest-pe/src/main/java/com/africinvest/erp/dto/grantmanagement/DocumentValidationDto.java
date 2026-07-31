package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.grantmanagement.DocumentValidationEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DocumentValidationDto {
  private Long id;
  private DocumentDto document;
  private DocumentValidationEnum validationStatus;
}
