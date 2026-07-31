package com.africinvest.erp.dto.formBuilder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SubmittedFormDto {

  private Long id;
  private Date submittedAt;
  private Date updatedAt;
  private List<CustomFieldValueDto> customFieldValues;

  public SubmittedFormDto() {
    customFieldValues = new ArrayList<>();
  }
}
