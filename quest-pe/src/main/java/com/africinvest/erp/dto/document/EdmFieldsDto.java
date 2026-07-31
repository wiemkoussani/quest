package com.africinvest.erp.dto.document;

import java.util.List;
import lombok.Data;

@Data
public class EdmFieldsDto {

  private Integer year;
  private String summary;
  private List<EdmCategoryDto> categories;

}
